package bd.vara.service;

import bd.vara.data.BangladeshBusRouteRepository;
import bd.vara.data.BangladeshFareKnowledgeBase;
import bd.vara.data.BangladeshFareKnowledgeBase.CuratedIntercityTariff;
import bd.vara.data.BangladeshLocationRepository;
import bd.vara.data.BangladeshRailwayRepository;
import bd.vara.data.BangladeshRailwayRepository.RailwayCorridor;
import bd.vara.model.BusRouteLine.BusSegmentDetail;
import bd.vara.model.JourneyPlan;
import bd.vara.model.JourneyPlan.JourneyLeg;
import bd.vara.model.LocationPoint;
import bd.vara.model.RouteContext;
import bd.vara.util.BanglaNumberUtil;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * Multi-Modal Transit Graph & Last-Mile Feeder Planner:
 * 1) Finds all Direct Buses on a route with complete stoppage breakdowns.
 * 2) When no single bus goes directly, runs a Graph Interchange search (1st Bus -> Transfer Stop -> 2nd Bus).
 * 3) Computes First-Mile and Last-Mile Feeder legs (Walk / Rickshaw / Easybike / CNG / Chander Gari)
 *    whenever buses do not cover the remaining road to the user's exact origin or destination.
 * 4) Builds Metro Rail + Bus/Rickshaw hybrid plans and Cross-District multi-stage plans across all 64 districts.
 */
public class TransitJourneyPlannerService {

    private static final double WALK_THRESHOLD_KM = 1.0;
    private static final double RICKSHAW_MAX_KM = 3.8;
    private static final double EASYBIKE_MAX_KM = 9.0;

    // Major real-world Dhaka & Chattogram transit interchange hubs prioritized for most common routes
    private static final Set<String> MAJOR_COMMON_HUBS = Set.of(
            "dhk-farmgate", "dhk-mirpur-10", "dhk-shahbagh", "dhk-mohakhali",
            "dhk-sciencelab", "dhk-kuril", "dhk-agargaon", "dhk-badda",
            "dhk-notun-bazar", "dhk-shyamoli", "dhk-asadgate", "dhk-banani",
            "dhk-paltan", "dhk-motijheel", "dhk-jatrabari", "dhk-gabtoli",
            "dhk-uttara-housebuilding", "dhk-airport", "dhk-kawran-bazar",
            "dhk-shanir-akhra", "dhk-signboard", "dhk-chittagong-road",
            "nyg-kanchpur", "dhk-demra-staff", "gzp-boardbazar",
            "ctg-gec", "ctg-muradpur", "ctg-bahaddarhat"
    );

    private final BangladeshLocationRepository locationRepo;
    private final BangladeshBusRouteRepository busRepo;
    private final BangladeshRoutingService routingService;

    public TransitJourneyPlannerService(
            BangladeshLocationRepository locationRepo,
            BangladeshBusRouteRepository busRepo,
            BangladeshRoutingService routingService
    ) {
        this.locationRepo = locationRepo;
        this.busRepo = busRepo;
        this.routingService = routingService;
    }

    public List<JourneyPlan> planJourneys(RouteContext ctx) {
        if (ctx.isWalkableTrip()) {
            List<JourneyPlan> shortPlans = new ArrayList<>();
            shortPlans.add(buildDirectWalkPlan(ctx));
            List<JourneyPlan> altVehiclePlans = buildUrbanAndSuburbanPlans(ctx);
            for (JourneyPlan p : altVehiclePlans) {
                if (!"plan-local-town".equals(p.planId())) {
                    shortPlans.add(p);
                }
            }
            return shortPlans;
        }
        if (ctx.isIntercityTrip() && !isMetropolitanSuburbanCorridor(ctx)) {
            return buildIntercityJourneyPlans(ctx);
        }
        return buildUrbanAndSuburbanPlans(ctx);
    }

    private JourneyPlan buildDirectWalkPlan(RouteContext ctx) {
        double km = ctx.walkingDistanceKm();
        int walkMinutes = Math.max(2, (int) Math.round((km / 4.8) * 60)) * ctx.tripMultiplier();
        JourneyLeg walkLeg = new JourneyLeg(
                1,
                "হেঁটে যাওয়ার নির্দেশ",
                "walk",
                "হেঁটে যান (১ কিমির মধ্যে)",
                "/images/vehicles/walk.jpg",
                ctx.origin().nameBn(),
                ctx.destination().nameBn(),
                ctx.origin().lat(), ctx.origin().lon(),
                ctx.destination().lat(), ctx.destination().lon(),
                km,
                walkMinutes,
                0,
                0,
                0,
                "দূরত্ব মাত্র " + BanglaNumberUtil.formatDecimal(km, 2)
                        + " কিমি (১ কিমির মধ্যে) হওয়ায় কোনো বাহন না নিয়ে সরাসরি হেঁটে যাওয়ার পরামর্শ দেওয়া হচ্ছে।",
                List.of(),
                List.of()
        );
        return new JourneyPlan(
                "plan-walk-direct",
                "সরাসরি হেঁটে যান (দূরত্ব ১ কিমির মধ্যে)",
                "হেঁটে যান · ফ্রি",
                "কোনো বাহনের প্রয়োজন নেই",
                true,
                0,
                0,
                0,
                0,
                walkMinutes,
                List.of(),
                List.of(walkLeg)
        );
    }

    private boolean isMetropolitanSuburbanCorridor(RouteContext ctx) {
        // Savar, Gazipur, Narayanganj <-> Dhaka are served directly by city/suburban bus lines!
        Set<String> greaterDhaka = Set.of("ঢাকা", "গাজীপুর", "নারায়ণগঞ্জ");
        return greaterDhaka.contains(ctx.origin().districtBn())
                && greaterDhaka.contains(ctx.destination().districtBn())
                && ctx.roadDistanceKm() <= 65.0;
    }

    // =========================================================================
    // URBAN & GREATER METROPOLITAN MULTI-BUS + METRO + FEEDER PLANNER
    // =========================================================================
    private List<JourneyPlan> buildUrbanAndSuburbanPlans(RouteContext ctx) {
        List<JourneyPlan> plans = new ArrayList<>();

        LocationPoint boardStop = resolveBusStop(ctx.origin());
        LocationPoint alightStop = resolveBusStop(ctx.destination());

        if (boardStop != null && alightStop != null && !boardStop.id().equals(alightStop.id())) {
            double firstMileAirKm = BanglaNumberUtil.haversineKm(
                    ctx.origin().lat(), ctx.origin().lon(), boardStop.lat(), boardStop.lon());
            double lastMileAirKm = BanglaNumberUtil.haversineKm(
                    alightStop.lat(), alightStop.lon(), ctx.destination().lat(), ctx.destination().lon());

            // 1. Check Direct Bus Lines (0 Bus Transfers, with optional First/Last-Mile Feeder)
            List<BusSegmentDetail> directBuses = busRepo.findDirectBuses(boardStop.id(), alightStop.id());
            if (!directBuses.isEmpty()) {
                boolean hasFeederLeg = (!ctx.origin().id().equals(boardStop.id()) && firstMileAirKm > 0.18)
                        || (!ctx.destination().id().equals(alightStop.id()) && lastMileAirKm > 0.18);
                plans.add(assembleBusPlan(
                        "plan-direct-bus",
                        !hasFeederLeg
                                ? "সরাসরি বাস রুট (" + BanglaNumberUtil.formatNumber(directBuses.size()) + "টি বাস উপলব্ধ)"
                                : "বাস + বাকি পথ সংযোগ বাহন (" + BanglaNumberUtil.formatNumber(directBuses.size()) + "টি বাস)",
                        !hasFeederLeg ? "সরাসরি বাস" : "বাস + সংযোগ বাহন",
                        ctx,
                        boardStop,
                        null,
                        alightStop,
                        directBuses,
                        List.of()
                ));
            }

            // 2. Graph Search: 1-Transfer Multi-Bus Route when no direct bus (or only 1 rare direct bus) exists
            if (directBuses.size() <= 1) {
                TransferCandidate bestTransfer = findBestTwoBusTransfer(boardStop, alightStop);
                if (bestTransfer != null) {
                    boolean isPrimaryOption = directBuses.isEmpty();
                    plans.add(assembleBusPlan(
                            "plan-transfer-bus",
                            isPrimaryOption
                                    ? "২টি বাস পরিবর্তন রুট (" + bestTransfer.transferHub().nameBn() + " হয়ে)"
                                    : "বিকল্প বাস পরিবর্তন রুট (" + bestTransfer.transferHub().nameBn() + " হয়ে)",
                            isPrimaryOption ? "২-বাস ট্রান্সফার" : "বিকল্প ট্রান্সফার",
                            ctx,
                            boardStop,
                            bestTransfer.transferHub(),
                            alightStop,
                            bestTransfer.firstLegBuses(),
                            bestTransfer.secondLegBuses()
                    ));
                } else if (directBuses.isEmpty()) {
                    // 3. Rare 2-transfer edge case
                    JourneyPlan twoHopPlan = tryThreeBusFallback(ctx, boardStop, alightStop);
                    if (twoHopPlan != null) {
                        plans.add(twoHopPlan);
                    }
                }
            }
        }

        // 4. Check Metro Rail + First/Last-Mile Feeder (or Metro + Bus Combo) in Dhaka!
        if (ctx.dhakaMetroArea()) {
            JourneyPlan metroCombo = tryBuildMetroHybridPlan(ctx);
            if (metroCombo != null) {
                double metroLegKm = metroCombo.legs().stream()
                        .filter(l -> "metro".equals(l.modeCode()))
                        .mapToDouble(JourneyLeg::distanceKm)
                        .sum();
                double feederLegKm = metroCombo.legs().stream()
                        .filter(l -> !"metro".equals(l.modeCode()))
                        .mapToDouble(JourneyLeg::distanceKm)
                        .sum();
                boolean isPracticalMetro = metroLegKm >= 2.5 && feederLegKm < ctx.roadDistanceKm() * 0.85;
                if (!isPracticalMetro) {
                    plans.add(metroCombo);
                } else if (plans.isEmpty() || !plans.get(0).hasDirectBus()) {
                    plans.add(0, metroCombo);
                } else {
                    plans.add(1, metroCombo);
                }
            }
        }

        // 5. Fallback for non-Dhaka/CTG local town trips (e.g. inside Sylhet, Rajshahi, Khulna, Barishal town)
        if (plans.isEmpty()) {
            plans.add(buildLocalTownFeederPlan(ctx));
        }

        return plans;
    }

    private record TransferCandidate(
            LocationPoint transferHub,
            List<BusSegmentDetail> firstLegBuses,
            List<BusSegmentDetail> secondLegBuses,
            double scoreKm
    ) {}

    private TransferCandidate findBestTwoBusTransfer(LocationPoint boardStop, LocationPoint alightStop) {
        double directAirKm = Math.max(0.5, BanglaNumberUtil.haversineKm(
                boardStop.lat(), boardStop.lon(), alightStop.lat(), alightStop.lon()));

        TransferCandidate best = null;

        for (String candidateStopId : busRepo.getActiveBusStopIds()) {
            if (candidateStopId.equals(boardStop.id()) || candidateStopId.equals(alightStop.id())) {
                continue;
            }
            List<BusSegmentDetail> leg1 = busRepo.findDirectBuses(boardStop.id(), candidateStopId);
            if (leg1.isEmpty()) {
                continue;
            }
            List<BusSegmentDetail> leg2 = busRepo.findDirectBuses(candidateStopId, alightStop.id());
            if (leg2.isEmpty()) {
                continue;
            }

            LocationPoint hub = locationRepo.findById(candidateStopId);
            if (hub == null) {
                continue;
            }

            double d1 = BanglaNumberUtil.haversineKm(boardStop.lat(), boardStop.lon(), hub.lat(), hub.lon());
            double d2 = BanglaNumberUtil.haversineKm(hub.lat(), hub.lon(), alightStop.lat(), alightStop.lon());
            double totalAir = d1 + d2;

            // Avoid excessive backtracking (> 2.3x straight distance) unless necessary
            if (totalAir > directAirKm * 2.4 && best != null) {
                continue;
            }

            // Strongly prefer most common Dhaka/CTG interchange hubs & routes with >= 2 frequent buses
            double availabilityBonus = Math.min(2.2, (leg1.size() + leg2.size()) * 0.16);
            double hubPopularityBonus = MAJOR_COMMON_HUBS.contains(candidateStopId) ? 2.6 : 0.0;
            double multiBusBonus = (leg1.size() >= 2 && leg2.size() >= 2) ? 1.4 : 0.0;
            double score = totalAir - availabilityBonus - hubPopularityBonus - multiBusBonus;

            if (best == null || score < best.scoreKm()) {
                best = new TransferCandidate(hub, leg1, leg2, score);
            }
        }
        return best;
    }

    private JourneyPlan assembleBusPlan(
            String planId,
            String titleBn,
            String badgeBn,
            RouteContext ctx,
            LocationPoint boardStop,
            LocationPoint transferHub,
            LocationPoint alightStop,
            List<BusSegmentDetail> leg1Buses,
            List<BusSegmentDetail> leg2Buses
    ) {
        List<JourneyLeg> legs = new ArrayList<>();
        int step = 1;

        // Check First-Mile Feeder (Origin -> Boarding Bus Stop)
        double originGapAirKm = BanglaNumberUtil.haversineKm(
                ctx.origin().lat(), ctx.origin().lon(), boardStop.lat(), boardStop.lon());
        if (!ctx.origin().id().equals(boardStop.id()) && originGapAirKm > 0.18) {
            legs.add(buildFeederLeg(step++, "শুরুর সংযোগ পথ", ctx.origin(), boardStop, originGapAirKm * 1.28, ctx));
        }

        // Main Bus Leg 1
        if (transferHub == null) {
            double busRoadKm = Math.max(1.2, estimateBusLegRoadKm(boardStop, alightStop, ctx));
            LegTariff tariff = computeCityBusLegTariff(busRoadKm, ctx);
            String busNamesPreview = joinTopBusNames(leg1Buses, 4);
            List<String> midStops = extractIntermediateStops(leg1Buses.get(0));

            legs.add(new JourneyLeg(
                    step++,
                    "সরাসরি বাস",
                    "bus",
                    "সিটি বাস (" + BanglaNumberUtil.formatNumber(leg1Buses.size()) + "টি সার্ভিস)",
                    "/images/vehicles/bus.jpg",
                    boardStop.nameBn(),
                    alightStop.nameBn(),
                    boardStop.lat(), boardStop.lon(),
                    alightStop.lat(), alightStop.lon(),
                    busRoadKm,
                    Math.max(8, (int) Math.round((busRoadKm / 16.5) * 60) + 6),
                    tariff.regularGroupTotal(),
                    tariff.studentGroupTotal(),
                    tariff.activeGroupTotal(),
                    boardStop.nameBn() + " থেকে " + busNamesPreview + " বাসে উঠে সরাসরি " + alightStop.nameBn() + " নামুন",
                    midStops,
                    leg1Buses
            ));
        } else {
            // 1st Bus: boardStop -> transferHub
            double leg1Km = Math.max(1.2, BanglaNumberUtil.haversineKm(
                    boardStop.lat(), boardStop.lon(), transferHub.lat(), transferHub.lon()) * 1.28);
            LegTariff t1 = computeCityBusLegTariff(leg1Km, ctx);
            legs.add(new JourneyLeg(
                    step++,
                    "১ম বাস",
                    "bus",
                    "১ম বাস (" + BanglaNumberUtil.formatNumber(leg1Buses.size()) + "টি অপশন)",
                    "/images/vehicles/bus.jpg",
                    boardStop.nameBn(),
                    transferHub.nameBn(),
                    boardStop.lat(), boardStop.lon(),
                    transferHub.lat(), transferHub.lon(),
                    leg1Km,
                    Math.max(8, (int) Math.round((leg1Km / 16.5) * 60) + 6),
                    t1.regularGroupTotal(),
                    t1.studentGroupTotal(),
                    t1.activeGroupTotal(),
                    boardStop.nameBn() + " থেকে " + joinTopBusNames(leg1Buses, 3) + " বাসে উঠে " + transferHub.nameBn() + " মোড়ে নামুন",
                    extractIntermediateStops(leg1Buses.get(0)),
                    leg1Buses
            ));

            // 2nd Bus: transferHub -> alightStop
            double leg2Km = Math.max(1.2, BanglaNumberUtil.haversineKm(
                    transferHub.lat(), transferHub.lon(), alightStop.lat(), alightStop.lon()) * 1.28);
            LegTariff t2 = computeCityBusLegTariff(leg2Km, ctx);
            legs.add(new JourneyLeg(
                    step++,
                    "২য় বাস (পরিবর্তন)",
                    "bus",
                    "২য় বাস (" + BanglaNumberUtil.formatNumber(leg2Buses.size()) + "টি অপশন)",
                    "/images/vehicles/bus.jpg",
                    transferHub.nameBn(),
                    alightStop.nameBn(),
                    transferHub.lat(), transferHub.lon(),
                    alightStop.lat(), alightStop.lon(),
                    leg2Km,
                    Math.max(8, (int) Math.round((leg2Km / 16.5) * 60) + 7),
                    t2.regularGroupTotal(),
                    t2.studentGroupTotal(),
                    t2.activeGroupTotal(),
                    transferHub.nameBn() + " থেকে বাস পরিবর্তন করে " + joinTopBusNames(leg2Buses, 3) + " বাসে " + alightStop.nameBn() + " নামুন",
                    extractIntermediateStops(leg2Buses.get(0)),
                    leg2Buses
            ));
        }

        // Check Last-Mile Remaining-Road Feeder (Alighting Bus Stop -> Final Destination)
        double destGapAirKm = BanglaNumberUtil.haversineKm(
                alightStop.lat(), alightStop.lon(), ctx.destination().lat(), ctx.destination().lon());
        if (!ctx.destination().id().equals(alightStop.id()) && destGapAirKm > 0.18) {
            legs.add(buildFeederLeg(step, "বাকি পথ · সংযোগ বাহন", alightStop, ctx.destination(), destGapAirKm * 1.28, ctx));
        }

        return summarizePlan(
                planId,
                titleBn,
                badgeBn,
                transferHub == null,
                transferHub == null ? List.of() : List.of(transferHub),
                legs
        );
    }

    private JourneyPlan tryThreeBusFallback(RouteContext ctx, LocationPoint boardStop, LocationPoint alightStop) {
        for (String midHubId : List.of("dhk-farmgate", "dhk-mohakhali", "dhk-mirpur-10", "dhk-shahbagh", "dhk-kuril")) {
            LocationPoint midHub = locationRepo.findById(midHubId);
            if (midHub == null || midHubId.equals(boardStop.id()) || midHubId.equals(alightStop.id())) continue;
            List<BusSegmentDetail> first = busRepo.findDirectBuses(boardStop.id(), midHubId);
            if (first.isEmpty()) continue;
            TransferCandidate secondPair = findBestTwoBusTransfer(midHub, alightStop);
            if (secondPair == null) continue;

            List<JourneyLeg> legs = new ArrayList<>();
            int step = 1;
            double gap1 = BanglaNumberUtil.haversineKm(ctx.origin().lat(), ctx.origin().lon(), boardStop.lat(), boardStop.lon());
            if (!ctx.origin().id().equals(boardStop.id()) && gap1 > 0.18) {
                legs.add(buildFeederLeg(step++, "শুরুর সংযোগ পথ", ctx.origin(), boardStop, gap1 * 1.28, ctx));
            }

            double km1 = Math.max(1.2, BanglaNumberUtil.haversineKm(boardStop.lat(), boardStop.lon(), midHub.lat(), midHub.lon()) * 1.28);
            LegTariff t1 = computeCityBusLegTariff(km1, ctx);
            legs.add(new JourneyLeg(step++, "১ম বাস", "bus", "১ম বাস", "/images/vehicles/bus.jpg",
                    boardStop.nameBn(), midHub.nameBn(), boardStop.lat(), boardStop.lon(), midHub.lat(), midHub.lon(),
                    km1, 20, t1.regularGroupTotal(), t1.studentGroupTotal(), t1.activeGroupTotal(),
                    boardStop.nameBn() + " থেকে " + joinTopBusNames(first, 3) + " বাসে " + midHub.nameBn() + " নামুন",
                    extractIntermediateStops(first.get(0)), first));

            LocationPoint hub2 = secondPair.transferHub();
            double km2 = Math.max(1.2, BanglaNumberUtil.haversineKm(midHub.lat(), midHub.lon(), hub2.lat(), hub2.lon()) * 1.28);
            LegTariff t2 = computeCityBusLegTariff(km2, ctx);
            legs.add(new JourneyLeg(step++, "২য় বাস", "bus", "২য় বাস", "/images/vehicles/bus.jpg",
                    midHub.nameBn(), hub2.nameBn(), midHub.lat(), midHub.lon(), hub2.lat(), hub2.lon(),
                    km2, 20, t2.regularGroupTotal(), t2.studentGroupTotal(), t2.activeGroupTotal(),
                    midHub.nameBn() + " থেকে " + joinTopBusNames(secondPair.firstLegBuses(), 3) + " বাসে " + hub2.nameBn() + " নামুন",
                    extractIntermediateStops(secondPair.firstLegBuses().get(0)), secondPair.firstLegBuses()));

            double km3 = Math.max(1.2, BanglaNumberUtil.haversineKm(hub2.lat(), hub2.lon(), alightStop.lat(), alightStop.lon()) * 1.28);
            LegTariff t3 = computeCityBusLegTariff(km3, ctx);
            legs.add(new JourneyLeg(step++, "৩য় বাস", "bus", "৩য় বাস", "/images/vehicles/bus.jpg",
                    hub2.nameBn(), alightStop.nameBn(), hub2.lat(), hub2.lon(), alightStop.lat(), alightStop.lon(),
                    km3, 20, t3.regularGroupTotal(), t3.studentGroupTotal(), t3.activeGroupTotal(),
                    hub2.nameBn() + " থেকে " + joinTopBusNames(secondPair.secondLegBuses(), 3) + " বাসে " + alightStop.nameBn() + " নামুন",
                    extractIntermediateStops(secondPair.secondLegBuses().get(0)), secondPair.secondLegBuses()));

            double gap2 = BanglaNumberUtil.haversineKm(alightStop.lat(), alightStop.lon(), ctx.destination().lat(), ctx.destination().lon());
            if (!ctx.destination().id().equals(alightStop.id()) && gap2 > 0.18) {
                legs.add(buildFeederLeg(step, "বাকি পথ · সংযোগ বাহন", alightStop, ctx.destination(), gap2 * 1.28, ctx));
            }
            return summarizePlan("plan-3bus", "মাল্টি-বাস সংযোগ রুট", "ট্রান্সফার গাইড", false, List.of(midHub, hub2), legs);
        }
        return null;
    }

    // =========================================================================
    // METRO RAIL + BUS / RICKSHAW HYBRID PLANNER (FASTEST JAM-FREE OPTION)
    // =========================================================================
    private LocationPoint resolveMetroStationStrict(LocationPoint point) {
        if (point.metroStationIndex() >= 0 && locationRepo.findById(point.id()) != null) {
            return point;
        }
        return locationRepo.findNearestMetroStation(point.lat(), point.lon(), 6.0);
    }

    private JourneyPlan tryBuildMetroHybridPlan(RouteContext ctx) {
        LocationPoint startMetro = resolveMetroStationStrict(ctx.origin());
        LocationPoint endMetro = resolveMetroStationStrict(ctx.destination());

        if (startMetro == null || endMetro == null || startMetro.metroStationIndex() == endMetro.metroStationIndex()) {
            return null;
        }
        int stationHops = Math.abs(startMetro.metroStationIndex() - endMetro.metroStationIndex());

        double firstGapAir = BanglaNumberUtil.haversineKm(ctx.origin().lat(), ctx.origin().lon(), startMetro.lat(), startMetro.lon());
        double lastGapAir = BanglaNumberUtil.haversineKm(endMetro.lat(), endMetro.lon(), ctx.destination().lat(), ctx.destination().lon());

        List<JourneyLeg> legs = new ArrayList<>();
        List<LocationPoint> hubs = new ArrayList<>();
        int step = 1;

        // First leg to Metro station (ALWAYS show before-Metro walk/rickshaw/bus if not starting at the station!)
        if (!ctx.origin().id().equals(startMetro.id()) && firstGapAir > 0.05) {
            LocationPoint originBusStop = resolveBusStop(ctx.origin());
            List<BusSegmentDetail> feederBuses = (originBusStop != null && firstGapAir > 2.2)
                    ? busRepo.findDirectBuses(originBusStop.id(), startMetro.id())
                    : List.of();
            if (!feederBuses.isEmpty()) {
                double gapToStop = BanglaNumberUtil.haversineKm(ctx.origin().lat(), ctx.origin().lon(), originBusStop.lat(), originBusStop.lon());
                if (!originBusStop.id().equals(ctx.origin().id()) && gapToStop > 0.05) {
                    legs.add(buildFeederLeg(step++, "বাসস্টপে যাওয়ার পথ", ctx.origin(), originBusStop, gapToStop * 1.25, ctx));
                }
                double bKm = Math.max(0.8, BanglaNumberUtil.haversineKm(originBusStop.lat(), originBusStop.lon(), startMetro.lat(), startMetro.lon()) * 1.28);
                LegTariff bt = computeCityBusLegTariff(bKm, ctx);
                legs.add(new JourneyLeg(step++, "মেট্রো স্টেশনে যাওয়ার বাস", "bus", "সংযোগকারী বাস", "/images/vehicles/bus.jpg",
                        originBusStop.nameBn(), startMetro.nameBn(), originBusStop.lat(), originBusStop.lon(), startMetro.lat(), startMetro.lon(),
                        bKm, Math.max(8, (int) Math.round((bKm / 17.0) * 60) + 4),
                        bt.regularGroupTotal(), bt.studentGroupTotal(), bt.activeGroupTotal(),
                        originBusStop.nameBn() + " থেকে " + joinTopBusNames(feederBuses, 3) + " বাসে " + startMetro.nameBn() + " মেট্রো স্টেশনে যান",
                        extractIntermediateStops(feederBuses.get(0)), feederBuses));
            } else {
                legs.add(buildFeederLeg(step++, "মেট্রো স্টেশনে যাওয়ার পথ", ctx.origin(), startMetro, firstGapAir * 1.25, ctx));
            }
            hubs.add(startMetro);
        }

        // Metro Rail Trunk Leg with EXACT curved MRT-6 elevated viaduct geometry!
        int sjtSingle = BangladeshFareKnowledgeBase.getMetroFare(startMetro.metroStationIndex(), endMetro.metroStationIndex());
        int metroGroupFare = sjtSingle * Math.max(1, ctx.passengerCount()) * ctx.tripMultiplier();
        int metroMins = (stationHops * 2 + 4) * ctx.tripMultiplier();
        double metroKm = Math.max(2.0, stationHops * 1.35);

        List<double[]> metroTrackCoords = BangladeshFareKnowledgeBase.getMetroViaductTrack(
                startMetro.metroStationIndex(), endMetro.metroStationIndex()
        );
        int dir = startMetro.metroStationIndex() <= endMetro.metroStationIndex() ? 1 : -1;

        List<String> passedStations = new ArrayList<>();
        for (int idx = startMetro.metroStationIndex() + dir; idx != endMetro.metroStationIndex(); idx += dir) {
            passedStations.add(BangladeshFareKnowledgeBase.getMetroStationNameBn(idx));
        }

        legs.add(new JourneyLeg(
                step++,
                "ঢাকা মেট্রোরেল (MRT-6)",
                "metro",
                "মেট্রোরেল (" + BanglaNumberUtil.formatNumber(stationHops) + " স্টেশন)",
                "/images/vehicles/metro.jpg",
                startMetro.nameBn(),
                endMetro.nameBn(),
                startMetro.lat(), startMetro.lon(),
                endMetro.lat(), endMetro.lon(),
                metroKm,
                metroMins,
                metroGroupFare,
                metroGroupFare,
                metroGroupFare,
                startMetro.nameBn() + " মেট্রো স্টেশন থেকে ট্রেনে উঠে " + endMetro.nameBn() + " স্টেশনে নামুন (এমআরটি পাসে ১০% ছাড়)",
                passedStations,
                List.of(),
                metroTrackCoords
        ));

        // Remaining road from Metro station to final destination (ALWAYS show after-Metro walk/rickshaw/bus!)
        if (!ctx.destination().id().equals(endMetro.id()) && lastGapAir > 0.05) {
            hubs.add(endMetro);
            LocationPoint destBusStop = resolveBusStop(ctx.destination());
            List<BusSegmentDetail> onwardBuses = (destBusStop != null && lastGapAir > 2.2 && !destBusStop.id().equals(endMetro.id()))
                    ? busRepo.findDirectBuses(endMetro.id(), destBusStop.id())
                    : List.of();

            if (!onwardBuses.isEmpty()) {
                double bKm = BanglaNumberUtil.haversineKm(endMetro.lat(), endMetro.lon(), destBusStop.lat(), destBusStop.lon()) * 1.28;
                LegTariff bt = computeCityBusLegTariff(bKm, ctx);
                legs.add(new JourneyLeg(step++, "মেট্রোর পরবর্তী বাস", "bus", "সংযোগকারী বাস", "/images/vehicles/bus.jpg",
                        endMetro.nameBn(), destBusStop.nameBn(), endMetro.lat(), endMetro.lon(), destBusStop.lat(), destBusStop.lon(),
                        bKm, Math.max(8, (int) Math.round((bKm / 17.0) * 60) + 5),
                        bt.regularGroupTotal(), bt.studentGroupTotal(), bt.activeGroupTotal(),
                        endMetro.nameBn() + " স্টেশনের নিচে নেমে " + joinTopBusNames(onwardBuses, 3) + " বাসে " + destBusStop.nameBn() + " যান",
                        extractIntermediateStops(onwardBuses.get(0)), onwardBuses));

                double tailGap = BanglaNumberUtil.haversineKm(destBusStop.lat(), destBusStop.lon(), ctx.destination().lat(), ctx.destination().lon());
                if (!destBusStop.id().equals(ctx.destination().id()) && tailGap > 0.05) {
                    legs.add(buildFeederLeg(step, "বাকি পথ · সংযোগ বাহন", destBusStop, ctx.destination(), tailGap * 1.25, ctx));
                }
            } else {
                legs.add(buildFeederLeg(step, "মেট্রোর পরের বাকি পথ", endMetro, ctx.destination(), lastGapAir * 1.25, ctx));
            }
        }

        boolean needsFeeder = legs.size() > 1;
        return summarizePlan(
                "plan-metro-hybrid",
                needsFeeder ? "মেট্রোরেল + সংযোগ বাহন রুট (জ্যামমুক্ত)" : "সরাসরি মেট্রোরেল রুট",
                "জ্যামমুক্ত দ্রুততম",
                !needsFeeder,
                hubs,
                legs
        );
    }

    // =========================================================================
    // INTERCITY & ALL-64-DISTRICT MULTI-STAGE JOURNEY PLANNER
    // =========================================================================
    private List<JourneyPlan> buildIntercityJourneyPlans(RouteContext ctx) {
        List<JourneyPlan> plans = new ArrayList<>();
        String origDist = ctx.origin().districtBn();
        String destDist = ctx.destination().districtBn();

        CuratedIntercityTariff directCurated = BangladeshFareKnowledgeBase.lookupIntercityCorridor(origDist, destDist);
        boolean involvesDhaka = "ঢাকা".equals(origDist) || "ঢাকা".equals(destDist)
                || "গাজীপুর".equals(origDist) || "নারায়ণগঞ্জ".equals(origDist);

        if (directCurated != null || involvesDhaka || ctx.origin().divisionBn().equals(ctx.destination().divisionBn())) {
            // Plan A: Intercity Coach + Local Terminal Feeder & Last-Mile Vehicle (e.g. Sajek Chander Gari / Campus Auto)
            plans.add(buildDirectIntercityBusPlan(ctx, directCurated));
        } else {
            // Cross-country District A -> District B where buses/trains transfer via Dhaka (or regional hub)
            plans.add(buildViaDhakaIntercityTransferPlan(ctx));
            // Also provide direct night-coach/regional highway alternative if within moderate distance
            plans.add(buildDirectIntercityBusPlan(ctx, null));
        }

        // Plan B: Train + Local Feeder Plan if both districts are connected to Bangladesh Railway
        String origNormRail = BangladeshRailwayRepository.normalizeRailDistrict(origDist);
        String destNormRail = BangladeshRailwayRepository.normalizeRailDistrict(destDist);
        if (!origNormRail.equals(destNormRail)
                && BangladeshRailwayRepository.isDistrictRailConnected(origDist)
                && BangladeshRailwayRepository.isDistrictRailConnected(destDist)) {
            plans.add(buildIntercityTrainComboPlan(ctx));
        }

        return plans;
    }

    private JourneyPlan buildDirectIntercityBusPlan(RouteContext ctx, CuratedIntercityTariff curated) {
        List<JourneyLeg> legs = new ArrayList<>();
        List<LocationPoint> hubs = new ArrayList<>();
        int step = 1;

        LocationPoint originTerminal = pickDepartureTerminal(ctx.origin(), ctx.destination());
        LocationPoint destDistrictHub = findDistrictHubOrSelf(ctx.destination());

        // Step 1: Reaching the Intercity Bus Terminal if user starts from an inner neighborhood/campus
        double firstGapAir = BanglaNumberUtil.haversineKm(
                ctx.origin().lat(), ctx.origin().lon(), originTerminal.lat(), originTerminal.lon());
        if (!ctx.origin().id().equals(originTerminal.id()) && firstGapAir > 0.6) {
            LocationPoint nearStop = resolveBusStop(ctx.origin());
            LocationPoint termStop = resolveBusStop(originTerminal);
            List<BusSegmentDetail> cityBuses = (nearStop != null && termStop != null && !nearStop.id().equals(termStop.id()))
                    ? busRepo.findDirectBuses(nearStop.id(), termStop.id())
                    : List.of();
            if (!cityBuses.isEmpty()) {
                double fKm = firstGapAir * 1.28;
                LegTariff t = computeCityBusLegTariff(fKm, ctx);
                legs.add(new JourneyLeg(step++, "টার্মিনালে যাওয়ার বাস", "bus", "সিটি বাস / সিএনজি", "/images/vehicles/bus.jpg",
                        ctx.origin().nameBn(), originTerminal.nameBn(), ctx.origin().lat(), ctx.origin().lon(), originTerminal.lat(), originTerminal.lon(),
                        fKm, Math.max(12, (int) Math.round((fKm / 17.0) * 60) + 6),
                        t.regularGroupTotal(), t.studentGroupTotal(), t.activeGroupTotal(),
                        ctx.origin().nameBn() + " থেকে " + joinTopBusNames(cityBuses, 3) + " বাসে (অথবা সিএনজিতে) " + originTerminal.nameBn() + " কাউন্টারে যান",
                        extractIntermediateStops(cityBuses.get(0)), cityBuses));
            } else {
                legs.add(buildFeederLeg(step++, "টার্মিনালে যাওয়ার পথ", ctx.origin(), originTerminal, firstGapAir * 1.28, ctx));
            }
            hubs.add(originTerminal);
        }

        // Special Tourist / Hill Tract Connector detection (e.g. Sajek Valley transfers at Khagrachhari!)
        boolean isSajek = "tour-sajek".equals(ctx.destination().id());
        LocationPoint rawDrop = isSajek
                ? locationRepo.findById("dist-khagrachhari")
                : destDistrictHub;
        final LocationPoint finalDrop = rawDrop != null ? rawDrop : ctx.destination();

        double mainKm = Math.max(20.0, ctx.roadDistanceKm() - (firstGapAir * 1.1));
        int bridgePerSeat = (ctx.crossesPadmaBridge() ? 65 : 0) + (ctx.crossesJamunaBridge() ? 25 : 0);
        int singleNonAc = (curated != null && curated.nonAcBus() > 0)
                ? curated.nonAcBus()
                : Math.max(70, BanglaNumberUtil.roundToStep((mainKm * 2.50) + bridgePerSeat, 10));
        if (isSajek) {
            singleNonAc = 900; // Dhaka -> Khagrachhari standard coach
        }
        int groupCoachFare = singleNonAc * Math.max(1, ctx.passengerCount()) * ctx.tripMultiplier();

        List<String> coachOps = (curated != null && !curated.busOperators().isEmpty())
                ? curated.busOperators()
                : (isSajek
                    ? List.of("শান্তি পরিবহন", "শ্যামলী পরিবহন", "হানিফ এন্টারপ্রাইজ", "সেন্টমার্টিন হুন্দাই", "সৌদিয়া")
                    : List.of("হানিফ এন্টারপ্রাইজ", "শ্যামলী পরিবহন", "গ্রিন লাইন", "এনা পরিবহন", "সোহাগ পরিবহন"));

        List<BusSegmentDetail> intercityDetails = coachOps.stream()
                .map(op -> new BusSegmentDetail(
                        "ic-" + Math.abs(op.hashCode()),
                        op,
                        originTerminal.nameBn() + " ⇄ " + finalDrop.nameBn(),
                        "নন-এসি ও এসি কোচ",
                        false,
                        originTerminal.nameBn(),
                        finalDrop.nameBn(),
                        0,
                        List.of(originTerminal.nameBn(), finalDrop.nameBn()),
                        List.of(originTerminal.nameBn(),
                                ctx.crossesPadmaBridge() ? "পদ্মা সেতু এক্সপ্রেসওয়ে" : (ctx.crossesJamunaBridge() ? "যমুনা সেতু মহাসড়ক" : "জাতীয় মহাসড়ক"),
                                finalDrop.nameBn())
                ))
                .toList();
        legs.add(new JourneyLeg(
                step++,
                "আন্তঃজেলা বাস",
                "intercity",
                "দূরপাল্লার কোচ (" + BanglaNumberUtil.formatNumber(coachOps.size()) + "টি পরিবহন)",
                "/images/vehicles/coach.jpg",
                originTerminal.nameBn(),
                finalDrop.nameBn(),
                originTerminal.lat(), originTerminal.lon(),
                finalDrop.lat(), finalDrop.lon(),
                mainKm,
                Math.max(45, (int) Math.round((mainKm / 52.0) * 60) + 15) * ctx.tripMultiplier(),
                groupCoachFare,
                groupCoachFare,
                groupCoachFare,
                originTerminal.nameBn() + " থেকে " + String.join(", ", coachOps.subList(0, Math.min(3, coachOps.size()))) + " বাসে " + finalDrop.nameBn() + " নামুন",
                ctx.crossesPadmaBridge() ? List.of("পদ্মা সেতু এক্সপ্রেসওয়ে") : (ctx.crossesJamunaBridge() ? List.of("যমুনা বহুমুখী সেতু") : List.of()),
                intercityDetails
        ));

        // Step 3: Remaining road from District Bus Terminal to Final Destination (Sajek Chander Gari / Campus / Upazila)
        double lastGapAir = BanglaNumberUtil.haversineKm(
                finalDrop.lat(), finalDrop.lon(), ctx.destination().lat(), ctx.destination().lon());
        if (!finalDrop.id().equals(ctx.destination().id()) && lastGapAir > 0.5) {
            hubs.add(finalDrop);
            if (isSajek) {
                int chanderSeat = 350 * Math.max(1, ctx.passengerCount()) * ctx.tripMultiplier();
                legs.add(new JourneyLeg(
                        step,
                        "বাকি পাহাড়ি পথ · চান্দের গাড়ি / সিএনজি",
                        "feeder",
                        "চান্দের গাড়ি (জিপ) / মাহিন্দ্রা / সিএনজি",
                        "/images/vehicles/cng.jpg",
                        finalDrop.nameBn(),
                        ctx.destination().nameBn(),
                        finalDrop.lat(), finalDrop.lon(),
                        ctx.destination().lat(), ctx.destination().lon(),
                        67.0,
                        135 * ctx.tripMultiplier(),
                        chanderSeat,
                        chanderSeat,
                        chanderSeat,
                        "খাগড়াছড়ি শাপলা চত্বর থেকে লোকাল চান্দের গাড়ি/সিএনজি (জনপ্রতি ~৳৩৫০ বা রিজার্ভ ৳৪,৫০০) নিয়ে বাঘাইহাট আর্মি এসকর্ট হয়ে সাজেক ভ্যালি যান",
                        List.of("দীঘিনালা", "বাঘাইহাট চেকপোস্ট", "মাচালং", "রুইলুই পাড়া সাজেক"),
                        List.of()
                ));
            } else {
                legs.add(buildFeederLeg(step, "বাকি পথ · স্থানীয় বাহন", finalDrop, ctx.destination(), lastGapAir * 1.25, ctx));
            }
        }

        return summarizePlan(
                "plan-intercity-direct",
                legs.size() == 1 ? "সরাসরি আন্তঃজেলা বাস রুট" : "টার্মিনাল সংযোগ + আন্তঃজেলা বাস গাইড",
                "পূর্ণাঙ্গ ভ্রমণ গাইড",
                legs.size() == 1,
                hubs,
                legs
        );
    }

    private JourneyPlan buildViaDhakaIntercityTransferPlan(RouteContext ctx) {
        LocationPoint dhakaHub = locationRepo.findById("dist-dhaka");
        CuratedIntercityTariff leg1Curated = BangladeshFareKnowledgeBase.lookupIntercityCorridor(ctx.origin().districtBn(), "ঢাকা");
        CuratedIntercityTariff leg2Curated = BangladeshFareKnowledgeBase.lookupIntercityCorridor("ঢাকা", ctx.destination().districtBn());

        double km1 = Math.max(40.0, BanglaNumberUtil.haversineKm(ctx.origin().lat(), ctx.origin().lon(), dhakaHub.lat(), dhakaHub.lon()) * 1.24);
        double km2 = Math.max(40.0, BanglaNumberUtil.haversineKm(dhakaHub.lat(), dhakaHub.lon(), ctx.destination().lat(), ctx.destination().lon()) * 1.24);

        int single1 = (leg1Curated != null && leg1Curated.nonAcBus() > 0) ? leg1Curated.nonAcBus() : BanglaNumberUtil.roundToStep(km1 * 2.50, 10);
        int single2 = (leg2Curated != null && leg2Curated.nonAcBus() > 0) ? leg2Curated.nonAcBus() : BanglaNumberUtil.roundToStep(km2 * 2.50, 10);

        int mult = Math.max(1, ctx.passengerCount()) * ctx.tripMultiplier();
        List<String> ops1 = (leg1Curated != null && !leg1Curated.busOperators().isEmpty())
                ? leg1Curated.busOperators() : List.of("হানিফ এন্টারপ্রাইজ", "শ্যামলী পরিবহন", "এনা পরিবহন");
        List<String> ops2 = (leg2Curated != null && !leg2Curated.busOperators().isEmpty())
                ? leg2Curated.busOperators() : List.of("গ্রিন লাইন", "হানিফ এন্টারপ্রাইজ", "সোহাগ পরিবহন", "দেশ ট্রাভেলস");

        List<BusSegmentDetail> b1 = ops1.stream().map(op -> new BusSegmentDetail(
                "ic1-" + Math.abs(op.hashCode()), op, ctx.origin().districtBn() + " ⇄ ঢাকা", "আন্তঃজেলা কোচ", false,
                ctx.origin().nameBn(), "ঢাকা টার্মিনাল", 0, List.of(ctx.origin().nameBn(), "ঢাকা"), List.of(ctx.origin().nameBn(), "ঢাকা")
        )).toList();

        List<BusSegmentDetail> b2 = ops2.stream().map(op -> new BusSegmentDetail(
                "ic2-" + Math.abs(op.hashCode()), op, "ঢাকা ⇄ " + ctx.destination().districtBn(), "আন্তঃজেলা কোচ", false,
                "ঢাকা টার্মিনাল", ctx.destination().nameBn(), 0, List.of("ঢাকা", ctx.destination().nameBn()), List.of("ঢাকা", ctx.destination().nameBn())
        )).toList();

        List<JourneyLeg> legs = new ArrayList<>();
        legs.add(new JourneyLeg(1, "১ম আন্তঃজেলা বাস", "intercity", "১ম কোচ (" + ctx.origin().districtBn() + " → ঢাকা)", "/images/vehicles/coach.jpg",
                ctx.origin().nameBn(), "ঢাকা (টার্মিনাল ট্রান্সফার)", ctx.origin().lat(), ctx.origin().lon(), dhakaHub.lat(), dhakaHub.lon(),
                km1, (int) Math.round((km1 / 52.0) * 60) * ctx.tripMultiplier(),
                single1 * mult, single1 * mult, single1 * mult,
                ctx.origin().nameBn() + " থেকে " + String.join(", ", ops1.subList(0, Math.min(3, ops1.size()))) + " বাসে ঢাকা নামুন",
                List.of(), b1));

        legs.add(new JourneyLeg(2, "২য় আন্তঃজেলা বাস (ঢাকা পরিবর্তন)", "intercity", "২য় কোচ (ঢাকা → " + ctx.destination().districtBn() + ")", "/images/vehicles/coach.jpg",
                "ঢাকা টার্মিনাল", ctx.destination().nameBn(), dhakaHub.lat(), dhakaHub.lon(), ctx.destination().lat(), ctx.destination().lon(),
                km2, (int) Math.round((km2 / 52.0) * 60) * ctx.tripMultiplier(),
                single2 * mult, single2 * mult, single2 * mult,
                "ঢাকা থেকে বাস পরিবর্তন করে " + String.join(", ", ops2.subList(0, Math.min(3, ops2.size()))) + " বাসে " + ctx.destination().nameBn() + " যান",
                List.of(), b2));

        return summarizePlan("plan-via-dhaka", "ঢাকা হয়ে ২-ধাপে আন্তঃজেলা বাস রুট", "ট্রান্সফার গাইড", false, List.of(dhakaHub), legs);
    }

    private JourneyPlan buildIntercityTrainComboPlan(RouteContext ctx) {
        List<JourneyLeg> legs = new ArrayList<>();
        List<LocationPoint> hubs = new ArrayList<>();
        int step = 1;

        String origDist = ctx.origin().districtBn();
        String destDist = ctx.destination().districtBn();
        RailwayCorridor directCorridor = BangladeshRailwayRepository.lookup(origDist, destDist);

        boolean padmaRailDest = Set.of("খুলনা", "যশোর", "নড়াইল", "ফরিদপুর", "রাজবাড়ী", "গোপালগঞ্জ", "কুষ্টিয়া", "চুয়াডাঙ্গা")
                .contains(destDist) || Set.of("খুলনা", "যশোর", "নড়াইল", "ফরিদপুর", "রাজবাড়ী", "গোপালগঞ্জ", "কুষ্টিয়া", "চুয়াডাঙ্গা").contains(origDist);

        LocationPoint startStation = pickRailStationForPoint(ctx.origin(), padmaRailDest);
        LocationPoint endStation = pickRailStationForPoint(ctx.destination(), padmaRailDest);

        // Step 1: Reach origin railway station (City Bus if direct route to Kamalapur/Airport exists, else Feeder)
        double gap1 = BanglaNumberUtil.haversineKm(ctx.origin().lat(), ctx.origin().lon(), startStation.lat(), startStation.lon());
        if (!ctx.origin().id().equals(startStation.id()) && gap1 > 0.25) {
            LocationPoint nearStop = resolveBusStop(ctx.origin());
            LocationPoint stStop = resolveBusStop(startStation);
            List<BusSegmentDetail> feederBuses = (nearStop != null && stStop != null && !nearStop.id().equals(stStop.id()))
                    ? busRepo.findDirectBuses(nearStop.id(), stStop.id())
                    : List.of();
            if (!feederBuses.isEmpty() && nearStop.id().equals(ctx.origin().id())) {
                double fKm = gap1 * 1.28;
                LegTariff t = computeCityBusLegTariff(fKm, ctx);
                legs.add(new JourneyLeg(step++, "স্টেশনে যাওয়ার বাস", "bus", "সিটি বাস / সিএনজি", "/images/vehicles/bus.jpg",
                        ctx.origin().nameBn(), startStation.nameBn(), ctx.origin().lat(), ctx.origin().lon(), startStation.lat(), startStation.lon(),
                        fKm, Math.max(10, (int) Math.round((fKm / 17.0) * 60) + 6),
                        t.regularGroupTotal(), t.studentGroupTotal(), t.activeGroupTotal(),
                        ctx.origin().nameBn() + " থেকে " + joinTopBusNames(feederBuses, 3) + " বাসে " + startStation.nameBn() + " যান",
                        extractIntermediateStops(feederBuses.get(0)), feederBuses));
            } else {
                legs.add(buildFeederLeg(step++, "রেলস্টেশনে যাওয়ার পথ", ctx.origin(), startStation, gap1 * 1.25, ctx));
            }
            hubs.add(startStation);
        }

        if (directCorridor != null) {
            int shovonSingle = directCorridor.shovonChair();
            int groupTrainFare = shovonSingle * Math.max(1, ctx.passengerCount()) * ctx.tripMultiplier();
            List<String> trainNames = directCorridor.trainNamesBn();
            List<String> stations = directCorridor.stationNamesBn();

            List<BusSegmentDetail> trainDetails = trainNames.stream()
                    .map(tName -> new BusSegmentDetail(
                            "tr-" + Math.abs(tName.hashCode()),
                            tName,
                            startStation.nameBn() + " ⇄ " + endStation.nameBn(),
                            "শোভন চেয়ার " + BanglaNumberUtil.formatTaka(directCorridor.shovonChair())
                                    + " · স্নিগ্ধা " + BanglaNumberUtil.formatTaka(directCorridor.snigdhaAc())
                                    + " · এসি বার্থ " + BanglaNumberUtil.formatTaka(directCorridor.acBerth()),
                            false,
                            stations.isEmpty() ? startStation.nameBn() : stations.get(0),
                            stations.isEmpty() ? endStation.nameBn() : stations.get(stations.size() - 1),
                            Math.max(0, stations.size() - 2),
                            stations,
                            stations
                    ))
                    .toList();

            List<double[]> railGeom = buildFullRailGeometry(startStation, directCorridor.railTrackCoords(), endStation);
            List<String> midStations = stations.size() > 2 ? stations.subList(1, stations.size() - 1) : List.of();

            legs.add(new JourneyLeg(
                    step++,
                    "বাংলাদেশ রেলওয়ে",
                    "train",
                    "আন্তঃনগর ট্রেন (" + BanglaNumberUtil.formatNumber(trainNames.size()) + "টি সার্ভিস)",
                    "/images/vehicles/train.jpg?v=2",
                    startStation.nameBn(),
                    endStation.nameBn(),
                    startStation.lat(), startStation.lon(),
                    endStation.lat(), endStation.lon(),
                    directCorridor.railDistanceKm(),
                    Math.max(45, (int) Math.round((directCorridor.railDistanceKm() / 58.0) * 60) + 15) * ctx.tripMultiplier(),
                    groupTrainFare,
                    groupTrainFare,
                    groupTrainFare,
                    startStation.nameBn() + " থেকে " + String.join(" / ", trainNames.subList(0, Math.min(2, trainNames.size())))
                            + " ট্রেনে উঠে " + endStation.nameBn() + " স্টেশনে নামুন (শোভন চেয়ার "
                            + BanglaNumberUtil.formatTaka(directCorridor.shovonChair())
                            + ", স্নিগ্ধা " + BanglaNumberUtil.formatTaka(directCorridor.snigdhaAc()) + ")",
                    midStations,
                    trainDetails,
                    railGeom
            ));
        } else {
            // Non-direct rail pair: 2-Train transfer via Kamalapur (Dhaka)
            RailwayCorridor leg1 = BangladeshRailwayRepository.lookup(origDist, "ঢাকা");
            RailwayCorridor leg2 = BangladeshRailwayRepository.lookup("ঢাকা", destDist);
            LocationPoint kamalapur = locationRepo.findById("dhk-kamalapur");

            if (leg1 != null && leg2 != null && kamalapur != null) {
                int mult = Math.max(1, ctx.passengerCount()) * ctx.tripMultiplier();
                int f1 = leg1.shovonChair() * mult;
                int f2 = leg2.shovonChair() * mult;

                List<BusSegmentDetail> td1 = leg1.trainNamesBn().stream().map(tn -> new BusSegmentDetail(
                        "tr1-" + Math.abs(tn.hashCode()), tn, origDist + " ⇄ ঢাকা",
                        "শোভন " + BanglaNumberUtil.formatTaka(leg1.shovonChair()) + " · স্নিগ্ধা " + BanglaNumberUtil.formatTaka(leg1.snigdhaAc()),
                        false, startStation.nameBn(), kamalapur.nameBn(), Math.max(0, leg1.stationNamesBn().size() - 2),
                        leg1.stationNamesBn(), leg1.stationNamesBn())).toList();

                List<BusSegmentDetail> td2 = leg2.trainNamesBn().stream().map(tn -> new BusSegmentDetail(
                        "tr2-" + Math.abs(tn.hashCode()), tn, "ঢাকা ⇄ " + destDist,
                        "শোভন " + BanglaNumberUtil.formatTaka(leg2.shovonChair()) + " · স্নিগ্ধা " + BanglaNumberUtil.formatTaka(leg2.snigdhaAc()),
                        false, kamalapur.nameBn(), endStation.nameBn(), Math.max(0, leg2.stationNamesBn().size() - 2),
                        leg2.stationNamesBn(), leg2.stationNamesBn())).toList();

                legs.add(new JourneyLeg(step++, "১ম আন্তঃনগর ট্রেন", "train",
                        "১ম ট্রেন (" + origDist + " → ঢাকা)", "/images/vehicles/train.jpg?v=2",
                        startStation.nameBn(), kamalapur.nameBn(), startStation.lat(), startStation.lon(), kamalapur.lat(), kamalapur.lon(),
                        leg1.railDistanceKm(), Math.max(45, (int) Math.round((leg1.railDistanceKm() / 58.0) * 60) + 15) * ctx.tripMultiplier(),
                        f1, f1, f1,
                        startStation.nameBn() + " থেকে " + leg1.trainNamesBn().get(0) + " ট্রেনে কমলাপুর (ঢাকা) নামুন",
                        leg1.stationNamesBn(), td1, buildFullRailGeometry(startStation, leg1.railTrackCoords(), kamalapur)));

                hubs.add(kamalapur);

                legs.add(new JourneyLeg(step++, "২য় আন্তঃনগর ট্রেন (ঢাকা পরিবর্তন)", "train",
                        "২য় ট্রেন (ঢাকা → " + destDist + ")", "/images/vehicles/train.jpg?v=2",
                        kamalapur.nameBn(), endStation.nameBn(), kamalapur.lat(), kamalapur.lon(), endStation.lat(), endStation.lon(),
                        leg2.railDistanceKm(), Math.max(45, (int) Math.round((leg2.railDistanceKm() / 58.0) * 60) + 15) * ctx.tripMultiplier(),
                        f2, f2, f2,
                        "কমলাপুর থেকে ট্রেন পরিবর্তন করে " + leg2.trainNamesBn().get(0) + " ট্রেনে " + endStation.nameBn() + " যান",
                        leg2.stationNamesBn(), td2, buildFullRailGeometry(kamalapur, leg2.railTrackCoords(), endStation)));
            } else {
                RailwayCorridor fallback = BangladeshRailwayRepository.estimateTelescopicFallback(origDist, destDist, ctx.roadDistanceKm());
                int f = fallback.shovonChair() * Math.max(1, ctx.passengerCount()) * ctx.tripMultiplier();
                legs.add(new JourneyLeg(step++, "বাংলাদেশ রেলওয়ে", "train", "আন্তঃনগর ট্রেন", "/images/vehicles/train.jpg?v=2",
                        startStation.nameBn(), endStation.nameBn(), startStation.lat(), startStation.lon(), endStation.lat(), endStation.lon(),
                        fallback.railDistanceKm(), Math.max(45, (int) Math.round((fallback.railDistanceKm() / 58.0) * 60) + 15) * ctx.tripMultiplier(),
                        f, f, f,
                        startStation.nameBn() + " থেকে ট্রেনে উঠে " + endStation.nameBn() + " নামুন",
                        List.of(), List.of()));
            }
        }

        double gap2 = BanglaNumberUtil.haversineKm(endStation.lat(), endStation.lon(), ctx.destination().lat(), ctx.destination().lon());
        if (!endStation.id().equals(ctx.destination().id()) && gap2 > 0.25) {
            hubs.add(endStation);
            legs.add(buildFeederLeg(step, "স্টেশন থেকে বাকি পথ", endStation, ctx.destination(), gap2 * 1.25, ctx));
        }

        return summarizePlan("plan-train-combo",
                directCorridor != null ? "বাংলাদেশ রেলওয়ে + স্টেশন সংযোগ রুট" : "২-ধাপে ট্রেন ট্রান্সফার রুট (ঢাকা হয়ে)",
                "সরকারি রেল রুট", legs.size() == 1, hubs, legs);
    }

    private LocationPoint pickRailStationForPoint(LocationPoint p, boolean padmaOnly) {
        String dist = p.districtBn();
        if ("ঢাকা".equals(dist) || "গাজীপুর".equals(dist) || "নারায়ণগঞ্জ".equals(dist)) {
            if (!padmaOnly && p.lat() > 23.81) {
                LocationPoint airport = locationRepo.findById("dhk-airport");
                if (airport != null) return airport;
            }
            LocationPoint kamalapur = locationRepo.findById("dhk-kamalapur");
            if (kamalapur != null) return kamalapur;
        }
        return findDistrictHubOrSelf(p);
    }

    private List<double[]> buildFullRailGeometry(LocationPoint startSt, List<double[]> corridorCoords, LocationPoint endSt) {
        if (corridorCoords == null || corridorCoords.isEmpty()) {
            return List.of(new double[]{startSt.lat(), startSt.lon()}, new double[]{endSt.lat(), endSt.lon()});
        }
        List<double[]> pts = new ArrayList<>(corridorCoords.size() + 2);
        pts.add(new double[]{startSt.lat(), startSt.lon()});
        pts.addAll(corridorCoords);
        pts.add(new double[]{endSt.lat(), endSt.lon()});
        return pts;
    }

    // =========================================================================
    // FIRST-MILE & LAST-MILE REMAINING-ROAD VEHICLE SELECTOR
    // =========================================================================
    private JourneyLeg buildFeederLeg(
            int stepNumber,
            String roleBn,
            LocationPoint from,
            LocationPoint to,
            double roadKm,
            RouteContext ctx
    ) {
        double km = Math.max(0.2, Math.round(roadKm * 10.0) / 10.0);
        int pax = Math.max(1, ctx.passengerCount());
        int legsMult = ctx.tripMultiplier();

        if (km <= WALK_THRESHOLD_KM) {
            int walkMin = Math.max(2, (int) Math.round((km / 4.8) * 60)) * legsMult;
            return new JourneyLeg(
                    stepNumber, roleBn + " · হেঁটে যান", "walk", "হেঁটে যান (১ কিমির মধ্যে)", "/images/vehicles/walk.jpg",
                    from.nameBn(), to.nameBn(), from.lat(), from.lon(), to.lat(), to.lon(),
                    km, walkMin, 0, 0, 0,
                    from.nameBn() + " থেকে " + to.nameBn() + " দূরত্ব মাত্র " + BanglaNumberUtil.formatDecimal(km, 1)
                            + " কিমি (১ কিমির মধ্যে) — এই পথটুকু হেঁটে যাওয়ার নির্দেশ দেওয়া হচ্ছে",
                    List.of(), List.of()
            );
        }

        if (km <= RICKSHAW_MAX_KM) {
            int singleRickshaw = Math.max(20, BanglaNumberUtil.roundToStep(15.0 + (km * 17.5), 10));
            int units = (int) Math.ceil(pax / 2.0);
            int total = singleRickshaw * units * legsMult;
            int mins = Math.max(5, (int) Math.round((km / 11.0) * 60) + 2) * legsMult;
            return new JourneyLeg(
                    stepNumber, roleBn, "feeder", "রিকশা / ব্যাটারি অটো", "/images/vehicles/rickshaw.jpg",
                    from.nameBn(), to.nameBn(), from.lat(), from.lon(), to.lat(), to.lon(),
                    km, mins, total, total, total,
                    "বাস সরাসরি না যাওয়ায় বাকি " + BanglaNumberUtil.formatDecimal(km, 1) + " কিমি পথ রিকশা বা ব্যাটারি অটোতে " + from.nameBn() + " থেকে " + to.nameBn() + " যান",
                    List.of(), List.of()
            );
        }

        if (km <= EASYBIKE_MAX_KM) {
            int seatReg = Math.max(10, BanglaNumberUtil.roundToStep(6.0 + (km * 2.9), 5));
            int seatStu = Math.max(10, seatReg - (seatReg >= 20 ? 5 : 0));
            int regTotal = seatReg * pax * legsMult;
            int stuTotal = seatStu * pax * legsMult;
            int active = ctx.studentMode() ? stuTotal : regTotal;
            int mins = Math.max(8, (int) Math.round((km / 20.0) * 60) + 3) * legsMult;
            return new JourneyLeg(
                    stepNumber, roleBn, "feeder", "ইজিবাইক / লেগুনা (শেয়ার)", "/images/vehicles/easybike.jpg",
                    from.nameBn(), to.nameBn(), from.lat(), from.lon(), to.lat(), to.lon(),
                    km, mins, regTotal, stuTotal, active,
                    "বাকি " + BanglaNumberUtil.formatDecimal(km, 1) + " কিমি পথ লোকাল লেগুনা বা ইজিবাইক/অটোতে " + from.nameBn() + " থেকে " + to.nameBn() + " যান",
                    List.of(), List.of()
            );
        }

        // Longer remaining road (> 9 km, e.g.Patuakhali -> Kuakata or upazila road)
        int cngReserve = Math.max(80, BanglaNumberUtil.roundToStep(50.0 + (km * 14.0), 10));
        int units = (int) Math.ceil(pax / 3.0);
        int total = cngReserve * units * legsMult;
        int mins = Math.max(15, (int) Math.round((km / 34.0) * 60) + 5) * legsMult;
        return new JourneyLeg(
                stepNumber, roleBn, "feeder", "সিএনজি / লোকাল মাহিন্দ্রা", "/images/vehicles/cng.jpg",
                from.nameBn(), to.nameBn(), from.lat(), from.lon(), to.lat(), to.lon(),
                km, mins, total, total, total,
                "বাকি " + BanglaNumberUtil.formatDecimal(km, 1) + " কিমি পথ সিএনজি অটোরিকশা বা লোকাল মাহিন্দ্রা/মিনিবাসে " + to.nameBn() + " যান",
                List.of(), List.of()
        );
    }

    private JourneyPlan buildLocalTownFeederPlan(RouteContext ctx) {
        JourneyLeg singleLeg = buildFeederLeg(1, "স্থানীয় সরাসরি বাহন", ctx.origin(), ctx.destination(), ctx.roadDistanceKm(), ctx);
        return summarizePlan(
                "plan-local-town",
                "স্থানীয় শহর যাতায়াত গাইড (" + singleLeg.vehicleLabelBn() + ")",
                "স্থানীয় রুট",
                false,
                List.of(),
                List.of(singleLeg)
        );
    }

    // =========================================================================
    // HELPERS
    // =========================================================================
    private LocationPoint resolveBusStop(LocationPoint point) {
        if (busRepo.getActiveBusStopIds().contains(point.id())) {
            return point;
        }
        return busRepo.findNearestActiveBusStop(point.lat(), point.lon(), 14.0);
    }

    private LocationPoint pickDepartureTerminal(LocationPoint origin, LocationPoint dest) {
        if (!"ঢাকা".equals(origin.districtBn())) {
            return findDistrictHubOrSelf(origin);
        }
        String div = dest.divisionBn();
        if ("রাজশাহী".equals(div) || "রংপুর".equals(div)) {
            return origin.lat() > 23.81 ? locationRepo.findById("dhk-abdullahpur") : locationRepo.findById("dhk-gabtoli");
        }
        if ("ময়মনসিংহ".equals(div)) {
            return locationRepo.findById("dhk-mohakhali");
        }
        if ("বরিশাল".equals(div) || "খুলনা".equals(div)) {
            return locationRepo.findById("dhk-sayedabad");
        }
        if ("চট্টগ্রাম".equals(div) || "সিলেট".equals(div)) {
            return locationRepo.findById("dhk-sayedabad");
        }
        return locationRepo.findById("dhk-gabtoli");
    }

    private LocationPoint findDistrictHubOrSelf(LocationPoint p) {
        if (p.id().startsWith("dist-")) {
            return p;
        }
        return locationRepo.getAllDistrictHubs().stream()
                .filter(d -> d.districtBn().equals(p.districtBn()))
                .min(Comparator.comparingDouble(d -> BanglaNumberUtil.haversineKm(p.lat(), p.lon(), d.lat(), d.lon())))
                .orElse(p);
    }

    private record LegTariff(int regularGroupTotal, int studentGroupTotal, int activeGroupTotal) {}

    private LegTariff computeCityBusLegTariff(double km, RouteContext ctx) {
        int singleReg = km <= 3.7 ? 10 : Math.max(10, BanglaNumberUtil.roundToStep(km * 2.70, 5));
        int singleStu = Math.max(10, BanglaNumberUtil.roundToStep(singleReg * 0.5, 5));
        int mult = Math.max(1, ctx.passengerCount()) * ctx.tripMultiplier();
        int regTotal = singleReg * mult;
        int stuTotal = singleStu * mult;
        return new LegTariff(regTotal, stuTotal, ctx.studentMode() ? stuTotal : regTotal);
    }

    private double estimateBusLegRoadKm(LocationPoint a, LocationPoint b, RouteContext ctx) {
        if (a.id().equals(ctx.origin().id()) && b.id().equals(ctx.destination().id())) {
            return ctx.roadDistanceKm();
        }
        return BanglaNumberUtil.haversineKm(a.lat(), a.lon(), b.lat(), b.lon()) * 1.28;
    }

    private String joinTopBusNames(List<BusSegmentDetail> buses, int max) {
        List<String> names = buses.stream()
                .map(BusSegmentDetail::busNameBn)
                .limit(max)
                .toList();
        String joined = String.join(", ", names);
        if (buses.size() > max) {
            joined += " ও আরও " + BanglaNumberUtil.formatNumber(buses.size() - max) + "টি";
        }
        return joined;
    }

    private List<String> extractIntermediateStops(BusSegmentDetail detail) {
        List<String> seg = detail.segmentStopsBn();
        if (seg.size() <= 2) {
            return List.of();
        }
        return seg.subList(1, seg.size() - 1);
    }

    private JourneyPlan summarizePlan(
            String planId,
            String titleBn,
            String badgeBn,
            boolean hasDirectBus,
            List<LocationPoint> transferHubs,
            List<JourneyLeg> rawLegs
    ) {
        List<JourneyLeg> legsWithGeometry = new ArrayList<>(rawLegs.size());
        int regSum = 0;
        int stuSum = 0;
        int actSum = 0;
        int durSum = 0;
        for (JourneyLeg leg : rawLegs) {
            regSum += leg.regularFare();
            stuSum += leg.studentFare();
            actSum += leg.activeFare();
            durSum += leg.durationMin();

            List<double[]> geom = leg.legGeometry();
            if (geom == null || geom.size() < 2) {
                if (routingService != null) {
                    geom = routingService.getRoadGeometry(leg.fromLat(), leg.fromLon(), leg.toLat(), leg.toLon());
                } else {
                    geom = List.of(new double[]{leg.fromLat(), leg.fromLon()}, new double[]{leg.toLat(), leg.toLon()});
                }
            }
            legsWithGeometry.add(leg.withGeometry(geom));
        }
        int transfers = Math.max(0, legsWithGeometry.size() - 1);
        String summary = legsWithGeometry.stream()
                .map(JourneyLeg::legRoleBn)
                .reduce((a, b) -> a + " → " + b)
                .orElse("");

        return new JourneyPlan(
                planId,
                titleBn,
                badgeBn,
                summary,
                hasDirectBus,
                transfers,
                regSum,
                stuSum,
                actSum,
                durSum,
                transferHubs,
                legsWithGeometry
        );
    }
}

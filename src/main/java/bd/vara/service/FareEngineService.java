package bd.vara.service;

import bd.vara.data.BangladeshBusRouteRepository;
import bd.vara.data.BangladeshFareKnowledgeBase;
import bd.vara.data.BangladeshLocationRepository;
import bd.vara.model.FareQuote;
import bd.vara.model.JourneyPlan;
import bd.vara.model.LocationPoint;
import bd.vara.model.RouteContext;
import bd.vara.model.TransportVehicle;
import bd.vara.model.vehicles.CityBusVehicle;
import bd.vara.model.vehicles.CngAutoVehicle;
import bd.vara.model.vehicles.EasybikeLegunaVehicle;
import bd.vara.model.vehicles.IntercityBusVehicle;
import bd.vara.model.vehicles.MetroRailVehicle;
import bd.vara.model.vehicles.MotorbikeRideVehicle;
import bd.vara.model.vehicles.PedalRickshawVehicle;
import bd.vara.model.vehicles.PrivateCarRideVehicle;
import bd.vara.model.vehicles.RailwayTrainVehicle;
import bd.vara.model.vehicles.RiverLaunchVehicle;
import bd.vara.service.BangladeshRoutingService.RoadRouteData;
import bd.vara.util.BanglaNumberUtil;
import bd.vara.util.JsonUtil;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Core polymorphic Fare Calculation & Multi-Bus Step-by-Step Transit Planner Engine.
 */
public class FareEngineService {

    private final BangladeshLocationRepository locationRepository;
    private final BangladeshBusRouteRepository busRouteRepository;
    private final BangladeshRoutingService routingService;
    private final TransitJourneyPlannerService journeyPlannerService;
    private final List<TransportVehicle> vehicles;

    public FareEngineService(BangladeshLocationRepository locationRepository, BangladeshRoutingService routingService) {
        this.locationRepository = locationRepository;
        this.busRouteRepository = new BangladeshBusRouteRepository(locationRepository);
        this.routingService = routingService;
        this.journeyPlannerService = new TransitJourneyPlannerService(locationRepository, this.busRouteRepository, routingService);
        this.vehicles = List.of(
                new CityBusVehicle(this.busRouteRepository),
                new MetroRailVehicle(locationRepository),
                new PedalRickshawVehicle(),
                new EasybikeLegunaVehicle(),
                new CngAutoVehicle(),
                new MotorbikeRideVehicle(),
                new PrivateCarRideVehicle(),
                new IntercityBusVehicle(),
                new RailwayTrainVehicle(),
                new RiverLaunchVehicle()
        );
    }

    public record FareCalculationResponse(
            RouteContext context,
            List<FareQuote> quotes,
            List<JourneyPlan> journeyPlans,
            int lowestFare,
            String lowestVehicleBn,
            int fastestDurationMin,
            String fastestVehicleBn,
            int maxStudentSavings
    ) implements JsonUtil.JsonSerializable {

        @Override
        public String toJson() {
            return "{"
                    + "\"origin\":" + context.origin().toJson() + ","
                    + "\"destination\":" + context.destination().toJson() + ","
                    + "\"roadDistanceKm\":" + String.format(java.util.Locale.US, "%.2f", context.roadDistanceKm()) + ","
                    + "\"roadDistanceBn\":" + JsonUtil.quote(BanglaNumberUtil.formatDecimal(context.roadDistanceKm(), 1) + " কিমি") + ","
                    + "\"walkingRecommended\":" + context.isWalkableTrip() + ","
                    + "\"walkingDistanceBn\":" + JsonUtil.quote(BanglaNumberUtil.formatDecimal(context.walkingDistanceKm(), 1) + " কিমি") + ","
                    + "\"walkingDurationBn\":" + JsonUtil.quote(BanglaNumberUtil.formatDurationBn(
                            Math.max(2, (int) Math.round((context.walkingDistanceKm() / 4.8) * 60) * context.tripMultiplier()))) + ","
                    + "\"drivingDurationMin\":" + context.drivingDurationMin() + ","
                    + "\"drivingDurationBn\":" + JsonUtil.quote(BanglaNumberUtil.formatDurationBn(context.drivingDurationMin() * context.tripMultiplier())) + ","
                    + "\"isIntercity\":" + context.isIntercityTrip() + ","
                    + "\"crossesPadmaBridge\":" + context.crossesPadmaBridge() + ","
                    + "\"crossesJamunaBridge\":" + context.crossesJamunaBridge() + ","
                    + "\"passengerCount\":" + context.passengerCount() + ","
                    + "\"passengerCountBn\":" + JsonUtil.quote(BanglaNumberUtil.formatNumber(context.passengerCount()) + " জন") + ","
                    + "\"roundTrip\":" + context.roundTrip() + ","
                    + "\"studentMode\":" + context.studentMode() + ","
                    + "\"routingSourceBn\":" + JsonUtil.quote(context.routingSourceBn()) + ","
                    + "\"lowestFare\":" + lowestFare + ","
                    + "\"lowestFareBn\":" + JsonUtil.quote(BanglaNumberUtil.formatTaka(lowestFare)) + ","
                    + "\"lowestVehicleBn\":" + JsonUtil.quote(lowestVehicleBn) + ","
                    + "\"fastestDurationMin\":" + fastestDurationMin + ","
                    + "\"fastestDurationBn\":" + JsonUtil.quote(BanglaNumberUtil.formatDurationBn(fastestDurationMin)) + ","
                    + "\"fastestVehicleBn\":" + JsonUtil.quote(fastestVehicleBn) + ","
                    + "\"maxStudentSavings\":" + maxStudentSavings + ","
                    + "\"maxStudentSavingsBn\":" + JsonUtil.quote(BanglaNumberUtil.formatTaka(maxStudentSavings)) + ","
                    + "\"geometry\":" + JsonUtil.toJsonValue(context.geometryPoints()) + ","
                    + "\"quotes\":" + JsonUtil.toJsonValue(quotes) + ","
                    + "\"journeyPlans\":" + JsonUtil.toJsonValue(journeyPlans)
                    + "}";
        }
    }

    public FareCalculationResponse calculateAllFares(
            LocationPoint origin,
            LocationPoint destination,
            boolean studentMode,
            int passengerCount,
            boolean roundTrip
    ) {
        int safePassengers = Math.max(1, Math.min(20, passengerCount));
        RoadRouteData roadData = routingService.computeRoadRoute(origin, destination);

        boolean sameDistrict = origin.districtBn().equalsIgnoreCase(destination.districtBn());
        boolean dhakaMetro = isWithinDhakaMetro(origin) && isWithinDhakaMetro(destination);
        boolean ctgMetro = "চট্টগ্রাম".equals(origin.districtBn()) && "চট্টগ্রাম".equals(destination.districtBn())
                && roadData.distanceKm() <= 35.0;
        boolean padma = BangladeshFareKnowledgeBase.crossesPadmaBridge(origin, destination);
        boolean jamuna = BangladeshFareKnowledgeBase.crossesJamunaBridge(origin, destination);

        RouteContext ctx = new RouteContext(
                origin,
                destination,
                roadData.distanceKm(),
                roadData.drivingDurationMin(),
                sameDistrict,
                dhakaMetro,
                ctgMetro,
                padma,
                jamuna,
                safePassengers,
                roundTrip,
                studentMode,
                roadData.latLonGeometry(),
                roadData.sourceBn()
        );

        List<FareQuote> quotes = new ArrayList<>();
        for (TransportVehicle vehicle : vehicles) {
            if (vehicle.isApplicable(ctx)) {
                quotes.add(vehicle.calculateFare(ctx));
            }
        }

        quotes.sort(Comparator
                .comparing((FareQuote q) -> !isPriorityPublicTransit(q.vehicleId(), ctx))
                .thenComparingInt(FareQuote::activeTotalFare));

        List<JourneyPlan> journeyPlans = journeyPlannerService.planJourneys(ctx);

        int lowestFare = quotes.stream().mapToInt(FareQuote::activeTotalFare).min().orElse(0);
        String lowestVehicle = quotes.stream()
                .min(Comparator.comparingInt(FareQuote::activeTotalFare))
                .map(FareQuote::vehicleNameBn)
                .orElse("-");

        int fastestMin = quotes.stream().mapToInt(FareQuote::estimatedDurationMin).min().orElse(ctx.drivingDurationMin());
        String fastestVehicle = quotes.stream()
                .min(Comparator.comparingInt(FareQuote::estimatedDurationMin))
                .map(FareQuote::vehicleNameBn)
                .orElse("-");

        int maxSavings = quotes.stream().mapToInt(FareQuote::studentSavingsTotal).max().orElse(0);

        return new FareCalculationResponse(
                ctx,
                quotes,
                journeyPlans,
                lowestFare,
                lowestVehicle,
                fastestMin,
                fastestVehicle,
                maxSavings
        );
    }

    private boolean isWithinDhakaMetro(LocationPoint p) {
        double distFromFarmgate = BanglaNumberUtil.haversineKm(p.lat(), p.lon(), 23.7574, 90.3899);
        return distFromFarmgate <= 42.0
                || ("ঢাকা".equals(p.districtBn()) || "গাজীপুর".equals(p.districtBn()) || "নারায়ণগঞ্জ".equals(p.districtBn()))
                && distFromFarmgate <= 46.0;
    }

    private boolean isPriorityPublicTransit(String vehicleId, RouteContext ctx) {
        if (ctx.isIntercityTrip()) {
            return "intercity-bus".equals(vehicleId)
                    || "railway-train".equals(vehicleId)
                    || "river-launch".equals(vehicleId);
        }
        return "city-bus".equals(vehicleId)
                || "metro-rail".equals(vehicleId)
                || "rickshaw".equals(vehicleId)
                || "easybike-leguna".equals(vehicleId);
    }

    public BangladeshLocationRepository getLocationRepository() {
        return locationRepository;
    }

    public BangladeshBusRouteRepository getBusRouteRepository() {
        return busRouteRepository;
    }
}

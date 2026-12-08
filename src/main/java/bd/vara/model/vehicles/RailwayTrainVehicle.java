package bd.vara.model.vehicles;

import bd.vara.data.BangladeshRailwayRepository;
import bd.vara.data.BangladeshRailwayRepository.RailwayCorridor;
import bd.vara.model.FareQuote;
import bd.vara.model.FareQuote.BreakdownLine;
import bd.vara.model.RouteContext;
import bd.vara.model.TransportVehicle;
import bd.vara.model.VehicleCategory;
import bd.vara.util.BanglaNumberUtil;
import java.util.ArrayList;
import java.util.List;

/**
 * Official Bangladesh Railway (eticket.railway.gov.bd) Intercity Train fare calculator:
 * Shovon Chair, Snigdha (AC Chair), AC Seat, and AC Berth (all inclusive of 15% VAT).
 */
public class RailwayTrainVehicle extends TransportVehicle {

    public RailwayTrainVehicle() {
        super(
                "railway-train",
                "বাংলাদেশ রেলওয়ে",
                "/images/vehicles/train.jpg?v=2",
                VehicleCategory.INTERCITY,
                "শোভন চেয়ার · স্নিগ্ধা · এসি সিট/বার্থ",
                true,
                1,
                48.0,
                60.0,
                false,
                "বাংলাদেশ রেলওয়ে সরকারি ভাড়া তালিকা (eticket.railway.gov.bd · ভ্যাটসহ)"
        );
    }

    @Override
    public boolean isApplicable(RouteContext ctx) {
        if (ctx.roadDistanceKm() < 25.0 || ctx.sameDistrict()) {
            return false;
        }
        String origNorm = BangladeshRailwayRepository.normalizeRailDistrict(ctx.origin().districtBn());
        String destNorm = BangladeshRailwayRepository.normalizeRailDistrict(ctx.destination().districtBn());
        if (origNorm.equals(destNorm)) {
            return false;
        }
        return BangladeshRailwayRepository.isDistrictRailConnected(ctx.origin().districtBn())
                && BangladeshRailwayRepository.isDistrictRailConnected(ctx.destination().districtBn());
    }

    @Override
    public FareQuote calculateFare(RouteContext ctx) {
        String origDist = ctx.origin().districtBn();
        String destDist = ctx.destination().districtBn();
        RailwayCorridor corridor = BangladeshRailwayRepository.lookup(origDist, destDist);
        boolean isDirectCorridor = corridor != null;

        if (corridor == null) {
            // Check 2-train transfer via Dhaka (e.g., Sylhet -> Rajshahi)
            RailwayCorridor leg1 = BangladeshRailwayRepository.lookup(origDist, "ঢাকা");
            RailwayCorridor leg2 = BangladeshRailwayRepository.lookup("ঢাকা", destDist);
            if (leg1 != null && leg2 != null) {
                corridor = new RailwayCorridor(
                        origDist, destDist,
                        leg1.railDistanceKm() + leg2.railDistanceKm(),
                        leg1.shovonChair() + leg2.shovonChair(),
                        leg1.snigdhaAc() + leg2.snigdhaAc(),
                        leg1.acSeat() + leg2.acSeat(),
                        leg1.acBerth() + leg2.acBerth(),
                        List.of(
                                "১ম ট্রেন: " + leg1.trainNamesBn().get(0) + " (ঢাকা পর্যন্ত)",
                                "২য় ট্রেন: " + leg2.trainNamesBn().get(0) + " (ঢাকা থেকে)"
                        ),
                        List.of(origDist + " স্টেশন", "কমলাপুর (ঢাকা)", destDist + " স্টেশন"),
                        List.of()
                );
            } else {
                corridor = BangladeshRailwayRepository.estimateTelescopicFallback(origDist, destDist, ctx.roadDistanceKm());
            }
        }

        int shovonChair = corridor.shovonChair();
        int snigdhaAc = corridor.snigdhaAc();
        int acSeat = corridor.acSeat();
        int acBerth = corridor.acBerth();
        int mailShovon = Math.max(35, BanglaNumberUtil.roundToStep(shovonChair * 0.65, 5));

        int activeTotal = computeGroupTotal(shovonChair, ctx);

        List<BreakdownLine> breakdown = new ArrayList<>();
        breakdown.add(new BreakdownLine("শোভন চেয়ার (সরকারি হার)", BanglaNumberUtil.formatTaka(shovonChair)));
        breakdown.add(new BreakdownLine("স্নিগ্ধা (এসি চেয়ার, ১৫% ভ্যাটসহ)", BanglaNumberUtil.formatTaka(snigdhaAc)));
        breakdown.add(new BreakdownLine("এসি সিট (ভ্যাটসহ)", BanglaNumberUtil.formatTaka(acSeat)));
        breakdown.add(new BreakdownLine("এসি বার্থ (ভ্যাটসহ)", BanglaNumberUtil.formatTaka(acBerth)));
        breakdown.add(new BreakdownLine("মেইল / কমিউটার (শোভন)", BanglaNumberUtil.formatTaka(mailShovon)));
        breakdown.add(new BreakdownLine("রেলওয়ে অনলাইন চার্জ", "৳২০ · eticket.railway.gov.bd"));

        List<String> trains = corridor.trainNamesBn();
        String subtitle = trains.isEmpty()
                ? "আন্তঃনগর রেলপথ সংযোগ"
                : String.join(", ", trains.subList(0, Math.min(2, trains.size())));

        return new FareQuote(
                getId(),
                getNameBn(),
                subtitle,
                getCategory().getCode(),
                getCategory().getLabelBn(),
                getIconUrl(),
                getCapacityBn(),
                isPerSeatPricing(),
                getMaxPassengersPerUnit(),
                shovonChair,
                shovonChair,
                shovonChair,
                "স্নিগ্ধা (এসি চেয়ার)",
                snigdhaAc,
                BanglaNumberUtil.formatTaka(shovonChair) + " (শোভন চেয়ার) – " + BanglaNumberUtil.formatTaka(acBerth) + " (এসি বার্থ)",
                activeTotal,
                computePerPersonFare(activeTotal, ctx),
                activeTotal,
                false,
                0,
                "সরকারি রেলওয়ে ভাড়া তালিকা (রেল সেবা অ্যাপ বা eticket.railway.gov.bd থেকে টিকিট কাটা যায়)",
                Math.max(45, (int) Math.round((corridor.railDistanceKm() / 58.0) * 60) + 15) * ctx.tripMultiplier(),
                isDirectCorridor ? "সরকারি রেল রুট" : "ঢাকা ট্রান্সফার ট্রেন",
                false,
                "বাংলাদেশ রেলওয়ে সরকারি দূরত্ব স্ল্যাব + ১৫% ভ্যাট (এসি শ্রেণি)",
                getAuthoritySourceBn(),
                trains,
                breakdown
        );
    }
}

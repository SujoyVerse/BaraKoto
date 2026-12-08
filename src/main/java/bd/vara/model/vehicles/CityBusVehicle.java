package bd.vara.model.vehicles;

import bd.vara.data.BangladeshBusRouteRepository;
import bd.vara.data.BangladeshFareKnowledgeBase;
import bd.vara.model.BusRouteLine.BusSegmentDetail;
import bd.vara.model.FareQuote;
import bd.vara.model.FareQuote.BreakdownLine;
import bd.vara.model.LocationPoint;
import bd.vara.model.RouteContext;
import bd.vara.model.TransportVehicle;
import bd.vara.model.VehicleCategory;
import bd.vara.util.BanglaNumberUtil;
import java.util.ArrayList;
import java.util.List;

/**
 * BRTA regulated Metropolitan & Town City Bus fare calculator (Regular + Student Half-Fare),
 * integrated with BangladeshBusRouteRepository to report exact direct vs transfer bus availability.
 */
public class CityBusVehicle extends TransportVehicle {

    private static final double DHAKA_CTG_RATE_PER_KM = 2.70;
    private static final double MINIBUS_OR_DISTRICT_RATE_PER_KM = 2.55;
    private static final int MINIMUM_REGULAR_FARE = 10;
    private static final int MINIMUM_STUDENT_FARE = 10;

    private final BangladeshBusRouteRepository busRepo;

    public CityBusVehicle(BangladeshBusRouteRepository busRepo) {
        super(
                "city-bus",
                "সিটি বাস",
                "/images/vehicles/bus.jpg",
                VehicleCategory.CITY,
                "প্রতি আসন · লোকাল ও সিটিং",
                true,
                1,
                16.5,
                32.0,
                true,
                "বিআরটিএ (BRTA) নির্ধারিত হার: ২.৭০৳/কিমি, সর্বনিম্ন ১০৳"
        );
        this.busRepo = busRepo;
    }

    @Override
    public boolean isApplicable(RouteContext ctx) {
        return ctx.roadDistanceKm() <= 65.0 && (ctx.sameDistrict() || ctx.dhakaMetroArea() || ctx.chattogramMetroArea());
    }

    @Override
    public FareQuote calculateFare(RouteContext ctx) {
        double rate = (ctx.dhakaMetroArea() || ctx.chattogramMetroArea())
                ? DHAKA_CTG_RATE_PER_KM
                : MINIBUS_OR_DISTRICT_RATE_PER_KM;

        double rawOfficial = Math.max(MINIMUM_REGULAR_FARE, ctx.roadDistanceKm() * rate);
        int officialSingle = Math.max(MINIMUM_REGULAR_FARE, BanglaNumberUtil.roundToStep(rawOfficial, 5));
        if (ctx.roadDistanceKm() <= 3.7) {
            officialSingle = MINIMUM_REGULAR_FARE;
        }

        int sittingPractical = officialSingle + (ctx.roadDistanceKm() > 7.0 ? 10 : 5);
        int studentSingle = Math.max(MINIMUM_STUDENT_FARE, BanglaNumberUtil.roundToStep(officialSingle * 0.5, 5));
        int brtcStudentSingle = Math.max(5, (int) Math.round(officialSingle * 0.5));

        LocationPoint nearStart = busRepo != null ? busRepo.findNearestActiveBusStop(ctx.origin().lat(), ctx.origin().lon(), 2.2) : null;
        LocationPoint nearEnd = busRepo != null ? busRepo.findNearestActiveBusStop(ctx.destination().lat(), ctx.destination().lon(), 2.2) : null;

        List<BusSegmentDetail> exactDirect = (nearStart != null && nearEnd != null && !nearStart.id().equals(nearEnd.id()))
                ? busRepo.findDirectBuses(nearStart.id(), nearEnd.id())
                : List.of();

        List<String> operators;
        String subtitle;
        if (!exactDirect.isEmpty()) {
            operators = exactDirect.stream().map(BusSegmentDetail::busNameBn).toList();
            subtitle = "সরাসরি বাস (" + BanglaNumberUtil.formatNumber(operators.size()) + "টি): "
                    + String.join(", ", operators.subList(0, Math.min(3, operators.size())));
        } else if (ctx.dhakaMetroArea() || ctx.chattogramMetroArea()) {
            operators = BangladeshFareKnowledgeBase.suggestCityBusOperators(ctx.origin(), ctx.destination());
            subtitle = "সরাসরি ১টি বাস নেই · রুট গাইডে বাস পরিবর্তন দেখুন";
        } else {
            operators = List.of("বিআরটিসি সিটি সার্ভিস", "স্থানীয় টাউন বাস");
            subtitle = "স্থানীয় নগর পরিবহন";
        }

        int unitSelected = ctx.studentMode() ? studentSingle : officialSingle;
        int activeTotal = computeGroupTotal(unitSelected, ctx);
        int regularTotal = computeGroupTotal(officialSingle, ctx);
        int savings = ctx.studentMode() ? Math.max(0, regularTotal - activeTotal) : 0;

        List<BreakdownLine> breakdown = new ArrayList<>();
        breakdown.add(new BreakdownLine("রাস্তার দূরত্ব", BanglaNumberUtil.formatDecimal(ctx.roadDistanceKm(), 1) + " কিমি"));
        breakdown.add(new BreakdownLine("বিআরটিএ প্রতি কিমি হার", "৳" + BanglaNumberUtil.formatDecimal(rate, 2)));
        breakdown.add(new BreakdownLine("সাধারণ ভাড়া (জনপ্রতি এক বাসে)", BanglaNumberUtil.formatTaka(officialSingle)));
        breakdown.add(new BreakdownLine("ছাত্র হাফ ভাড়া (বেসরকারি বাস)", BanglaNumberUtil.formatTaka(studentSingle) + " (সর্বনিম্ন ১০৳)"));
        breakdown.add(new BreakdownLine("বিআরটিসি (BRTC) ছাত্র ভাড়া", BanglaNumberUtil.formatTaka(brtcStudentSingle) + " (৫০% ছাড়)"));
        if (exactDirect.isEmpty() && (ctx.dhakaMetroArea() || ctx.chattogramMetroArea())) {
            breakdown.add(new BreakdownLine("রুট নোট", "এই পথে বাস পরিবর্তন বা সংযোগ বাহন প্রয়োজন (উপরের রুট গাইড দেখুন)"));
        }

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
                officialSingle,
                studentSingle,
                officialSingle,
                "সিটিং / গেটলক বাস",
                sittingPractical,
                BanglaNumberUtil.formatTaka(officialSingle) + " – " + BanglaNumberUtil.formatTaka(sittingPractical),
                activeTotal,
                computePerPersonFare(activeTotal, ctx),
                regularTotal,
                ctx.studentMode(),
                savings,
                "শিক্ষাপ্রতিষ্ঠানের বৈধ আইডি কার্ড প্রদর্শন সাপেক্ষে ৫০% হাফ ভাড়া (সকাল ৭টা – রাত ১০টা)",
                estimateTravelMinutes(ctx, 8),
                ctx.studentMode() ? "হাফ ভাড়া প্রযোজ্য" : (!exactDirect.isEmpty() ? "সরাসরি বাস আছে" : "সবচেয়ে সাশ্রয়ী"),
                true,
                "সর্বোচ্চ(১০৳, দূরত্ব × " + BanglaNumberUtil.formatDecimal(rate, 2) + "৳)",
                getAuthoritySourceBn(),
                operators,
                breakdown
        );
    }
}

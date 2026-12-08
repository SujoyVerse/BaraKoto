package bd.vara.model.vehicles;

import bd.vara.data.BangladeshFareKnowledgeBase;
import bd.vara.data.BangladeshLocationRepository;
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
 * Official DMTCL Dhaka Metro Rail (MRT Line-6) station-to-station fare calculator,
 * including before-Metro and after-Metro feeder (Walk <= 1 km or Rickshaw/Auto) costs.
 */
public class MetroRailVehicle extends TransportVehicle {

    private final BangladeshLocationRepository locationRepository;

    public MetroRailVehicle(BangladeshLocationRepository locationRepository) {
        super(
                "metro-rail",
                "ঢাকা মেট্রোরেল",
                "/images/vehicles/metro.jpg",
                VehicleCategory.CITY,
                "এমআরটি লাইন-৬ · শীতাতপ নিয়ন্ত্রিত",
                true,
                1,
                35.0,
                35.0,
                false,
                "ডিএমটিসিএল (DMTCL) নির্ধারিত চার্ট: ৫৳/কিমি (সর্বনিম্ন ২০৳, সর্বোচ্চ ১০০৳)"
        );
        this.locationRepository = locationRepository;
    }

    @Override
    public boolean isApplicable(RouteContext ctx) {
        if (!ctx.dhakaMetroArea()) {
            return false;
        }
        LocationPoint startSt = resolveStation(ctx.origin());
        LocationPoint endSt = resolveStation(ctx.destination());
        return startSt != null && endSt != null && startSt.metroStationIndex() != endSt.metroStationIndex();
    }

    private LocationPoint resolveStation(LocationPoint point) {
        if (point.metroStationIndex() >= 0 && locationRepository.findById(point.id()) != null) {
            return point;
        }
        return locationRepository.findNearestMetroStation(point.lat(), point.lon(), 6.0);
    }

    private record FeederEstimate(String labelBn, double roadKm, int totalFare, int minutes) {}

    private FeederEstimate estimateStationFeeder(LocationPoint a, LocationPoint b, RouteContext ctx) {
        if (a.id().equals(b.id())) {
            return null;
        }
        double airKm = BanglaNumberUtil.haversineKm(a.lat(), a.lon(), b.lat(), b.lon());
        if (airKm <= 0.05) {
            return null;
        }
        double roadKm = Math.round(airKm * 1.25 * 10.0) / 10.0;
        int legsMult = ctx.tripMultiplier();
        int pax = Math.max(1, ctx.passengerCount());

        if (roadKm <= 1.0) {
            int mins = Math.max(2, (int) Math.round((roadKm / 4.8) * 60)) * legsMult;
            return new FeederEstimate("হেঁটে (" + BanglaNumberUtil.formatDecimal(roadKm, 1) + " কিমি)", roadKm, 0, mins);
        }
        if (roadKm <= 3.8) {
            int singleRickshaw = Math.max(20, BanglaNumberUtil.roundToStep(15.0 + (roadKm * 17.5), 10));
            int units = (int) Math.ceil(pax / 2.0);
            int mins = Math.max(5, (int) Math.round((roadKm / 11.0) * 60) + 2) * legsMult;
            return new FeederEstimate("রিকশা (" + BanglaNumberUtil.formatDecimal(roadKm, 1) + " কিমি)", roadKm, singleRickshaw * units * legsMult, mins);
        }
        int autoSeat = Math.max(15, BanglaNumberUtil.roundToStep(6.0 + (roadKm * 2.9), 5));
        int mins = Math.max(8, (int) Math.round((roadKm / 19.0) * 60) + 4) * legsMult;
        return new FeederEstimate("বাস/অটো (" + BanglaNumberUtil.formatDecimal(roadKm, 1) + " কিমি)", roadKm, autoSeat * pax * legsMult, mins);
    }

    @Override
    public FareQuote calculateFare(RouteContext ctx) {
        LocationPoint startSt = resolveStation(ctx.origin());
        LocationPoint endSt = resolveStation(ctx.destination());

        int fromIdx = startSt.metroStationIndex();
        int toIdx = endSt.metroStationIndex();
        int sjtFare = BangladeshFareKnowledgeBase.getMetroFare(fromIdx, toIdx);
        int mrtPassFare = (int) Math.round(sjtFare * 0.90);
        int stationHops = Math.abs(toIdx - fromIdx);
        int metroMinutes = Math.max(6, (stationHops * 2 + 4) * ctx.tripMultiplier());

        String fromName = BangladeshFareKnowledgeBase.getMetroStationNameBn(fromIdx);
        String toName = BangladeshFareKnowledgeBase.getMetroStationNameBn(toIdx);

        FeederEstimate beforeFeeder = estimateStationFeeder(ctx.origin(), startSt, ctx);
        FeederEstimate afterFeeder = estimateStationFeeder(endSt, ctx.destination(), ctx);

        int metroGroupFare = computeGroupTotal(sjtFare, ctx);
        int feederTotal = (beforeFeeder != null ? beforeFeeder.totalFare() : 0)
                + (afterFeeder != null ? afterFeeder.totalFare() : 0);
        int grandTotal = metroGroupFare + feederTotal;
        int totalMinutes = metroMinutes
                + (beforeFeeder != null ? beforeFeeder.minutes() : 0)
                + (afterFeeder != null ? afterFeeder.minutes() : 0);

        List<BreakdownLine> breakdown = new ArrayList<>();
        if (beforeFeeder != null) {
            breakdown.add(new BreakdownLine(
                    "মেট্রোর আগে: " + ctx.origin().nameBn() + " → " + fromName,
                    beforeFeeder.labelBn() + " · " + (beforeFeeder.totalFare() == 0 ? "ফ্রি" : BanglaNumberUtil.formatTaka(beforeFeeder.totalFare()))
            ));
        }
        breakdown.add(new BreakdownLine("মেট্রোরেল অংশ (" + BanglaNumberUtil.formatNumber(stationHops) + " স্টেশন)", fromName + " → " + toName));
        breakdown.add(new BreakdownLine("মেট্রো একক টিকিট (SJT)", BanglaNumberUtil.formatTaka(sjtFare)));
        breakdown.add(new BreakdownLine("এমআরটি / র‍্যাপিড পাস (১০% ছাড়)", BanglaNumberUtil.formatTaka(mrtPassFare)));
        if (afterFeeder != null) {
            breakdown.add(new BreakdownLine(
                    "মেট্রোর পরে: " + toName + " → " + ctx.destination().nameBn(),
                    afterFeeder.labelBn() + " · " + (afterFeeder.totalFare() == 0 ? "ফ্রি" : BanglaNumberUtil.formatTaka(afterFeeder.totalFare()))
            ));
        }
        if (feederTotal > 0) {
            breakdown.add(new BreakdownLine("সর্বমোট (মেট্রো + সংযোগ বাহন)", BanglaNumberUtil.formatTaka(grandTotal)));
        }

        StringBuilder sub = new StringBuilder();
        if (beforeFeeder != null) {
            sub.append(beforeFeeder.totalFare() == 0 ? "হেঁটে + " : "সংযোগ বাহন + ");
        }
        sub.append(fromName).append(" → ").append(toName);
        if (afterFeeder != null) {
            sub.append(afterFeeder.totalFare() == 0 ? " + হেঁটে" : " + সংযোগ বাহন");
        }

        return new FareQuote(
                getId(),
                getNameBn(),
                sub.toString(),
                getCategory().getCode(),
                getCategory().getLabelBn(),
                getIconUrl(),
                getCapacityBn(),
                isPerSeatPricing(),
                getMaxPassengersPerUnit(),
                sjtFare,
                sjtFare,
                sjtFare,
                "এমআরটি / র‍্যাপিড পাস (১০% ছাড়)",
                mrtPassFare,
                BanglaNumberUtil.formatTaka(mrtPassFare) + " (পাস) – " + BanglaNumberUtil.formatTaka(sjtFare) + " (মেট্রো টিকিট)",
                grandTotal,
                computePerPersonFare(grandTotal, ctx),
                grandTotal,
                false,
                0,
                "মেট্রোরেলে আলাদা ছাত্র হাফ ভাড়া নেই; এমআরটি/র‍্যাপিড পাসে ১০% ছাড়। স্টেশনে যাতায়াতের সংযোগ খরচসহ মোট হিসাব দেখানো হয়েছে।",
                totalMinutes,
                "জ্যামমুক্ত দ্রুততম",
                false,
                "ডিএমটিসিএল অফিসিয়াল মেট্রো চার্ট + স্টেশন সংযোগ বাহন",
                getAuthoritySourceBn(),
                List.of("এমআরটি লাইন-৬ (উত্তরা উত্তর – মতিঝিল)", "র‍্যাপিড পাস / এমআরটি পাস গ্রহণযোগ্য"),
                breakdown
        );
    }
}

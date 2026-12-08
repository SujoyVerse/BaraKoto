package bd.vara.model.vehicles;

import bd.vara.model.FareQuote;
import bd.vara.model.FareQuote.BreakdownLine;
import bd.vara.model.RouteContext;
import bd.vara.model.TransportVehicle;
import bd.vara.model.VehicleCategory;
import bd.vara.util.BanglaNumberUtil;
import java.util.ArrayList;
import java.util.List;

/**
 * Traditional & Battery Rickshaw fare estimator for short-to-medium neighborhood distances.
 */
public class PedalRickshawVehicle extends TransportVehicle {

    public PedalRickshawVehicle() {
        super(
                "rickshaw",
                "রিকশা",
                "/images/vehicles/rickshaw.jpg",
                VehicleCategory.CITY,
                "সর্বোচ্চ ২ জন · অলিগলি ও স্বল্প দূরত্ব",
                false,
                2,
                10.5,
                12.0,
                false,
                "স্থানীয় প্রচলিত দরদাম হার (বৃষ্টি বা জ্যামে ১০–২০৳ পরিবর্তিত হতে পারে)"
        );
    }

    @Override
    public boolean isApplicable(RouteContext ctx) {
        return ctx.roadDistanceKm() <= 8.5;
    }

    @Override
    public FareQuote calculateFare(RouteContext ctx) {
        double km = Math.max(0.5, ctx.roadDistanceKm());
        double ratePerKm = ctx.dhakaMetroArea() ? 19.0 : 15.0;
        double base = ctx.dhakaMetroArea() ? 20.0 : 15.0;

        int normalSingle = Math.max(20, BanglaNumberUtil.roundToStep(base + (km * ratePerKm), 10));
        if (km <= 1.1) {
            normalSingle = ctx.dhakaMetroArea() ? 30 : 20;
        }
        int low = Math.max(20, normalSingle - 10);
        int high = normalSingle + 20;

        int activeTotal = computeGroupTotal(normalSingle, ctx);

        List<BreakdownLine> breakdown = new ArrayList<>();
        breakdown.add(new BreakdownLine("রাস্তার দূরত্ব", BanglaNumberUtil.formatDecimal(km, 1) + " কিমি"));
        breakdown.add(new BreakdownLine("স্বাভাবিক প্রচলিত ভাড়া", BanglaNumberUtil.formatTaka(normalSingle)));
        breakdown.add(new BreakdownLine("বৃষ্টি / তীব্র যানজটে সম্ভাব্য", BanglaNumberUtil.formatTaka(high)));
        if (ctx.passengerCount() == 2) {
            breakdown.add(new BreakdownLine("২ জন একসাথে উঠলে জনপ্রতি", BanglaNumberUtil.formatTaka(computePerPersonFare(activeTotal, ctx))));
        }

        return new FareQuote(
                getId(),
                getNameBn(),
                "প্যাডেল ও ব্যাটারি রিকশা (স্বল্প দূরত্ব)",
                getCategory().getCode(),
                getCategory().getLabelBn(),
                getIconUrl(),
                getCapacityBn(),
                isPerSeatPricing(),
                getMaxPassengersPerUnit(),
                normalSingle,
                normalSingle,
                normalSingle,
                "ব্যাটারি রিকশা (দ্রুততর)",
                Math.max(20, normalSingle - 10),
                BanglaNumberUtil.formatTaka(low) + " – " + BanglaNumberUtil.formatTaka(high),
                activeTotal,
                computePerPersonFare(activeTotal, ctx),
                activeTotal,
                false,
                0,
                "রিকশায় নির্ধারিত ছাত্র ছাড় নেই; উঠার আগে ভাড়া মিটিয়ে নেওয়া উত্তম",
                estimateTravelMinutes(ctx, 2),
                km <= 2.2 ? "কাছের পথের সেরা" : "",
                false,
                "বেস ২০৳ + দূরত্ব অনুযায়ী গলি পথের প্রচলিত হার",
                getAuthoritySourceBn(),
                List.of("প্যাডেল রিকশা", "ব্যাটারি চালিত অটোরিকশা"),
                breakdown
        );
    }
}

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
 * Shared Local Easybike (Battery Auto) & Dhaka Leguna (Human Hauler) per-seat fare calculator.
 */
public class EasybikeLegunaVehicle extends TransportVehicle {

    public EasybikeLegunaVehicle() {
        super(
                "easybike-leguna",
                "ইজিবাইক / লেগুনা",
                "/images/vehicles/easybike.jpg",
                VehicleCategory.CITY,
                "প্রতি আসন · লোকাল শেয়ার রুট",
                true,
                1,
                19.0,
                25.0,
                true,
                "স্থানীয় রুট সমিতি নির্ধারিত জনপ্রতি আসন ভাড়া"
        );
    }

    @Override
    public boolean isApplicable(RouteContext ctx) {
        return ctx.roadDistanceKm() >= 0.8 && ctx.roadDistanceKm() <= 18.0;
    }

    @Override
    public FareQuote calculateFare(RouteContext ctx) {
        double km = ctx.roadDistanceKm();
        String modeTitle = ctx.dhakaMetroArea() ? "লেগুনা / লোকাল অটো" : "ইজিবাইক / অটো (শেয়ার)";

        int seatFare = Math.max(10, BanglaNumberUtil.roundToStep(6.0 + (km * 2.9), 5));
        int studentSeatFare = Math.max(10, seatFare - (seatFare >= 20 ? 5 : 0));
        if (seatFare >= 35) {
            studentSeatFare = BanglaNumberUtil.roundToStep(seatFare * 0.70, 5);
        }

        int reserveAutoFare = Math.max(50, BanglaNumberUtil.roundToStep(30.0 + (km * 12.0), 10));
        int selectedSingle = ctx.studentMode() ? studentSeatFare : seatFare;
        int activeTotal = computeGroupTotal(selectedSingle, ctx);
        int regularTotal = computeGroupTotal(seatFare, ctx);
        int savings = ctx.studentMode() ? Math.max(0, regularTotal - activeTotal) : 0;

        List<BreakdownLine> breakdown = new ArrayList<>();
        breakdown.add(new BreakdownLine("শেয়ার আসন ভাড়া (জনপ্রতি)", BanglaNumberUtil.formatTaka(seatFare)));
        breakdown.add(new BreakdownLine("ছাত্র কনসেশন ভাড়া", BanglaNumberUtil.formatTaka(studentSeatFare)));
        breakdown.add(new BreakdownLine("পুরো ইজিবাইক রিজার্ভ নিলে", BanglaNumberUtil.formatTaka(reserveAutoFare)));

        return new FareQuote(
                getId(),
                modeTitle,
                ctx.dhakaMetroArea() ? "নির্ধারিত লোকাল রুটে জনপ্রতি আসন" : "শহর ও উপজেলায় শেয়ার অটো ভাড়া",
                getCategory().getCode(),
                getCategory().getLabelBn(),
                getIconUrl(),
                getCapacityBn(),
                isPerSeatPricing(),
                getMaxPassengersPerUnit(),
                seatFare,
                studentSeatFare,
                seatFare,
                "সম্পূর্ণ অটো রিজার্ভ",
                reserveAutoFare,
                BanglaNumberUtil.formatTaka(seatFare) + " (জনপ্রতি শেয়ার)",
                activeTotal,
                computePerPersonFare(activeTotal, ctx),
                regularTotal,
                ctx.studentMode() && savings > 0,
                savings,
                "লেগুনা ও স্থানীয় রুটে আইডি কার্ড দেখালে সাধারণত ৫–১০৳ ছাত্র ছাড় পাওয়া যায়",
                estimateTravelMinutes(ctx, 5),
                "",
                false,
                "সর্বনিম্ন ১০৳ + দূরত্ব স্ল্যাব (~২.৯০৳/কিমি জনপ্রতি)",
                getAuthoritySourceBn(),
                ctx.dhakaMetroArea()
                        ? List.of("লোকাল লেগুনা সার্ভিস", "মহল্লা ব্যাটারি অটো")
                        : List.of("ব্যাটারি চালিত ইজিবাইক", "মিশুক অটো"),
                breakdown
        );
    }
}

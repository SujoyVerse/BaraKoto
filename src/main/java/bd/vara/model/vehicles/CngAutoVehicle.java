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
 * CNG Auto-Rickshaw fare calculator modeling BOTH:
 * 1) Official BRTA Meter Rate (Tk 40 first 2 km + Tk 12/km + waiting charge)
 * 2) Practical Dhaka/Chattogram Street Negotiated Fare (and District Shared CNG per-seat option).
 */
public class CngAutoVehicle extends TransportVehicle {

    public CngAutoVehicle() {
        super(
                "cng-auto",
                "সিএনজি অটোরিকশা",
                "/images/vehicles/cng.jpg",
                VehicleCategory.CITY,
                "সর্বোচ্চ ৩ জন · রিজার্ভ",
                false,
                3,
                22.0,
                38.0,
                false,
                "বিআরটিএ মিটার হার: প্রথম ২ কিমি ৪০৳, পরবর্তী ১২৳/কিমি, ওয়েটিং ২৳/মিনিট"
        );
    }

    @Override
    public boolean isApplicable(RouteContext ctx) {
        return ctx.roadDistanceKm() <= 55.0;
    }

    @Override
    public FareQuote calculateFare(RouteContext ctx) {
        double km = Math.max(1.0, ctx.roadDistanceKm());

        // Official BRTA Meter calculation
        double extraKm = Math.max(0.0, km - 2.0);
        int estimatedWaitMins = ctx.dhakaMetroArea() ? (int) Math.round(km * 1.4) : (int) Math.round(km * 0.6);
        int officialMeter = BanglaNumberUtil.roundToStep(40.0 + (extraKm * 12.0) + (estimatedWaitMins * 2.0), 5);

        // Ground-reality negotiated street fare in Dhaka/Chattogram vs other districts
        int practicalLow;
        int practicalHigh;
        if (ctx.dhakaMetroArea() || ctx.chattogramMetroArea()) {
            double streetBase = 90.0 + (km * 16.5);
            practicalLow = Math.max(100, BanglaNumberUtil.roundToStep(streetBase * 0.92, 10));
            practicalHigh = Math.max(practicalLow + 30, BanglaNumberUtil.roundToStep(streetBase * 1.12, 10));
        } else {
            double districtReserve = 60.0 + (km * 13.5);
            practicalLow = Math.max(70, BanglaNumberUtil.roundToStep(districtReserve * 0.92, 10));
            practicalHigh = Math.max(practicalLow + 20, BanglaNumberUtil.roundToStep(districtReserve * 1.10, 10));
        }

        int practicalMid = BanglaNumberUtil.roundToStep((practicalLow + practicalHigh) / 2.0, 10);
        int sharedSeatFare = (!ctx.dhakaMetroArea() && km <= 35.0)
                ? Math.max(15, BanglaNumberUtil.roundToStep(km * 2.8, 5))
                : 0;

        int activeTotal = computeGroupTotal(practicalMid, ctx);

        List<BreakdownLine> breakdown = new ArrayList<>();
        breakdown.add(new BreakdownLine("বিআরটিএ সরকারি মিটার ভাড়া", BanglaNumberUtil.formatTaka(officialMeter) + " (ওয়েটিং চার্জসহ)"));
        breakdown.add(new BreakdownLine("বাস্তবিক চলমান দরদাম (রিজার্ভ)", BanglaNumberUtil.formatTaka(practicalLow) + " – " + BanglaNumberUtil.formatTaka(practicalHigh)));
        if (sharedSeatFare > 0) {
            breakdown.add(new BreakdownLine("লোকাল / শেয়ার সিএনজি (জনপ্রতি)", BanglaNumberUtil.formatTaka(sharedSeatFare)));
        }
        if (ctx.passengerCount() > 1) {
            breakdown.add(new BreakdownLine(
                    BanglaNumberUtil.formatNumber(ctx.passengerCount()) + " জনে ভাগ করলে জনপ্রতি পড়ে",
                    BanglaNumberUtil.formatTaka(computePerPersonFare(activeTotal, ctx))
            ));
        }

        return new FareQuote(
                getId(),
                getNameBn(),
                ctx.dhakaMetroArea() ? "রিজার্ভ (চুক্তি ও সরকারি মিটার রেট)" : "রিজার্ভ ও লোকাল সিএনজি",
                getCategory().getCode(),
                getCategory().getLabelBn(),
                getIconUrl(),
                getCapacityBn(),
                isPerSeatPricing(),
                getMaxPassengersPerUnit(),
                practicalMid,
                practicalMid,
                officialMeter,
                sharedSeatFare > 0 ? "শেয়ার সিএনজি (জনপ্রতি)" : "বিআরটিএ সরকারি মিটার রেট",
                sharedSeatFare > 0 ? sharedSeatFare : officialMeter,
                BanglaNumberUtil.formatTaka(practicalLow) + " – " + BanglaNumberUtil.formatTaka(practicalHigh),
                activeTotal,
                computePerPersonFare(activeTotal, ctx),
                activeTotal,
                false,
                0,
                "সিএনজিতে ছাত্র হাফ ভাড়া নেই; তবে ২–৩ জন মিলে শেয়ার করলে জনপ্রতি খরচ কমে",
                estimateTravelMinutes(ctx, 4),
                ctx.passengerCount() >= 2 && ctx.passengerCount() <= 3 ? "গ্রুপে সাশ্রয়ী" : "",
                false,
                "মিটার: ৪০৳ (২ কিমি) + ১২৳/কিমি · বাস্তবিক: দরদাম ভিত্তিক",
                getAuthoritySourceBn(),
                List.of("ফোর-স্ট্রোক সিএনজি অটোরিকশা"),
                breakdown
        );
    }
}

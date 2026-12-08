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
 * App-based Motorbike Ride-Sharing (Pathao / Uber Moto Bangladesh standard) fare calculator.
 */
public class MotorbikeRideVehicle extends TransportVehicle {

    private static final double BASE_FARE = 25.0;
    private static final double PER_KM_RATE = 13.50;
    private static final double PER_MIN_RATE = 0.75;

    public MotorbikeRideVehicle() {
        super(
                "motorbike-ride",
                "মোটরবাইক রাইড",
                "/images/vehicles/bike.jpg",
                VehicleCategory.RIDE_SHARE,
                "১ জন যাত্রী · অ্যাপ ও চুক্তিভিত্তিক",
                true,
                1,
                27.0,
                48.0,
                false,
                "রাইড-শেয়ার মানদণ্ড: বেস ২৫৳ + ১৩.৫০৳/কিমি + ০.৭৫৳/মিনিট"
        );
    }

    @Override
    public boolean isApplicable(RouteContext ctx) {
        return ctx.roadDistanceKm() <= 42.0;
    }

    @Override
    public FareQuote calculateFare(RouteContext ctx) {
        double km = Math.max(0.8, ctx.roadDistanceKm());
        int singleLegMinutes = Math.max(4, estimateTravelMinutes(ctx, 2) / ctx.tripMultiplier());

        double raw = BASE_FARE + (km * PER_KM_RATE) + (singleLegMinutes * PER_MIN_RATE);
        int appFare = Math.max(40, BanglaNumberUtil.roundToStep(raw, 5));
        int promoOrContractLow = Math.max(35, BanglaNumberUtil.roundToStep(appFare * 0.85, 5));
        int surgeHigh = BanglaNumberUtil.roundToStep(appFare * 1.20, 5);

        int activeTotal = computeGroupTotal(appFare, ctx);

        List<BreakdownLine> breakdown = new ArrayList<>();
        breakdown.add(new BreakdownLine("বেস ভাড়া", "৳২৫"));
        breakdown.add(new BreakdownLine("দূরত্ব চার্জ (" + BanglaNumberUtil.formatDecimal(km, 1) + " কিমি × ১৩.৫০৳)", BanglaNumberUtil.formatTaka((int) Math.round(km * PER_KM_RATE))));
        breakdown.add(new BreakdownLine("সময় চার্জ (" + BanglaNumberUtil.formatNumber(singleLegMinutes) + " মি. × ০.৭৫৳)", BanglaNumberUtil.formatTaka((int) Math.round(singleLegMinutes * PER_MIN_RATE))));
        breakdown.add(new BreakdownLine("প্রোমো / খ্যাপ চুক্তিতে সম্ভাব্য", BanglaNumberUtil.formatTaka(promoOrContractLow)));

        return new FareQuote(
                getId(),
                getNameBn(),
                "পাঠাও / উবার মোটো মানদণ্ড",
                getCategory().getCode(),
                getCategory().getLabelBn(),
                getIconUrl(),
                getCapacityBn(),
                isPerSeatPricing(),
                getMaxPassengersPerUnit(),
                appFare,
                appFare,
                appFare,
                "প্রোমো / ডিসকাউন্ট ভাড়া",
                promoOrContractLow,
                BanglaNumberUtil.formatTaka(promoOrContractLow) + " – " + BanglaNumberUtil.formatTaka(surgeHigh),
                activeTotal,
                computePerPersonFare(activeTotal, ctx),
                activeTotal,
                false,
                0,
                "অ্যাপে স্টুডেন্ট প্রোমো কোড থাকলে ১০–১৫% পর্যন্ত ছাড় পাওয়া যেতে পারে",
                estimateTravelMinutes(ctx, 2),
                ctx.isUrbanTrip() ? "দ্রুত যাতায়াত" : "",
                false,
                "২৫৳ + (কিমি × ১৩.৫০৳) + (মিনিট × ০.৭৫৳)",
                getAuthoritySourceBn(),
                List.of("উবার মোটো (Uber Moto)", "পাঠাও বাইক (Pathao Bike)"),
                breakdown
        );
    }
}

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
 * App-based Private Car Ride-Sharing (UberX / Pathao Car) & Intercity Sedan Rent-a-Car calculator.
 */
public class PrivateCarRideVehicle extends TransportVehicle {

    private static final double BASE_FARE = 45.0;
    private static final double URBAN_PER_KM = 21.50;
    private static final double URBAN_PER_MIN = 2.80;

    public PrivateCarRideVehicle() {
        super(
                "private-car",
                "প্রাইভেট কার",
                "/images/vehicles/car.jpg",
                VehicleCategory.RIDE_SHARE,
                "সর্বোচ্চ ৪ জন · এসি সেডান",
                false,
                4,
                21.0,
                60.0,
                false,
                "রাইড-শেয়ার ও রেন্ট-এ-কার বাজারদর: বেস ৪৫৳ + ২১.৫০৳/কিমি + সময় চার্জ"
        );
    }

    @Override
    public boolean isApplicable(RouteContext ctx) {
        return ctx.roadDistanceKm() >= 1.0;
    }

    @Override
    public FareQuote calculateFare(RouteContext ctx) {
        double km = Math.max(1.0, ctx.roadDistanceKm());
        int singleLegMinutes = Math.max(6, estimateTravelMinutes(ctx, 4) / ctx.tripMultiplier());

        int standardCarFare;
        int premierOrNoahFare;
        String subtitle;

        if (!ctx.isIntercityTrip()) {
            double raw = BASE_FARE + (km * URBAN_PER_KM) + (singleLegMinutes * URBAN_PER_MIN);
            standardCarFare = Math.max(110, BanglaNumberUtil.roundToStep(raw, 10));
            premierOrNoahFare = BanglaNumberUtil.roundToStep(standardCarFare * 1.28, 10);
            subtitle = "উবার এক্স / পাঠাও কার (৪ আসন এসি)";
        } else {
            int bridgeToll = (ctx.crossesPadmaBridge() ? 750 : 0) + (ctx.crossesJamunaBridge() ? 550 : 0);
            double intercityRaw = 600.0 + (km * 23.5) + bridgeToll;
            standardCarFare = BanglaNumberUtil.roundToStep(intercityRaw, 50);
            premierOrNoahFare = BanglaNumberUtil.roundToStep((standardCarFare * 1.38) + (ctx.crossesPadmaBridge() ? 450 : 0), 50);
            subtitle = "আন্তঃজেলা রিজার্ভ সেডান (টোলসহ)";
        }

        int activeTotal = computeGroupTotal(standardCarFare, ctx);

        List<BreakdownLine> breakdown = new ArrayList<>();
        breakdown.add(new BreakdownLine("রাস্তার দূরত্ব", BanglaNumberUtil.formatDecimal(km, 1) + " কিমি"));
        breakdown.add(new BreakdownLine("এসি সেডান (৪ আসন)", BanglaNumberUtil.formatTaka(standardCarFare)));
        breakdown.add(new BreakdownLine(
                ctx.isIntercityTrip() ? "নোয়াহ / হাইয়েস মাইক্রোবাস (৭–১০ আসন)" : "উবার প্রিমিয়ার / প্লাস",
                BanglaNumberUtil.formatTaka(premierOrNoahFare)
        ));
        if (ctx.crossesPadmaBridge()) {
            breakdown.add(new BreakdownLine("পদ্মা সেতু টোল অন্তর্ভুক্ত", "৳৭৫০ (প্রাইভেট কার)"));
        }
        if (ctx.passengerCount() > 1) {
            breakdown.add(new BreakdownLine(
                    BanglaNumberUtil.formatNumber(ctx.passengerCount()) + " জনে ভাগ করলে জনপ্রতি",
                    BanglaNumberUtil.formatTaka(computePerPersonFare(activeTotal, ctx))
            ));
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
                standardCarFare,
                standardCarFare,
                standardCarFare,
                ctx.isIntercityTrip() ? "মাইক্রোবাস / নোয়াহ (৭ আসন)" : "প্রিমিয়ার এসি কার",
                premierOrNoahFare,
                BanglaNumberUtil.formatTaka(BanglaNumberUtil.roundToStep(standardCarFare * 0.92, 10))
                        + " – " + BanglaNumberUtil.formatTaka(premierOrNoahFare),
                activeTotal,
                computePerPersonFare(activeTotal, ctx),
                activeTotal,
                false,
                0,
                "প্রাইভেট কার রিজার্ভে ছাত্র ছাড় নেই; তবে ৪ জন একসাথে গেলে জনপ্রতি খরচ অনেক কমে",
                estimateTravelMinutes(ctx, 4),
                ctx.passengerCount() == 4 ? "৪ জনে আরামদায়ক" : "",
                false,
                ctx.isIntercityTrip() ? "বেস + ২৩.৫০৳/কিমি + সেতু টোল" : "৪৫৳ + ২১.৫০৳/কিমি + ২.৮০৳/মিনিট",
                getAuthoritySourceBn(),
                ctx.isIntercityTrip()
                        ? List.of("উবার ইন্টারসিটি", "রেন্ট-এ-কার সেডান", "নোয়াহ মাইক্রোবাস")
                        : List.of("উবার এক্স (UberX)", "পাঠাও কার (Pathao Car)"),
                breakdown
        );
    }
}

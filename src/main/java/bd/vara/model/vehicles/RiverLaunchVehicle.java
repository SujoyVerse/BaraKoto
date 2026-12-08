package bd.vara.model.vehicles;

import bd.vara.data.BangladeshFareKnowledgeBase;
import bd.vara.data.BangladeshFareKnowledgeBase.CuratedIntercityTariff;
import bd.vara.model.FareQuote;
import bd.vara.model.FareQuote.BreakdownLine;
import bd.vara.model.RouteContext;
import bd.vara.model.TransportVehicle;
import bd.vara.model.VehicleCategory;
import bd.vara.util.BanglaNumberUtil;
import java.util.ArrayList;
import java.util.List;

/**
 * BIWTA / Ministry of Shipping regulated Inland River Launch fare calculator (Deck & Single Cabin).
 * Official Tariff: Tk 2.95/km for first 100 km, Tk 2.52/km beyond 100 km, minimum Tk 32.
 */
public class RiverLaunchVehicle extends TransportVehicle {

    public RiverLaunchVehicle() {
        super(
                "river-launch",
                "নৌ-পথে লঞ্চ",
                "/images/vehicles/launch.jpg",
                VehicleCategory.INTERCITY,
                "ডেক ও কেবিন · নদীপথ",
                true,
                1,
                24.0,
                26.0,
                false,
                "বিআইডব্লিউটিএ (BIWTA) হার: প্রথম ১০০ কিমি ২.৯৫৳/কিমি, পরবর্তী ২.৫২৳/কিমি (সর্বনিম্ন ৩২৳)"
        );
    }

    @Override
    public boolean isApplicable(RouteContext ctx) {
        if (ctx.roadDistanceKm() < 18.0) {
            return false;
        }
        return ctx.origin().launchConnected() && ctx.destination().launchConnected() && !ctx.sameDistrict();
    }

    @Override
    public FareQuote calculateFare(RouteContext ctx) {
        double riverKm = Math.max(20.0, ctx.roadDistanceKm() * 0.92);
        CuratedIntercityTariff curated = BangladeshFareKnowledgeBase.lookupIntercityCorridor(
                ctx.origin().districtBn(), ctx.destination().districtBn()
        );

        double slabCost = riverKm <= 100.0
                ? riverKm * 2.95
                : (100.0 * 2.95) + ((riverKm - 100.0) * 2.52);
        int officialDeck = Math.max(32, BanglaNumberUtil.roundToStep(slabCost, 10));

        int deckFare;
        int singleCabinFare;
        List<String> launches;

        if (curated != null && curated.launchDeck() > 0) {
            deckFare = curated.launchDeck();
            singleCabinFare = curated.launchCabin();
            launches = curated.launchNames();
        } else {
            deckFare = officialDeck;
            singleCabinFare = Math.max(700, BanglaNumberUtil.roundToStep(deckFare * 3.4, 100));
            launches = List.of("সদরঘাট বিআইডব্লিউটিএ লঞ্চ সার্ভিস", "যাত্রীবাহী দোতলা লঞ্চ");
        }

        int activeTotal = computeGroupTotal(deckFare, ctx);

        List<BreakdownLine> breakdown = new ArrayList<>();
        breakdown.add(new BreakdownLine("আনুমানিক নদীপথ দূরত্ব", BanglaNumberUtil.formatDecimal(riverKm, 0) + " কিমি"));
        breakdown.add(new BreakdownLine("বিআইডব্লিউটিএ ডেক ভাড়া (জনপ্রতি)", BanglaNumberUtil.formatTaka(deckFare)));
        breakdown.add(new BreakdownLine("সিঙ্গেল কেবিন ভাড়া", BanglaNumberUtil.formatTaka(singleCabinFare)));
        breakdown.add(new BreakdownLine("ডাবল কেবিন (২ জন)", BanglaNumberUtil.formatTaka(BanglaNumberUtil.roundToStep(singleCabinFare * 1.85, 100))));

        String subtitle = launches.isEmpty()
                ? "নদীবন্দর লঞ্চ সার্ভিস"
                : String.join(", ", launches.subList(0, Math.min(2, launches.size())));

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
                deckFare,
                deckFare,
                officialDeck,
                "সিঙ্গেল কেবিন",
                singleCabinFare,
                BanglaNumberUtil.formatTaka(deckFare) + " (ডেক) – " + BanglaNumberUtil.formatTaka(singleCabinFare) + " (কেবিন)",
                activeTotal,
                computePerPersonFare(activeTotal, ctx),
                activeTotal,
                false,
                0,
                "লঞ্চের ডেক ভাড়া অত্যন্ত সাশ্রয়ী; রাত্রিকালীন দক্ষিণাঞ্চল ভ্রমণে কেবিন অগ্রিম বুকিং করা উত্তম",
                estimateTravelMinutes(ctx, 25),
                "নদীপথ ভ্রমণ",
                false,
                "প্রথম ১০০ কিমি ২.৯৫৳ + অতিরিক্ত কিমি ২.৫২৳",
                getAuthoritySourceBn(),
                launches,
                breakdown
        );
    }
}

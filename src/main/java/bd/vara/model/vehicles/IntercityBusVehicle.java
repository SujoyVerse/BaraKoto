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
 * Intercity & Long-Distance Coach Bus calculator across all 64 districts of Bangladesh.
 * Combines curated real-market ticket tariffs with official BRTA Tk 2.40/km + bridge toll surcharges.
 */
public class IntercityBusVehicle extends TransportVehicle {

    private static final double BRTA_INTERCITY_PER_KM = 2.40;

    public IntercityBusVehicle() {
        super(
                "intercity-bus",
                "আন্তঃজেলা বাস",
                "/images/vehicles/coach.jpg",
                VehicleCategory.INTERCITY,
                "প্রতি আসন · নন-এসি ও এসি কোচ",
                true,
                1,
                32.0,
                52.0,
                false,
                "বিআরটিএ দূরপাল্লার হার: ২.৪০৳/কিমি (+ সেতু/ফেরি টোল সংযোজন)"
        );
    }

    @Override
    public boolean isApplicable(RouteContext ctx) {
        return ctx.isIntercityTrip();
    }

    @Override
    public FareQuote calculateFare(RouteContext ctx) {
        double km = Math.max(15.0, ctx.roadDistanceKm());
        CuratedIntercityTariff curated = BangladeshFareKnowledgeBase.lookupIntercityCorridor(
                ctx.origin().districtBn(), ctx.destination().districtBn()
        );

        int bridgePerSeatSurcharge = (ctx.crossesPadmaBridge() ? 65 : 0) + (ctx.crossesJamunaBridge() ? 25 : 0);
        int brtaOfficialNonAc = Math.max(60, BanglaNumberUtil.roundToStep((km * BRTA_INTERCITY_PER_KM) + bridgePerSeatSurcharge, 10));

        int nonAcTicket;
        int acBusinessTicket;
        List<String> operators;

        if (curated != null && curated.nonAcBus() > 0 && Math.abs(km - estimateHubDistance(curated.nonAcBus())) < 140) {
            nonAcTicket = curated.nonAcBus();
            acBusinessTicket = curated.acBus();
            operators = curated.busOperators();
        } else {
            nonAcTicket = Math.max(brtaOfficialNonAc, BanglaNumberUtil.roundToStep((km * 2.55) + bridgePerSeatSurcharge, 10));
            acBusinessTicket = Math.max(nonAcTicket + 200, BanglaNumberUtil.roundToStep((km * 4.75) + (bridgePerSeatSurcharge * 1.4), 50));
            operators = List.of("হানিফ এন্টারপ্রাইজ", "শ্যামলী পরিবহন", "গ্রিন লাইন", "এনা পরিবহন", "সোহাগ পরিবহন");
        }

        int activeTotal = computeGroupTotal(nonAcTicket, ctx);

        List<BreakdownLine> breakdown = new ArrayList<>();
        breakdown.add(new BreakdownLine("সড়ক দূরত্ব", BanglaNumberUtil.formatDecimal(km, 1) + " কিমি"));
        breakdown.add(new BreakdownLine("বিআরটিএ সরকারি হার (২.৪০৳/কিমি)", BanglaNumberUtil.formatTaka(brtaOfficialNonAc)));
        breakdown.add(new BreakdownLine("নন-এসি চেয়ার কোচ টিকিট", BanglaNumberUtil.formatTaka(nonAcTicket)));
        breakdown.add(new BreakdownLine("এসি ইকোনমি / বিজনেস কোচ", BanglaNumberUtil.formatTaka(acBusinessTicket)));
        if (ctx.crossesPadmaBridge()) {
            breakdown.add(new BreakdownLine("রুট করিডোর", "পদ্মা সেতু এক্সপ্রেসওয়ে হয়ে"));
        } else if (ctx.crossesJamunaBridge()) {
            breakdown.add(new BreakdownLine("রুট করিডোর", "যমুনা বহুমুখী সেতু হয়ে"));
        }

        String subtitle = String.join(", ", operators.subList(0, Math.min(3, operators.size())));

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
                nonAcTicket,
                nonAcTicket,
                brtaOfficialNonAc,
                "এসি বিজনেস / হুন্দাই কোচ",
                acBusinessTicket,
                BanglaNumberUtil.formatTaka(nonAcTicket) + " (নন-এসি) – " + BanglaNumberUtil.formatTaka(acBusinessTicket) + " (এসি)",
                activeTotal,
                computePerPersonFare(activeTotal, ctx),
                activeTotal,
                false,
                0,
                "দূরপাল্লার আন্তঃজেলা বাসে সাধারণত ছাত্র হাফ ভাড়া প্রযোজ্য নয় (বিআরটিসি সার্ভিসে বিশেষ ক্ষেত্রে বিবেচ্য)",
                estimateTravelMinutes(ctx, 20),
                "সরাসরি হাইওয়ে রুট",
                true,
                "দূরত্ব × ২.৪০৳/কিমি + সেতু টোল ও টার্মিনাল চার্জ",
                getAuthoritySourceBn(),
                operators,
                breakdown
        );
    }

    private double estimateHubDistance(int nonAcFare) {
        return nonAcFare / 2.45;
    }
}

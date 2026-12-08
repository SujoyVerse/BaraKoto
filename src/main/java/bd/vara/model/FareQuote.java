package bd.vara.model;

import bd.vara.util.BanglaNumberUtil;
import bd.vara.util.JsonUtil;
import java.util.List;

/**
 * Complete fare quote for a specific transport mode on a requested Bangladesh route.
 */
public record FareQuote(
        String vehicleId,
        String vehicleNameBn,
        String subtitleBn,
        String categoryCode,
        String categoryBn,
        String iconUrl,
        String capacityBn,
        boolean perSeatPricing,
        int maxPassengersPerUnit,
        int regularFareSingle,
        int studentFareSingle,
        int officialFareSingle,
        String secondaryTierLabelBn,
        int secondaryTierFareSingle,
        String practicalRangeBn,
        int activeTotalFare,
        int perPersonActiveFare,
        int regularTotalFare,
        boolean studentDiscountApplied,
        int studentSavingsTotal,
        String studentPolicyBn,
        int estimatedDurationMin,
        String badgeTextBn,
        boolean highlighted,
        String formulaBn,
        String authoritySourceBn,
        List<String> operatorsBn,
        List<BreakdownLine> breakdownLines
) implements JsonUtil.JsonSerializable {

    public record BreakdownLine(String labelBn, String valueBn) implements JsonUtil.JsonSerializable {
        @Override
        public String toJson() {
            return "{\"labelBn\":" + JsonUtil.quote(labelBn) + ",\"valueBn\":" + JsonUtil.quote(valueBn) + "}";
        }
    }

    @Override
    public String toJson() {
        return "{"
                + "\"vehicleId\":" + JsonUtil.quote(vehicleId) + ","
                + "\"vehicleNameBn\":" + JsonUtil.quote(vehicleNameBn) + ","
                + "\"subtitleBn\":" + JsonUtil.quote(subtitleBn) + ","
                + "\"categoryCode\":" + JsonUtil.quote(categoryCode) + ","
                + "\"categoryBn\":" + JsonUtil.quote(categoryBn) + ","
                + "\"iconUrl\":" + JsonUtil.quote(iconUrl) + ","
                + "\"capacityBn\":" + JsonUtil.quote(capacityBn) + ","
                + "\"perSeatPricing\":" + perSeatPricing + ","
                + "\"maxPassengersPerUnit\":" + maxPassengersPerUnit + ","
                + "\"regularFareSingle\":" + regularFareSingle + ","
                + "\"regularFareSingleBn\":" + JsonUtil.quote(BanglaNumberUtil.formatTaka(regularFareSingle)) + ","
                + "\"studentFareSingle\":" + studentFareSingle + ","
                + "\"studentFareSingleBn\":" + JsonUtil.quote(BanglaNumberUtil.formatTaka(studentFareSingle)) + ","
                + "\"officialFareSingle\":" + officialFareSingle + ","
                + "\"officialFareSingleBn\":" + JsonUtil.quote(BanglaNumberUtil.formatTaka(officialFareSingle)) + ","
                + "\"secondaryTierLabelBn\":" + JsonUtil.quote(secondaryTierLabelBn) + ","
                + "\"secondaryTierFareSingle\":" + secondaryTierFareSingle + ","
                + "\"secondaryTierFareSingleBn\":" + JsonUtil.quote(secondaryTierFareSingle > 0 ? BanglaNumberUtil.formatTaka(secondaryTierFareSingle) : "") + ","
                + "\"practicalRangeBn\":" + JsonUtil.quote(practicalRangeBn) + ","
                + "\"activeTotalFare\":" + activeTotalFare + ","
                + "\"activeTotalFareBn\":" + JsonUtil.quote(BanglaNumberUtil.formatTaka(activeTotalFare)) + ","
                + "\"perPersonActiveFare\":" + perPersonActiveFare + ","
                + "\"perPersonActiveFareBn\":" + JsonUtil.quote(BanglaNumberUtil.formatTaka(perPersonActiveFare)) + ","
                + "\"regularTotalFare\":" + regularTotalFare + ","
                + "\"regularTotalFareBn\":" + JsonUtil.quote(BanglaNumberUtil.formatTaka(regularTotalFare)) + ","
                + "\"studentDiscountApplied\":" + studentDiscountApplied + ","
                + "\"studentSavingsTotal\":" + studentSavingsTotal + ","
                + "\"studentSavingsTotalBn\":" + JsonUtil.quote(BanglaNumberUtil.formatTaka(studentSavingsTotal)) + ","
                + "\"studentPolicyBn\":" + JsonUtil.quote(studentPolicyBn) + ","
                + "\"estimatedDurationMin\":" + estimatedDurationMin + ","
                + "\"estimatedDurationBn\":" + JsonUtil.quote(BanglaNumberUtil.formatDurationBn(estimatedDurationMin)) + ","
                + "\"badgeTextBn\":" + JsonUtil.quote(badgeTextBn) + ","
                + "\"highlighted\":" + highlighted + ","
                + "\"formulaBn\":" + JsonUtil.quote(formulaBn) + ","
                + "\"authoritySourceBn\":" + JsonUtil.quote(authoritySourceBn) + ","
                + "\"operatorsBn\":" + JsonUtil.toJsonValue(operatorsBn) + ","
                + "\"breakdownLines\":" + JsonUtil.toJsonValue(breakdownLines)
                + "}";
    }
}

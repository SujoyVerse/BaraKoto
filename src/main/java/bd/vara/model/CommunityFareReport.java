package bd.vara.model;

import bd.vara.util.BanglaNumberUtil;
import bd.vara.util.JsonUtil;

/**
 * Crowd-sourced commuter fare verification entry persisted by the Java backend.
 */
public record CommunityFareReport(
        String id,
        String originBn,
        String destinationBn,
        String vehicleNameBn,
        int paidFare,
        boolean studentFare,
        String noteBn,
        String reportedAtBn
) implements JsonUtil.JsonSerializable {

    @Override
    public String toJson() {
        return "{"
                + "\"id\":" + JsonUtil.quote(id) + ","
                + "\"originBn\":" + JsonUtil.quote(originBn) + ","
                + "\"destinationBn\":" + JsonUtil.quote(destinationBn) + ","
                + "\"vehicleNameBn\":" + JsonUtil.quote(vehicleNameBn) + ","
                + "\"paidFare\":" + paidFare + ","
                + "\"paidFareBn\":" + JsonUtil.quote(BanglaNumberUtil.formatTaka(paidFare)) + ","
                + "\"studentFare\":" + studentFare + ","
                + "\"noteBn\":" + JsonUtil.quote(noteBn) + ","
                + "\"reportedAtBn\":" + JsonUtil.quote(reportedAtBn)
                + "}";
    }
}

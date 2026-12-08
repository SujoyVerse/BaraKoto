package bd.vara.model;

import bd.vara.model.BusRouteLine.BusSegmentDetail;
import bd.vara.util.BanglaNumberUtil;
import bd.vara.util.JsonUtil;
import java.util.List;

/**
 * Multi-modal step-by-step door-to-door transit journey plan:
 * - Supports Direct Bus routes (listing all matching buses & full stoppages)
 * - Supports Multi-Bus Transfer routes (1st Bus -> Interchange Stop -> 2nd Bus)
 * - Supports First-Mile & Last-Mile Feeder legs (Walk / Rickshaw / Easybike / CNG / Chander Gari)
 *   when buses do not cover the entire road to the origin or destination.
 */
public record JourneyPlan(
        String planId,
        String titleBn,
        String badgeBn,
        String summaryBn,
        boolean hasDirectBus,
        int transferCount,
        int totalRegularFare,
        int totalStudentFare,
        int activeTotalFare,
        int totalDurationMin,
        List<LocationPoint> transferHubs,
        List<JourneyLeg> legs
) implements JsonUtil.JsonSerializable {

    public record JourneyLeg(
            int stepNumber,
            String legRoleBn,
            String modeCode,
            String vehicleLabelBn,
            String iconUrl,
            String fromStopBn,
            String toStopBn,
            double fromLat,
            double fromLon,
            double toLat,
            double toLon,
            double distanceKm,
            int durationMin,
            int regularFare,
            int studentFare,
            int activeFare,
            String instructionBn,
            List<String> intermediateStopsBn,
            List<BusSegmentDetail> availableBuses,
            List<double[]> legGeometry
    ) implements JsonUtil.JsonSerializable {

        public JourneyLeg(
                int stepNumber,
                String legRoleBn,
                String modeCode,
                String vehicleLabelBn,
                String iconUrl,
                String fromStopBn,
                String toStopBn,
                double fromLat,
                double fromLon,
                double toLat,
                double toLon,
                double distanceKm,
                int durationMin,
                int regularFare,
                int studentFare,
                int activeFare,
                String instructionBn,
                List<String> intermediateStopsBn,
                List<BusSegmentDetail> availableBuses
        ) {
            this(stepNumber, legRoleBn, modeCode, vehicleLabelBn, iconUrl,
                    fromStopBn, toStopBn, fromLat, fromLon, toLat, toLon,
                    distanceKm, durationMin, regularFare, studentFare, activeFare,
                    instructionBn, intermediateStopsBn, availableBuses, List.of());
        }

        public JourneyLeg withGeometry(List<double[]> geometry) {
            return new JourneyLeg(
                    stepNumber, legRoleBn, modeCode, vehicleLabelBn, iconUrl,
                    fromStopBn, toStopBn, fromLat, fromLon, toLat, toLon,
                    distanceKm, durationMin, regularFare, studentFare, activeFare,
                    instructionBn, intermediateStopsBn, availableBuses, geometry
            );
        }

        @Override
        public String toJson() {
            return "{"
                    + "\"stepNumber\":" + stepNumber + ","
                    + "\"stepNumberBn\":" + JsonUtil.quote(BanglaNumberUtil.formatNumber(stepNumber)) + ","
                    + "\"legRoleBn\":" + JsonUtil.quote(legRoleBn) + ","
                    + "\"modeCode\":" + JsonUtil.quote(modeCode) + ","
                    + "\"vehicleLabelBn\":" + JsonUtil.quote(vehicleLabelBn) + ","
                    + "\"iconUrl\":" + JsonUtil.quote(iconUrl) + ","
                    + "\"fromStopBn\":" + JsonUtil.quote(fromStopBn) + ","
                    + "\"toStopBn\":" + JsonUtil.quote(toStopBn) + ","
                    + "\"fromLat\":" + String.format(java.util.Locale.US, "%.6f", fromLat) + ","
                    + "\"fromLon\":" + String.format(java.util.Locale.US, "%.6f", fromLon) + ","
                    + "\"toLat\":" + String.format(java.util.Locale.US, "%.6f", toLat) + ","
                    + "\"toLon\":" + String.format(java.util.Locale.US, "%.6f", toLon) + ","
                    + "\"distanceKm\":" + String.format(java.util.Locale.US, "%.2f", distanceKm) + ","
                    + "\"distanceBn\":" + JsonUtil.quote(BanglaNumberUtil.formatDecimal(distanceKm, 1) + " কিমি") + ","
                    + "\"durationMin\":" + durationMin + ","
                    + "\"durationBn\":" + JsonUtil.quote(BanglaNumberUtil.formatDurationBn(durationMin)) + ","
                    + "\"regularFare\":" + regularFare + ","
                    + "\"regularFareBn\":" + JsonUtil.quote(regularFare == 0 ? "ফ্রি" : BanglaNumberUtil.formatTaka(regularFare)) + ","
                    + "\"studentFare\":" + studentFare + ","
                    + "\"studentFareBn\":" + JsonUtil.quote(studentFare == 0 ? "ফ্রি" : BanglaNumberUtil.formatTaka(studentFare)) + ","
                    + "\"activeFare\":" + activeFare + ","
                    + "\"activeFareBn\":" + JsonUtil.quote(activeFare == 0 ? "ফ্রি" : BanglaNumberUtil.formatTaka(activeFare)) + ","
                    + "\"instructionBn\":" + JsonUtil.quote(instructionBn) + ","
                    + "\"intermediateStopsBn\":" + JsonUtil.toJsonValue(intermediateStopsBn) + ","
                    + "\"availableBuses\":" + JsonUtil.toJsonValue(availableBuses) + ","
                    + "\"geometry\":" + JsonUtil.toJsonValue(legGeometry)
                    + "}";
        }
    }

    @Override
    public String toJson() {
        return "{"
                + "\"planId\":" + JsonUtil.quote(planId) + ","
                + "\"titleBn\":" + JsonUtil.quote(titleBn) + ","
                + "\"badgeBn\":" + JsonUtil.quote(badgeBn) + ","
                + "\"summaryBn\":" + JsonUtil.quote(summaryBn) + ","
                + "\"hasDirectBus\":" + hasDirectBus + ","
                + "\"transferCount\":" + transferCount + ","
                + "\"totalRegularFare\":" + totalRegularFare + ","
                + "\"totalRegularFareBn\":" + JsonUtil.quote(BanglaNumberUtil.formatTaka(totalRegularFare)) + ","
                + "\"totalStudentFare\":" + totalStudentFare + ","
                + "\"totalStudentFareBn\":" + JsonUtil.quote(BanglaNumberUtil.formatTaka(totalStudentFare)) + ","
                + "\"activeTotalFare\":" + activeTotalFare + ","
                + "\"activeTotalFareBn\":" + JsonUtil.quote(activeTotalFare == 0 ? "ফ্রি (৳০)" : BanglaNumberUtil.formatTaka(activeTotalFare)) + ","
                + "\"totalDurationMin\":" + totalDurationMin + ","
                + "\"totalDurationBn\":" + JsonUtil.quote(BanglaNumberUtil.formatDurationBn(totalDurationMin)) + ","
                + "\"transferHubs\":" + JsonUtil.toJsonValue(transferHubs) + ","
                + "\"legs\":" + JsonUtil.toJsonValue(legs)
                + "}";
    }
}

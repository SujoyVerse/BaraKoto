package bd.vara.model;

import bd.vara.util.JsonUtil;
import java.util.List;

/**
 * Represents a real Bangladesh Bus Service Line with its ordered sequence of stoppages.
 */
public record BusRouteLine(
        String id,
        String busNameBn,
        String corridorTitleBn,
        String serviceTypeBn,
        boolean studentHalfFare,
        List<String> stopIds
) {
    /**
     * Checks if this bus line connects both stopA and stopB (bidirectional operation).
     */
    public boolean connects(String stopIdA, String stopIdB) {
        if (stopIdA == null || stopIdB == null || stopIdA.equals(stopIdB)) {
            return false;
        }
        int idxA = stopIds.indexOf(stopIdA);
        int idxB = stopIds.indexOf(stopIdB);
        return idxA >= 0 && idxB >= 0 && idxA != idxB;
    }

    public boolean hasStop(String stopId) {
        return stopId != null && stopIds.contains(stopId);
    }

    /**
     * Serializable view of a bus route tailored to a passenger's boarding & alighting segment.
     */
    public record BusSegmentDetail(
            String id,
            String busNameBn,
            String corridorTitleBn,
            String serviceTypeBn,
            boolean studentHalfFare,
            String boardStopBn,
            String alightStopBn,
            int stopCountBetween,
            List<String> segmentStopsBn,
            List<String> fullRouteStopsBn
    ) implements JsonUtil.JsonSerializable {

        @Override
        public String toJson() {
            return "{"
                    + "\"id\":" + JsonUtil.quote(id) + ","
                    + "\"busNameBn\":" + JsonUtil.quote(busNameBn) + ","
                    + "\"corridorTitleBn\":" + JsonUtil.quote(corridorTitleBn) + ","
                    + "\"serviceTypeBn\":" + JsonUtil.quote(serviceTypeBn) + ","
                    + "\"studentHalfFare\":" + studentHalfFare + ","
                    + "\"boardStopBn\":" + JsonUtil.quote(boardStopBn) + ","
                    + "\"alightStopBn\":" + JsonUtil.quote(alightStopBn) + ","
                    + "\"stopCountBetween\":" + stopCountBetween + ","
                    + "\"segmentStopsBn\":" + JsonUtil.toJsonValue(segmentStopsBn) + ","
                    + "\"fullRouteStopsBn\":" + JsonUtil.toJsonValue(fullRouteStopsBn)
                    + "}";
        }
    }
}

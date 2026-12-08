package bd.vara.model;

import bd.vara.util.JsonUtil;

/**
 * Represents a geographic stop, university, metro station, or district hub in Bangladesh.
 */
public record LocationPoint(
        String id,
        String nameBn,
        String nameEn,
        String districtBn,
        String divisionBn,
        String typeBn,
        double lat,
        double lon,
        boolean railConnected,
        boolean launchConnected,
        int metroStationIndex
) implements JsonUtil.JsonSerializable {

    public static LocationPoint customPin(String nameBn, String districtBn, double lat, double lon) {
        return new LocationPoint(
                "custom-" + Math.abs((lat + "," + lon).hashCode()),
                nameBn,
                nameBn,
                districtBn != null && !districtBn.isBlank() ? districtBn : "বাংলাদেশ",
                "বাংলাদেশ",
                "ম্যাপ পিন",
                lat,
                lon,
                false,
                false,
                -1
        );
    }

    @Override
    public String toJson() {
        return "{"
                + "\"id\":" + JsonUtil.quote(id) + ","
                + "\"nameBn\":" + JsonUtil.quote(nameBn) + ","
                + "\"nameEn\":" + JsonUtil.quote(nameEn) + ","
                + "\"districtBn\":" + JsonUtil.quote(districtBn) + ","
                + "\"divisionBn\":" + JsonUtil.quote(divisionBn) + ","
                + "\"typeBn\":" + JsonUtil.quote(typeBn) + ","
                + "\"lat\":" + String.format(java.util.Locale.US, "%.6f", lat) + ","
                + "\"lon\":" + String.format(java.util.Locale.US, "%.6f", lon) + ","
                + "\"railConnected\":" + railConnected + ","
                + "\"launchConnected\":" + launchConnected + ","
                + "\"metroStationIndex\":" + metroStationIndex
                + "}";
    }
}

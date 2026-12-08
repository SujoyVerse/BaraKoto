package bd.vara.model;

/**
 * Categorization of Bangladesh transport modes.
 */
public enum VehicleCategory {
    CITY("city", "শহরের বাহন"),
    RIDE_SHARE("rideshare", "রাইড ও রিজার্ভ"),
    INTERCITY("intercity", "আন্তঃজেলা ও দূরপাল্লা");

    private final String code;
    private final String labelBn;

    VehicleCategory(String code, String labelBn) {
        this.code = code;
        this.labelBn = labelBn;
    }

    public String getCode() {
        return code;
    }

    public String getLabelBn() {
        return labelBn;
    }
}

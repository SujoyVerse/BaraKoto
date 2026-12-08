package bd.vara.model;

/**
 * Abstract OOP base class for all Bangladesh transport vehicles.
 * Encapsulates shared pricing rules, passenger grouping, round-trip multipliers, and travel time estimation.
 */
public abstract class TransportVehicle implements FareCalculable {

    private final String id;
    private final String nameBn;
    private final String iconUrl;
    private final VehicleCategory category;
    private final String capacityBn;
    private final boolean perSeatPricing;
    private final int maxPassengersPerUnit;
    private final double averageUrbanSpeedKmh;
    private final double averageHighwaySpeedKmh;
    private final boolean studentDiscountSupported;
    private final String authoritySourceBn;

    protected TransportVehicle(
            String id,
            String nameBn,
            String iconUrl,
            VehicleCategory category,
            String capacityBn,
            boolean perSeatPricing,
            int maxPassengersPerUnit,
            double averageUrbanSpeedKmh,
            double averageHighwaySpeedKmh,
            boolean studentDiscountSupported,
            String authoritySourceBn
    ) {
        this.id = id;
        this.nameBn = nameBn;
        this.iconUrl = iconUrl;
        this.category = category;
        this.capacityBn = capacityBn;
        this.perSeatPricing = perSeatPricing;
        this.maxPassengersPerUnit = maxPassengersPerUnit;
        this.averageUrbanSpeedKmh = averageUrbanSpeedKmh;
        this.averageHighwaySpeedKmh = averageHighwaySpeedKmh;
        this.studentDiscountSupported = studentDiscountSupported;
        this.authoritySourceBn = authoritySourceBn;
    }

    @Override
    public String getId() {
        return id;
    }

    public String getNameBn() {
        return nameBn;
    }

    public String getIconUrl() {
        return iconUrl;
    }

    public VehicleCategory getCategory() {
        return category;
    }

    public String getCapacityBn() {
        return capacityBn;
    }

    public boolean isPerSeatPricing() {
        return perSeatPricing;
    }

    public int getMaxPassengersPerUnit() {
        return maxPassengersPerUnit;
    }

    public boolean isStudentDiscountSupported() {
        return studentDiscountSupported;
    }

    public String getAuthoritySourceBn() {
        return authoritySourceBn;
    }

    /**
     * Computes total fare for N passengers and one-way/round-trip.
     * Per-seat modes multiply by passenger count; reserved vehicles scale by required vehicle units.
     */
    protected int computeGroupTotal(int singleUnitFare, RouteContext ctx) {
        int passengers = Math.max(1, ctx.passengerCount());
        int legs = ctx.tripMultiplier();
        if (perSeatPricing) {
            return singleUnitFare * passengers * legs;
        }
        int unitsNeeded = (int) Math.ceil((double) passengers / Math.max(1, maxPassengersPerUnit));
        return singleUnitFare * unitsNeeded * legs;
    }

    protected int computePerPersonFare(int totalFare, RouteContext ctx) {
        int passengers = Math.max(1, ctx.passengerCount());
        return (int) Math.round((double) totalFare / passengers);
    }

    protected int estimateTravelMinutes(RouteContext ctx, int waitBufferMin) {
        double dist = Math.max(0.4, ctx.roadDistanceKm());
        double speed = ctx.isUrbanTrip() ? averageUrbanSpeedKmh : averageHighwaySpeedKmh;
        int rawMinutes = (int) Math.round((dist / Math.max(8.0, speed)) * 60.0) + waitBufferMin;
        return Math.max(4, rawMinutes * ctx.tripMultiplier());
    }
}

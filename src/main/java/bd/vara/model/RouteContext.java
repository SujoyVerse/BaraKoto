package bd.vara.model;

import java.util.List;

/**
 * Encapsulates a resolved road route and commuter parameters for polymorphic fare calculation.
 */
public record RouteContext(
        LocationPoint origin,
        LocationPoint destination,
        double roadDistanceKm,
        int drivingDurationMin,
        boolean sameDistrict,
        boolean dhakaMetroArea,
        boolean chattogramMetroArea,
        boolean crossesPadmaBridge,
        boolean crossesJamunaBridge,
        int passengerCount,
        boolean roundTrip,
        boolean studentMode,
        List<double[]> geometryPoints,
        String routingSourceBn
) {
    public int tripMultiplier() {
        return roundTrip ? 2 : 1;
    }

    /**
     * Pedestrian footpath/overbridge distance (avoids car highway U-turn inflation on sub-1km hops).
     */
    public double walkingDistanceKm() {
        double airKm = bd.vara.util.BanglaNumberUtil.haversineKm(
                origin.lat(), origin.lon(), destination.lat(), destination.lon());
        double pedKm = Math.min(roadDistanceKm, airKm * 1.15);
        return Math.max(0.1, Math.round(pedKm * 100.0) / 100.0);
    }

    public boolean isWalkableTrip() {
        return roadDistanceKm <= 1.0 || walkingDistanceKm() <= 1.0;
    }

    public boolean isUrbanTrip() {
        return roadDistanceKm <= 38.0 && (sameDistrict || dhakaMetroArea || chattogramMetroArea);
    }

    public boolean isIntercityTrip() {
        return roadDistanceKm > 28.0 || !sameDistrict;
    }
}

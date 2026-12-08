package bd.vara.controller;

import bd.vara.data.BangladeshFareKnowledgeBase;
import bd.vara.data.BangladeshLocationRepository;
import bd.vara.model.CommunityFareReport;
import bd.vara.model.LocationPoint;
import bd.vara.service.BangladeshRoutingService;
import bd.vara.service.CommunityFareService;
import bd.vara.service.FareEngineService;
import bd.vara.service.FareEngineService.FareCalculationResponse;
import bd.vara.util.BanglaNumberUtil;
import bd.vara.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Pure Java REST API Controller handling location search, reverse GPS geocoding,
 * road route + multi-vehicle fare calculation, and community fare verification.
 */
public class ApiController {

    private final BangladeshLocationRepository locationRepository;
    private final BangladeshRoutingService routingService;
    private final FareEngineService fareEngineService;
    private final CommunityFareService communityFareService;

    public ApiController(
            BangladeshLocationRepository locationRepository,
            BangladeshRoutingService routingService,
            FareEngineService fareEngineService,
            CommunityFareService communityFareService
    ) {
        this.locationRepository = locationRepository;
        this.routingService = routingService;
        this.fareEngineService = fareEngineService;
        this.communityFareService = communityFareService;
    }

    public void handleLocations(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            HttpHelper.sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        Map<String, String> params = HttpHelper.parseQueryParams(exchange);
        String q = params.getOrDefault("q", "");
        int limit = parseIntSafe(params.get("limit"), 14);
        List<LocationPoint> results = routingService.searchBangladeshPlaces(q, Math.min(40, Math.max(5, limit)));
        HttpHelper.sendJson(exchange, 200, JsonUtil.toJsonValue(results));
    }

    public void handleCatalog(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            HttpHelper.sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        String json = "{"
                + "\"presets\":" + JsonUtil.toJsonValue(BangladeshFareKnowledgeBase.getPopularPresets()) + ","
                + "\"districts\":" + JsonUtil.toJsonValue(locationRepository.getAllDistrictHubs()) + ","
                + "\"metroStations\":" + JsonUtil.toJsonValue(locationRepository.getMetroStations()) + ","
                + "\"allHubs\":" + JsonUtil.toJsonValue(locationRepository.getAllLocations())
                + "}";
        HttpHelper.sendJson(exchange, 200, json);
    }

    public void handleReverseGeocode(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            HttpHelper.sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        Map<String, String> params = HttpHelper.parseQueryParams(exchange);
        double lat = parseDoubleSafe(params.get("lat"), 23.7574);
        double lon = parseDoubleSafe(params.get("lon"), 90.3899);
        String label = params.getOrDefault("label", "আমার বর্তমান অবস্থান");

        if (!isInsideBangladeshBounds(lat, lon)) {
            HttpHelper.sendJson(exchange, 400, "{\"error\":\"অবস্থানটি বাংলাদেশের সীমানার বাইরে। অনুগ্রহ করে বাংলাদেশের ভেতরে নির্বাচন করুন।\"}");
            return;
        }

        LocationPoint point = routingService.reverseGeocode(lat, lon, label);
        HttpHelper.sendJson(exchange, 200, point.toJson());
    }

    public void handleFareCalculation(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            HttpHelper.sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        Map<String, String> params = HttpHelper.parseQueryParams(exchange);

        LocationPoint origin = resolveEndpoint(params, "from", "dhk-mirpur-10");
        LocationPoint destination = resolveEndpoint(params, "to", "dhk-du-tsc");

        if (BanglaNumberUtil.haversineKm(origin.lat(), origin.lon(), destination.lat(), destination.lon()) < 0.05) {
            HttpHelper.sendJson(exchange, 400,
                    "{\"error\":\"শুরু এবং গন্তব্য একই স্থান নির্বাচন করা হয়েছে। অনুগ্রহ করে ভিন্ন গন্তব্য দিন।\"}");
            return;
        }

        boolean studentMode = "true".equalsIgnoreCase(params.getOrDefault("student", "false"));
        int passengers = parseIntSafe(params.get("passengers"), 1);
        boolean roundTrip = "true".equalsIgnoreCase(params.getOrDefault("roundTrip", "false"));

        FareCalculationResponse response = fareEngineService.calculateAllFares(
                origin, destination, studentMode, passengers, roundTrip
        );
        HttpHelper.sendJson(exchange, 200, response.toJson());
    }

    public void handleCommunityReports(HttpExchange exchange) throws IOException {
        if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            List<CommunityFareReport> recent = communityFareService.getRecentReports(12);
            HttpHelper.sendJson(exchange, 200, JsonUtil.toJsonValue(recent));
            return;
        }
        if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            String body = HttpHelper.readBodyUtf8(exchange);
            String originBn = JsonUtil.extractJsonString(body, "originBn");
            String destinationBn = JsonUtil.extractJsonString(body, "destinationBn");
            String vehicleNameBn = JsonUtil.extractJsonString(body, "vehicleNameBn");
            String noteBn = JsonUtil.extractJsonString(body, "noteBn");
            String fareRaw = JsonUtil.extractJsonString(body, "paidFare");
            int paidFare = fareRaw != null
                    ? parseIntSafe(BanglaNumberUtil.toEnglishDigits(fareRaw), 0)
                    : (int) JsonUtil.extractJsonDouble(body, "paidFare", 0);
            boolean student = body != null && body.contains("\"studentFare\":true");

            if (paidFare <= 0) {
                HttpHelper.sendJson(exchange, 400, "{\"error\":\"সঠিক ভাড়ার পরিমাণ লিখুন\"}");
                return;
            }
            CommunityFareReport created = communityFareService.addReport(
                    originBn, destinationBn, vehicleNameBn, paidFare, student, noteBn
            );
            HttpHelper.sendJson(exchange, 201, created.toJson());
            return;
        }
        HttpHelper.sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
    }

    private LocationPoint resolveEndpoint(Map<String, String> params, String prefix, String defaultId) {
        String id = params.get(prefix + "Id");
        if (id != null && !id.isBlank()) {
            LocationPoint known = locationRepository.findById(id);
            if (known != null) {
                return known;
            }
        }
        String latStr = params.get(prefix + "Lat");
        String lonStr = params.get(prefix + "Lon");
        if (latStr != null && lonStr != null) {
            double lat = parseDoubleSafe(latStr, Double.NaN);
            double lon = parseDoubleSafe(lonStr, Double.NaN);
            if (!Double.isNaN(lat) && !Double.isNaN(lon) && isInsideBangladeshBounds(lat, lon)) {
                String customName = params.get(prefix + "Name");
                LocationPoint nearest = locationRepository.findNearestKnownHub(lat, lon, 65.0);
                String districtBn = nearest != null ? nearest.districtBn() : "ঢাকা";
                String divisionBn = nearest != null ? nearest.divisionBn() : "ঢাকা";
                String finalName = (customName != null && !customName.isBlank())
                        ? customName
                        : (nearest != null ? nearest.nameBn() + " সংলগ্ন" : "নির্বাচিত পিন");
                return new LocationPoint(
                        "custom-" + prefix,
                        finalName,
                        finalName,
                        districtBn,
                        divisionBn,
                        "কাস্টম লোকেশন",
                        lat,
                        lon,
                        nearest != null && nearest.railConnected(),
                        nearest != null && nearest.launchConnected(),
                        -1
                );
            }
        }
        LocationPoint fallback = locationRepository.findById(defaultId);
        return fallback != null ? fallback : locationRepository.getAllLocations().get(0);
    }

    private boolean isInsideBangladeshBounds(double lat, double lon) {
        return lat >= 20.40 && lat <= 26.85 && lon >= 87.80 && lon <= 92.85;
    }

    private int parseIntSafe(String raw, int fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return Integer.parseInt(BanglaNumberUtil.toEnglishDigits(raw.trim()));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private double parseDoubleSafe(String raw, double fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return Double.parseDouble(BanglaNumberUtil.toEnglishDigits(raw.trim()));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}

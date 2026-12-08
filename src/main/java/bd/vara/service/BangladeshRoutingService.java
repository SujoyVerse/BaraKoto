package bd.vara.service;

import bd.vara.data.BangladeshFareKnowledgeBase;
import bd.vara.data.BangladeshLocationRepository;
import bd.vara.model.LocationPoint;
import bd.vara.util.BanglaNumberUtil;
import bd.vara.util.JsonUtil;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure Java Road Routing and Bangladesh Geocoding Service using:
 * 1) Free OSRM Driving Road Network API (router.project-osrm.org) for exact road geometry & distance
 * 2) Free OpenStreetMap Nominatim API (countrycodes=bd) for nationwide street/upazila search & reverse GPS
 * 3) Resilient offline Bangladesh Highway Corridor router (Padma Bridge, Jamuna Bridge, Bhairab, Meghna)
 */
public class BangladeshRoutingService {

    private static final String USER_AGENT = "VaraKoto-BD-UniversityJavaProject/1.0 (Educational)";
    private static final Pattern COORD_PAIR_PATTERN = Pattern.compile("\\[\\s*(-?\\d+\\.\\d+)\\s*,\\s*(-?\\d+\\.\\d+)\\s*\\]");
    private static final Pattern NOMINATIM_OBJ_PATTERN = Pattern.compile("\\{[^{}]*\"lat\"\\s*:\\s*\"([^\"]+)\"[^{}]*\"lon\"\\s*:\\s*\"([^\"]+)\"[^{}]*\"display_name\"\\s*:\\s*\"([^\"]+)\"[^{}]*\\}");

    private final BangladeshLocationRepository locationRepository;
    private final HttpClient httpClient;
    private final Map<String, RoadRouteData> routeCache = new ConcurrentHashMap<>();

    public record RoadRouteData(
            double distanceKm,
            int drivingDurationMin,
            List<double[]> latLonGeometry,
            String sourceBn
    ) {}

    public BangladeshRoutingService(BangladeshLocationRepository locationRepository) {
        this.locationRepository = locationRepository;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(4))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    /**
     * Resolves real road route between two coordinates in Bangladesh.
     */
    public RoadRouteData computeRoadRoute(LocationPoint origin, LocationPoint destination) {
        return computeRoadRouteCoords(origin.lat(), origin.lon(), destination.lat(), destination.lon(), origin, destination);
    }

    public List<double[]> getRoadGeometry(double lat1, double lon1, double lat2, double lon2) {
        RoadRouteData data = computeRoadRouteCoords(lat1, lon1, lat2, lon2, null, null);
        return data.latLonGeometry();
    }

    private RoadRouteData computeRoadRouteCoords(
            double lat1, double lon1, double lat2, double lon2,
            LocationPoint originOpt, LocationPoint destOpt
    ) {
        String cacheKey = String.format(Locale.US, "%.4f,%.4f->%.4f,%.4f", lat1, lon1, lat2, lon2);
        RoadRouteData cached = routeCache.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        try {
            String url = String.format(Locale.US,
                    "https://router.project-osrm.org/route/v1/driving/%.6f,%.6f;%.6f,%.6f?overview=full&geometries=geojson",
                    lon1, lat1, lon2, lat2);

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("User-Agent", USER_AGENT)
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();

            HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (resp.statusCode() == 200 && resp.body() != null && resp.body().contains("\"Ok\"")) {
                RoadRouteData parsed = parseOsrmResponse(resp.body(), lat1, lon1, lat2, lon2);
                if (parsed != null && parsed.distanceKm() > 0.05) {
                    routeCache.put(cacheKey, parsed);
                    return parsed;
                }
            }
        } catch (Exception ignored) {
            // Fall back cleanly to offline Bangladesh Highway Corridor geometry
        }

        RoadRouteData fallback = (originOpt != null && destOpt != null)
                ? computeOfflineCorridorFallback(originOpt, destOpt)
                : computeSimpleLinearFallback(lat1, lon1, lat2, lon2);
        routeCache.put(cacheKey, fallback);
        return fallback;
    }

    private RoadRouteData computeSimpleLinearFallback(double lat1, double lon1, double lat2, double lon2) {
        List<double[]> pts = new ArrayList<>(2);
        pts.add(new double[]{lat1, lon1});
        pts.add(new double[]{lat2, lon2});
        double km = Math.max(0.2, BanglaNumberUtil.haversineKm(lat1, lon1, lat2, lon2) * 1.25);
        int mins = Math.max(3, (int) Math.round((km / 22.0) * 60.0));
        return new RoadRouteData(km, mins, pts, "বাংলাদেশ রোড রুট");
    }

    private RoadRouteData parseOsrmResponse(String json, double lat1, double lon1, double lat2, double lon2) {
        int routesIdx = json.indexOf("\"routes\"");
        if (routesIdx < 0) {
            return null;
        }
        String routesSlice = json.substring(routesIdx);
        double meters = JsonUtil.extractJsonDouble(routesSlice, "distance", -1);
        double seconds = JsonUtil.extractJsonDouble(routesSlice, "duration", -1);
        if (meters <= 0) {
            return null;
        }

        List<double[]> latLons = new ArrayList<>();
        int geomIdx = routesSlice.indexOf("\"coordinates\"");
        if (geomIdx >= 0) {
            int endGeom = routesSlice.indexOf("]]", geomIdx);
            String coordBlock = endGeom > geomIdx
                    ? routesSlice.substring(geomIdx, endGeom + 2)
                    : routesSlice.substring(geomIdx);

            Matcher m = COORD_PAIR_PATTERN.matcher(coordBlock);
            while (m.find()) {
                double lon = Double.parseDouble(m.group(1));
                double lat = Double.parseDouble(m.group(2));
                latLons.add(new double[]{lat, lon});
            }
        }

        if (latLons.size() < 2) {
            latLons.clear();
            latLons.add(new double[]{lat1, lon1});
            latLons.add(new double[]{lat2, lon2});
        }

        double distanceKm = Math.round((meters / 1000.0) * 100.0) / 100.0;
        int durationMin = Math.max(3, (int) Math.round(seconds / 60.0));
        return new RoadRouteData(distanceKm, durationMin, latLons, "লাইভ বাংলাদেশ রোড ম্যাপ (OSRM)");
    }

    /**
     * Offline Bangladesh highway corridor fallback incorporating major river bridges and road tortuosity.
     */
    private RoadRouteData computeOfflineCorridorFallback(LocationPoint origin, LocationPoint destination) {
        List<double[]> waypoints = new ArrayList<>();
        waypoints.add(new double[]{origin.lat(), origin.lon()});

        boolean padma = BangladeshFareKnowledgeBase.crossesPadmaBridge(origin, destination);
        boolean jamuna = BangladeshFareKnowledgeBase.crossesJamunaBridge(origin, destination);

        if (padma) {
            // Padma Multi-purpose Bridge Mawa-Jajira corridor
            waypoints.add(new double[]{23.4675, 90.2682});
            waypoints.add(new double[]{23.4301, 90.2512});
        } else if (jamuna) {
            // Jamuna Multi-purpose Bridge Tangail-Sirajganj corridor
            waypoints.add(new double[]{24.3994, 89.7972});
            waypoints.add(new double[]{24.3982, 89.7540});
        } else if (("সিলেট".equals(origin.divisionBn()) || "সিলেট".equals(destination.divisionBn()))
                && !origin.divisionBn().equals(destination.divisionBn())) {
            // Bhairab Bridge Dhaka-Sylhet highway corridor
            waypoints.add(new double[]{24.0456, 90.9859});
        } else if (("চট্টগ্রাম".equals(origin.divisionBn()) || "চট্টগ্রাম".equals(destination.divisionBn()))
                && !origin.divisionBn().equals(destination.divisionBn())) {
            // Meghna-Gumti Daudkandi highway corridor
            waypoints.add(new double[]{23.5322, 90.7131});
        }

        waypoints.add(new double[]{destination.lat(), destination.lon()});

        double polylineDirectKm = 0.0;
        List<double[]> densePath = new ArrayList<>();
        for (int i = 0; i < waypoints.size() - 1; i++) {
            double[] a = waypoints.get(i);
            double[] b = waypoints.get(i + 1);
            polylineDirectKm += BanglaNumberUtil.haversineKm(a[0], a[1], b[0], b[1]);
            int segments = 12;
            for (int s = 0; s < segments; s++) {
                double t = (double) s / segments;
                densePath.add(new double[]{
                        a[0] + (b[0] - a[0]) * t,
                        a[1] + (b[1] - a[1]) * t
                });
            }
        }
        densePath.add(waypoints.get(waypoints.size() - 1));

        double roadFactor = polylineDirectKm < 25.0 ? 1.32 : 1.22;
        double roadKm = Math.max(0.4, Math.round((polylineDirectKm * roadFactor) * 10.0) / 10.0);
        double avgSpeed = roadKm < 25.0 ? 22.0 : 52.0;
        int mins = Math.max(4, (int) Math.round((roadKm / avgSpeed) * 60.0));
        return new RoadRouteData(roadKm, mins, densePath, "বাংলাদেশ হাইওয়ে করিডোর এঞ্জিন");
    }

    /**
     * Hybrid search combining 160+ instant local Bangladesh hubs with live OpenStreetMap Nominatim BD lookup.
     */
    public List<LocationPoint> searchBangladeshPlaces(String query, int limit) {
        List<LocationPoint> localMatches = new ArrayList<>(locationRepository.searchLocal(query, limit));
        if (query == null || query.trim().length() < 3 || localMatches.size() >= 6) {
            return localMatches;
        }

        try {
            String encoded = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8);
            String url = "https://nominatim.openstreetmap.org/search?countrycodes=bd&format=jsonv2&limit=5&accept-language=bn,en&q=" + encoded;
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("User-Agent", USER_AGENT)
                    .timeout(Duration.ofSeconds(3))
                    .GET()
                    .build();

            HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (resp.statusCode() == 200 && resp.body() != null) {
                Matcher m = NOMINATIM_OBJ_PATTERN.matcher(resp.body());
                while (m.find() && localMatches.size() < limit) {
                    double lat = Double.parseDouble(m.group(1));
                    double lon = Double.parseDouble(m.group(2));
                    String fullDisplay = unescapeUnicode(m.group(3));
                    String[] parts = fullDisplay.split(",");
                    String shortName = parts[0].trim();
                    String area = parts.length > 1 ? parts[1].trim() : "বাংলাদেশ";

                    LocationPoint nearestHub = locationRepository.findNearestKnownHub(lat, lon, 35.0);
                    String districtBn = nearestHub != null ? nearestHub.districtBn() : area;
                    String divisionBn = nearestHub != null ? nearestHub.divisionBn() : "বাংলাদেশ";

                    boolean duplicate = localMatches.stream()
                            .anyMatch(p -> BanglaNumberUtil.haversineKm(p.lat(), p.lon(), lat, lon) < 0.25);
                    if (!duplicate) {
                        localMatches.add(new LocationPoint(
                                "osm-" + Math.abs((lat + "," + lon).hashCode()),
                                shortName,
                                fullDisplay,
                                districtBn,
                                divisionBn,
                                "ম্যাপ লোকেশন",
                                lat,
                                lon,
                                nearestHub != null && nearestHub.railConnected(),
                                nearestHub != null && nearestHub.launchConnected(),
                                -1
                        ));
                    }
                }
            }
        } catch (Exception ignored) {
            // Return local matches cleanly
        }
        return localMatches;
    }

    /**
     * Reverse-geocodes GPS or map-tap coordinates into a rich Bangladesh LocationPoint.
     */
    public LocationPoint reverseGeocode(double lat, double lon, String fallbackLabelBn) {
        LocationPoint veryCloseHub = locationRepository.findNearestKnownHub(lat, lon, 0.06);
        if (veryCloseHub != null) {
            return veryCloseHub;
        }

        LocationPoint nearestDistrictContext = locationRepository.findNearestKnownHub(lat, lon, 65.0);
        String districtBn = nearestDistrictContext != null ? nearestDistrictContext.districtBn() : "ঢাকা";
        String divisionBn = nearestDistrictContext != null ? nearestDistrictContext.divisionBn() : "ঢাকা";

        String resolvedName = fallbackLabelBn != null && !fallbackLabelBn.isBlank()
                ? fallbackLabelBn
                : (nearestDistrictContext != null ? nearestDistrictContext.nameBn() + "-এর নিকটস্থ স্থান" : "নির্বাচিত অবস্থান");

        try {
            String url = String.format(Locale.US,
                    "https://nominatim.openstreetmap.org/reverse?format=jsonv2&accept-language=bn,en&lat=%.6f&lon=%.6f",
                    lat, lon);
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("User-Agent", USER_AGENT)
                    .timeout(Duration.ofSeconds(3))
                    .GET()
                    .build();

            HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (resp.statusCode() == 200 && resp.body() != null) {
                String name = JsonUtil.extractJsonString(resp.body(), "name");
                String displayName = JsonUtil.extractJsonString(resp.body(), "display_name");
                if (name != null && !name.isBlank()) {
                    resolvedName = unescapeUnicode(name.trim());
                } else if (displayName != null && !displayName.isBlank()) {
                    String[] parts = unescapeUnicode(displayName).split(",");
                    resolvedName = parts.length >= 2
                            ? parts[0].trim() + ", " + parts[1].trim()
                            : parts[0].trim();
                }
            }
        } catch (Exception ignored) {
            // Keep nearest context fallback name
        }

        return new LocationPoint(
                "pin-" + Math.abs(String.format(Locale.US, "%.5f,%.5f", lat, lon).hashCode()),
                resolvedName,
                resolvedName,
                districtBn,
                divisionBn,
                "জিপিএস / ম্যাপ পিন",
                lat,
                lon,
                nearestDistrictContext != null && nearestDistrictContext.railConnected(),
                nearestDistrictContext != null && nearestDistrictContext.launchConnected(),
                -1
        );
    }

    private String unescapeUnicode(String input) {
        if (input == null || !input.contains("\\u")) {
            return input;
        }
        StringBuilder sb = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            if (i + 5 < input.length() && input.charAt(i) == '\\' && input.charAt(i + 1) == 'u') {
                try {
                    int code = Integer.parseInt(input.substring(i + 2, i + 6), 16);
                    sb.append((char) code);
                    i += 5;
                    continue;
                } catch (NumberFormatException ignored) {
                }
            }
            sb.append(input.charAt(i));
        }
        return sb.toString();
    }
}

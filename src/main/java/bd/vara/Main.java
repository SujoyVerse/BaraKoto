package bd.vara;

import bd.vara.controller.ApiController;
import bd.vara.controller.HttpHelper;
import bd.vara.controller.StaticAssetController;
import bd.vara.data.BangladeshFareKnowledgeBase;
import bd.vara.data.BangladeshLocationRepository;
import bd.vara.service.BangladeshRoutingService;
import bd.vara.service.CommunityFareService;
import bd.vara.service.FareEngineService;
import bd.vara.ui.ClientScriptView;
import bd.vara.ui.MainPageView;
import bd.vara.ui.StyleSheetView;
import bd.vara.util.JsonUtil;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.PrintStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

/**
 * Main Entry Point for VaraKoto (ভাড়াকত) - Pure Java Bangladesh Transit Fare & Road Map Web Server.
 * University OOP Java Project — Zero external runtime dependencies required.
 */
public class Main {

    public static void main(String[] args) throws IOException {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));

        int port = 8080;
        String envPort = System.getenv("PORT");
        if (envPort != null && !envPort.isBlank()) {
            try {
                port = Integer.parseInt(envPort.trim());
            } catch (NumberFormatException ignored) {
            }
        }
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0].trim());
            } catch (NumberFormatException ignored) {
            }
        }

        // Initialize Pure Java Repositories & Services
        BangladeshLocationRepository locationRepo = new BangladeshLocationRepository();
        BangladeshRoutingService routingService = new BangladeshRoutingService(locationRepo);
        FareEngineService fareEngine = new FareEngineService(locationRepo, routingService);
        CommunityFareService communityService = new CommunityFareService();

        // Initialize Controllers
        ApiController apiController = new ApiController(locationRepo, routingService, fareEngine, communityService);
        StaticAssetController staticController = new StaticAssetController();

        // Pre-build initial catalog JSON for instantaneous SSR hydration
        String catalogJson = "{"
                + "\"presets\":" + JsonUtil.toJsonValue(BangladeshFareKnowledgeBase.getPopularPresets()) + ","
                + "\"districts\":" + JsonUtil.toJsonValue(locationRepo.getAllDistrictHubs()) + ","
                + "\"metroStations\":" + JsonUtil.toJsonValue(locationRepo.getMetroStations()) + ","
                + "\"allHubs\":" + JsonUtil.toJsonValue(locationRepo.getAllLocations())
                + "}";

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());

        // Main SSR Page Route — starts with no pre-selected route
        server.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            if (!"/".equals(path) && !"/index.html".equals(path)) {
                HttpHelper.sendText(exchange, 404, "text/plain", "404 Not Found");
                return;
            }
            String reportsJson = JsonUtil.toJsonValue(communityService.getRecentReports(10));
            String html = MainPageView.renderHtml(catalogJson, "null", reportsJson);
            HttpHelper.sendText(exchange, 200, "text/html", html);
        });

        // Pure Java UI Assets
        server.createContext("/assets/app.css", exchange ->
                HttpHelper.sendText(exchange, 200, "text/css", StyleSheetView.renderCss()));
        server.createContext("/assets/app.js", exchange ->
                HttpHelper.sendText(exchange, 200, "application/javascript", ClientScriptView.renderJs()));

        // 3D Vehicle Image & Favicon Assets
        server.createContext("/images/", staticController::handleImageRequest);
        server.createContext("/favicon.ico", staticController::handleFaviconRequest);

        // REST API Endpoints
        server.createContext("/api/locations", apiController::handleLocations);
        server.createContext("/api/catalog", apiController::handleCatalog);
        server.createContext("/api/reverse", apiController::handleReverseGeocode);
        server.createContext("/api/fare", apiController::handleFareCalculation);
        server.createContext("/api/reports", apiController::handleCommunityReports);

        server.start();
        System.out.println("==============================================================");
        System.out.println("  ভাড়াকত (VaraKoto) — Pure Java Server Started Successfully");
        System.out.println("  URL: http://localhost:" + port);
        System.out.println("  Loaded Locations: " + locationRepo.getAllLocations().size() + " hubs across 64 Districts");
        System.out.println("==============================================================");
    }
}

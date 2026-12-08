package bd.vara.controller;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Serves 3D vehicle images and static media from either classpath resources or src/main/resources/static.
 */
public class StaticAssetController {

    private final Path devStaticRoot = Path.of("src", "main", "resources", "static");

    public void handleImageRequest(HttpExchange exchange) throws IOException {
        String uriPath = exchange.getRequestURI().getPath();
        if (uriPath == null || uriPath.contains("..")) {
            HttpHelper.sendText(exchange, 400, "text/plain", "Invalid path");
            return;
        }

        String relPath = uriPath.startsWith("/") ? uriPath.substring(1) : uriPath;
        serveStaticRelativePath(exchange, relPath);
    }

    public void handleFaviconRequest(HttpExchange exchange) throws IOException {
        serveStaticRelativePath(exchange, "images/favicon.png");
    }

    private void serveStaticRelativePath(HttpExchange exchange, String relPath) throws IOException {
        String contentType = guessMimeType(relPath);

        // 1. Check development workspace path first so newly generated images load live
        Path fileOnDisk = devStaticRoot.resolve(relPath).normalize();
        if (fileOnDisk.startsWith(devStaticRoot.normalize()) && Files.isRegularFile(fileOnDisk)) {
            byte[] bytes = Files.readAllBytes(fileOnDisk);
            HttpHelper.sendBytes(exchange, 200, contentType, bytes, true);
            return;
        }

        // 2. Fallback to packaged JAR classpath resource
        try (InputStream is = StaticAssetController.class.getResourceAsStream("/static/" + relPath)) {
            if (is != null) {
                HttpHelper.sendBytes(exchange, 200, contentType, is.readAllBytes(), true);
                return;
            }
        }

        HttpHelper.sendText(exchange, 404, "text/plain", "Not Found");
    }

    private String guessMimeType(String path) {
        String lower = path.toLowerCase();
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".webp")) return "image/webp";
        if (lower.endsWith(".svg")) return "image/svg+xml";
        if (lower.endsWith(".ico")) return "image/x-icon";
        return "application/octet-stream";
    }
}

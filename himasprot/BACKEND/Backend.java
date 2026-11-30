import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class Backend {
    private static volatile boolean hasProfile = false;
    private static volatile String latestName = "";
    private static volatile String latestAge = "";
    private static volatile String latestWeight = "";
    private static volatile String latestRiskFactor = "";

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/api/process-name", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
                exchange.getResponseHeaders().add("Content-Type", "text/plain; charset=UTF-8");

                Map<String, String> params = parseQuery(exchange.getRequestURI().getRawQuery());

                String name = params.getOrDefault("name", "").trim();
                String age = params.getOrDefault("age", "").trim();
                String weight = params.getOrDefault("weight", "").trim();
                String riskFactor = params.getOrDefault("riskFactor", "").trim();

                if (!name.isEmpty() && !age.isEmpty() && !weight.isEmpty() && !riskFactor.isEmpty()) {
                    latestName = name;
                    latestAge = age;
                    latestWeight = weight;
                    latestRiskFactor = riskFactor;
                    hasProfile = true;
                }

                System.out.println("--- New Assessment Received ---");
                System.out.println("Name: " + latestName);
                System.out.println("Age: " + latestAge);
                System.out.println("Weight: " + latestWeight);
                System.out.println("Risk Factor: " + latestRiskFactor);

                byte[] responseBytes = "Success".getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(200, responseBytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(responseBytes);
                }
            }
        });

        server.createContext("/api/profile", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
                exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");

                String json;
                if (!hasProfile) {
                    json = "{\"active\":false}";
                } else {
                    json = String.format(
                        "{\"active\":true,\"name\":\"%s\",\"age\":\"%s\",\"weight\":\"%s\",\"riskFactor\":\"%s\"}",
                        escapeJson(latestName),
                        escapeJson(latestAge),
                        escapeJson(latestWeight),
                        escapeJson(latestRiskFactor)
                    );
                }

                byte[] responseBytes = json.getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(200, responseBytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(responseBytes);
                }
            }
        });

        server.setExecutor(null);
        server.start();
        System.out.println("Java Backend Server is running on http://localhost:8080");
    }

    private static Map<String, String> parseQuery(String rawQuery) {
        Map<String, String> map = new HashMap<>();
        if (rawQuery == null || rawQuery.isEmpty()) {
            return map;
        }
        for (String pair : rawQuery.split("&")) {
            int eqIndex = pair.indexOf('=');
            if (eqIndex > 0) {
                String key = URLDecoder.decode(pair.substring(0, eqIndex), StandardCharsets.UTF_8);
                String val = URLDecoder.decode(pair.substring(eqIndex + 1), StandardCharsets.UTF_8);
                map.put(key, val);
            }
        }
        return map;
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
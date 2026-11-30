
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
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/api/assess", new AssessHandler());
        server.createContext("/api/process-name", new ProcessNameHandler());
        server.createContext("/api/profile", new ProfileHandler());

        server.setExecutor(null);
        System.out.println("HIMAS Unified Java Backend running at http://localhost:" + port);
        server.start();
    }

    static class AssessHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);
            exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");

            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            try {
                Map<String, String> params = queryToMap(exchange.getRequestURI().getRawQuery());
                String query = params.getOrDefault("q", "Batangas City");

                int activity = 0;
                int place = 0;
                int crowd = 0;

                HeatAssessmentService.Result result = HeatAssessmentService.assess(query, activity, place, crowd);
                String jsonResponse = toJson(result);

                sendResponse(exchange, 200, jsonResponse);
            } catch (Exception e) {
                String msg = e.getMessage() != null ? e.getMessage() : "Assessment error";
                String errJson = "{\"error\": " + jsonStr(msg) + "}";
                sendResponse(exchange, 400, errJson);
            }
        }

        private String toJson(HeatAssessmentService.Result r) {
            StringBuilder sb = new StringBuilder();
            sb.append("{");
            sb.append("\"place\":").append(jsonStr(r.place)).append(",");
            sb.append("\"time\":").append(jsonStr(r.time)).append(",");
            sb.append("\"temp\":").append(r.temp).append(",");
            sb.append("\"humidity\":").append(r.humidity).append(",");
            sb.append("\"apparent\":").append(r.apparent).append(",");
            sb.append("\"heatIndex\":").append(r.heatIndex).append(",");
            sb.append("\"pagasaCategory\":").append(jsonStr(r.pagasaCategory)).append(",");
            sb.append("\"level\":").append(r.level).append(",");
            sb.append("\"levelName\":").append(jsonStr(r.levelName)).append(",");
            sb.append("\"headline\":").append(jsonStr(r.headline)).append(",");
            sb.append("\"hydration\":").append(jsonStr(r.hydration));
            sb.append("}");
            return sb.toString();
        }
    }

    static class ProcessNameHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);
            exchange.getResponseHeaders().add("Content-Type", "text/plain; charset=UTF-8");

            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            Map<String, String> params = queryToMap(exchange.getRequestURI().getRawQuery());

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

            sendResponse(exchange, 200, "Success");
        }
    }

    static class ProfileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);
            exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");

            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            String json;
            if (!hasProfile) {
                json = "{\"active\":false}";
            } else {
                json = String.format(
                    "{\"active\":true,\"name\":%s,\"age\":%s,\"weight\":%s,\"riskFactor\":%s}",
                    jsonStr(latestName),
                    jsonStr(latestAge),
                    jsonStr(latestWeight),
                    jsonStr(latestRiskFactor)
                );
            }

            sendResponse(exchange, 200, json);
        }
    }

    private static void addCorsHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    }

    private static void sendResponse(HttpExchange exchange, int statusCode, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static Map<String, String> queryToMap(String query) {
        Map<String, String> result = new HashMap<>();
        if (query == null || query.isEmpty()) {
            return result;
        }
        for (String param : query.split("&")) {
            int eqIndex = param.indexOf('=');
            if (eqIndex > 0) {
                String key = URLDecoder.decode(param.substring(0, eqIndex), StandardCharsets.UTF_8);
                String val = URLDecoder.decode(param.substring(eqIndex + 1), StandardCharsets.UTF_8);
                result.put(key, val);
            } else if (!param.isEmpty()) {
                result.put(URLDecoder.decode(param, StandardCharsets.UTF_8), "");
            }
        }
        return result;
    }

    private static String jsonStr(String val) {
        if (val == null) return "\"\"";
        return "\"" + val.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }
}
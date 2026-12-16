import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;

public class FoodShareServer {

    private static final FoodShareManager manager = new FoodShareManager();

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "9090"));
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);

        // The friendly website address is http://localhost:9090/FoodShare
        server.createContext("/", exchange -> {
            exchange.getResponseHeaders().set("Location", "/FoodShare");
            exchange.sendResponseHeaders(302, -1);
            exchange.close();
        });

        server.createContext("/FoodShare", exchange -> {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/FoodShare") || path.equals("/FoodShare/")) {
                byte[] page = Files.readAllBytes(Paths.get("index.html"));
                exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
                exchange.sendResponseHeaders(200, page.length);
                try (OutputStream output = exchange.getResponseBody()) {
                    output.write(page);
                }
            } else {
                send(exchange, 404, "{\"error\":\"Not found\"}");
            }
        });

        // Website assets are served below the FoodShare path.
        server.createContext("/FoodShare/styles.css", exchange -> serveStatic(exchange, "styles.css", "text/css; charset=UTF-8"));
        server.createContext("/FoodShare/app.js", exchange -> serveStatic(exchange, "app.js", "application/javascript; charset=UTF-8"));

        server.createContext("/FoodShare/api/donate", exchange -> run(exchange, () -> {
            Map<String, String> data = form(exchange);
            Food food = manager.donateFood(
                req(data, "donor"), req(data, "donorPhone"), req(data, "food"),
                req(data, "quantity"), req(data, "category"), req(data, "location"),
                req(data, "deadline"), req(data, "ingredients")
            );
            return "{\"message\":\"Donation saved\",\"foodName\":"
                + json(food.getFoodName()) + "}";
        }));

        server.createContext("/FoodShare/api/foods", exchange -> run(exchange, () -> {
            StringJoiner result = new StringJoiner(",", "[", "]");
            for (Food food : manager.getFoods()) {
                if (!food.getAvailableQuantity().startsWith("0 ")) {
                    result.add("{\"id\":" + food.getId()
                        + ",\"donor\":" + json(food.getDonor())
                        + ",\"donorPhone\":" + json(food.getDonorPhone())
                        + ",\"foodName\":" + json(food.getFoodName())
                        + ",\"quantity\":" + json(food.getQuantity())
                        + ",\"availableQuantity\":" + json(food.getAvailableQuantity())
                        + ",\"category\":" + json(food.getCategory())
                        + ",\"location\":" + json(food.getLocation())
                        + ",\"deadline\":" + json(food.getDeadline())
                        + ",\"ingredients\":" + json(food.getIngredients()) + "}");
                }
            }
            return result.toString();
        }));

        server.createContext("/FoodShare/api/request", exchange -> run(exchange, () -> {
            Map<String, String> data = form(exchange);
            FoodRequest request = manager.requestFood(
                Integer.parseInt(req(data, "foodId")), req(data, "receiver"),
                req(data, "receiverPhone"), req(data, "receiverLocation"),
                req(data, "quantity")
            );
            return "{\"message\":" + json("Request submitted for " + request.getReceiver()) + "}";
        }));

        server.createContext("/FoodShare/api/requests", exchange -> run(exchange, () -> {
            StringJoiner result = new StringJoiner(",", "[", "]");
            for (FoodRequest request : manager.getRequests()) {
                Food food = manager.getFood(request.getFoodId());
                result.add("{\"id\":" + request.getId()
                    + ",\"foodName\":" + json(food.getFoodName())
                    + ",\"donor\":" + json(food.getDonor())
                    + ",\"donorPhone\":" + json(food.getDonorPhone())
                    + ",\"donorLocation\":" + json(food.getLocation())
                    + ",\"receiver\":" + json(request.getReceiver())
                    + ",\"receiverPhone\":" + json(request.getReceiverPhone())
                    + ",\"receiverLocation\":" + json(request.getReceiverLocation())
                    + ",\"quantity\":" + json(request.getQuantity())
                    + ",\"availableQuantity\":" + json(food.getAvailableQuantity())
                    + ",\"status\":" + json(request.getStatus())
                    + ",\"tracking\":" + json(request.getTracking())
                    + ",\"createdAt\":" + json(request.getCreatedAt()) + "}");
            }
            return result.toString();
        }));

        server.createContext("/FoodShare/api/decision", exchange -> run(exchange, () -> {
            Map<String, String> data = form(exchange);
            manager.updateRequest(Integer.parseInt(req(data, "id")), req(data, "status"));
            return "{\"message\":\"Request updated\"}";
        }));

        server.createContext("/FoodShare/api/cancel", exchange -> run(exchange, () -> {
            Map<String, String> data = form(exchange);
            manager.cancelRequest(Integer.parseInt(req(data, "id")), req(data, "receiver"));
            return "{\"message\":\"Request cancelled. If it was accepted, the quantity has been returned.\"}";
        }));

        server.createContext("/FoodShare/api/tracking", exchange -> run(exchange, () -> {
            Map<String, String> data = form(exchange);
            manager.updateTracking(Integer.parseInt(req(data, "id")), req(data, "tracking"));
            return "{\"message\":\"Tracking updated\"}";
        }));

        server.createContext("/FoodShare/api/message", exchange -> run(exchange, () -> {
            Map<String, String> data = form(exchange);
            manager.addMessage(Integer.parseInt(req(data, "requestId")),
                               req(data, "sender"), req(data, "text"));
            return "{\"message\":\"Message sent\"}";
        }));

        server.createContext("/FoodShare/api/messages", exchange -> run(exchange, () -> {
            StringJoiner result = new StringJoiner(",", "[", "]");
            for (Map<String, String> message : manager.getMessages()) {
                result.add("{\"requestId\":" + message.get("requestId")
                    + ",\"sender\":" + json(message.get("sender"))
                    + ",\"text\":" + json(message.get("text"))
                    + ",\"time\":" + json(message.get("time"))
                    + ",\"donor\":" + json(message.get("donor"))
                    + ",\"receiver\":" + json(message.get("receiver"))
                    + ",\"food\":" + json(message.get("food")) + "}");
            }
            return result.toString();
        }));

        server.createContext("/FoodShare/api/history/donor", exchange -> history(exchange, "Donor"));
        server.createContext("/FoodShare/api/history/receiver", exchange -> history(exchange, "Receiver"));

        server.start();
        System.out.println("Food Share System running on port " + port + " at /FoodShare");
    }

    private static void history(HttpExchange exchange, String role) throws IOException {
        run(exchange, () -> {
            StringJoiner result = new StringJoiner(",", "[", "]");
            for (Map<String, String> entry : manager.getHistory(role)) {
                result.add("{\"time\":" + json(entry.get("time"))
                    + ",\"activity\":" + json(entry.get("activity"))
                    + ",\"donor\":" + json(entry.get("donor"))
                    + ",\"receiver\":" + json(entry.get("receiver")) + "}");
            }
            return result.toString();
        });
    }

    private interface Job {
        String execute() throws Exception;
    }

    private static void run(HttpExchange exchange, Job job) throws IOException {
        try {
            send(exchange, 200, job.execute());
        } catch (Exception error) {
            send(exchange, 400, "{\"error\":" + json(error.getMessage()) + "}");
        }
    }

    private static String req(Map<String, String> data, String key) throws Exception {
        String value = data.get(key);
        if (value == null || value.trim().isEmpty()) {
            throw new Exception("Please enter " + key);
        }
        return value.trim();
    }

    private static Map<String, String> form(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            throw new IOException("POST required");
        }

        Map<String, String> data = new HashMap<>();
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        for (String pair : body.split("&")) {
            String[] parts = pair.split("=", 2);
            if (parts.length == 2) {
                data.put(
                    URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                    URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                );
            }
        }
        return data;
    }

    private static String json(String value) {
        if (value == null) {
            value = "";
        }
        return "\"" + value.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "") + "\"";
    }

    private static void send(HttpExchange exchange, int statusCode, String body) throws IOException {
        byte[] response = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, response.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(response);
        }
    }

    private static void serveStatic(HttpExchange exchange, String fileName, String contentType) throws IOException {
        byte[] content = Files.readAllBytes(Paths.get(fileName));
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(200, content.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(content);
        }
    }
}

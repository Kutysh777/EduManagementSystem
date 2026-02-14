package edu.system.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import edu.system.domain.*;
import edu.system.dto.UserRequest;
import edu.system.factory.UserFactory;
import edu.system.service.UserService;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for /api/users
 * Handles: GET /api/users
 *          GET /api/users/{id}
 *          POST /api/users
 *          DELETE /api/users/{id}
 */
public class UserController implements HttpHandler {

    private final UserService  userService;
    private final ObjectMapper mapper = new ObjectMapper();

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path   = exchange.getRequestURI().getPath();

        // Add CORS headers
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods",
                "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers",
                "Content-Type");

        if (method.equals("OPTIONS")) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        try {
            // GET /api/users  or  GET /api/users/{id}
            if (method.equals("GET")) {
                String[] parts = path.split("/");
                if (parts.length == 4 && !parts[3].isEmpty()) {
                    // GET /api/users/{id}
                    Long id   = Long.parseLong(parts[3]);
                    User user = userService.getUserById(id);
                    sendJson(exchange, 200, user);
                } else {
                    // GET /api/users
                    // Check query param ?role=STUDENT
                    String query = exchange.getRequestURI().getQuery();
                    List<User> users;
                    if (query != null && query.startsWith("role=")) {
                        String role = query.split("=")[1];
                        users = userService.getUsersByRole(role);
                    } else {
                        users = userService.getAllUsers();
                    }
                    sendJson(exchange, 200, users);
                }

                // POST /api/users
            } else if (method.equals("POST")) {
                UserRequest req = readBody(exchange, UserRequest.class);

                // FACTORY PATTERN — creates correct subtype by role
                User user = UserFactory.create(req);
                User saved = userService.createUser(user);
                sendJson(exchange, 201, saved);

                // DELETE /api/users/{id}
            } else if (method.equals("DELETE")) {
                String[] parts = path.split("/");
                Long id = Long.parseLong(parts[3]);
                userService.deleteUser(id);
                sendJson(exchange, 200, Map.of("message", "User deleted"));

            } else {
                sendJson(exchange, 405, Map.of("error", "Method not allowed"));
            }

        } catch (Exception e) {
            sendJson(exchange, 400, Map.of("error", e.getMessage()));
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────

    private <T> T readBody(HttpExchange exchange, Class<T> clazz) throws IOException {
        InputStream is   = exchange.getRequestBody();
        String      body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        return mapper.readValue(body, clazz);
    }

    private void sendJson(HttpExchange exchange, int statusCode, Object body)
            throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        byte[] response = mapper.writeValueAsBytes(body);
        exchange.sendResponseHeaders(statusCode, response.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response);
        }
    }
}
package com.college.dispensary.handler;

import com.college.dispensary.model.User;
import com.college.dispensary.service.AuthService;
import com.college.dispensary.util.HttpUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public class AuthHandler implements HttpHandler {
    private final AuthService authService = AuthService.getInstance();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (HttpUtil.handleCors(exchange)) return;

        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        // Normalize trailing slashes
        if (path.endsWith("/") && path.length() > 1) {
            path = path.substring(0, path.length() - 1);
        }

        System.out.println("[AUTH_HANDLER] " + method + " " + path);

        if ((path.endsWith("/login") || "/api/auth/login".equals(path)) && "POST".equalsIgnoreCase(method)) {
            handleLogin(exchange);
        } else if ((path.endsWith("/register") || "/api/auth/register".equals(path) || path.endsWith("/users")) && "POST".equalsIgnoreCase(method)) {
            handleRegister(exchange);
        } else if ((path.endsWith("/me") || "/api/auth/me".equals(path)) && "GET".equalsIgnoreCase(method)) {
            handleMe(exchange);
        } else if ((path.endsWith("/logout") || "/api/auth/logout".equals(path)) && "POST".equalsIgnoreCase(method)) {
            handleLogout(exchange);
        } else {
            System.err.println("[AUTH_HANDLER_404] No match for: " + method + " " + path);
            HttpUtil.sendError(exchange, 404, "Endpoint not found: " + path);
        }
    }

    private void handleLogin(HttpExchange exchange) throws IOException {
        Map<String, Object> body = HttpUtil.readJsonBody(exchange);
        String username = (String) body.get("username");
        String password = (String) body.get("password");

        User user = authService.authenticate(username, password);
        if (user == null) {
            HttpUtil.sendError(exchange, 401, "Invalid username/ID or password");
            return;
        }

        String sessionToken = authService.createSession(user);
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("token", sessionToken);
        resp.put("user", user);

        HttpUtil.sendSuccess(exchange, "Login successful", resp);
    }

    private void handleRegister(HttpExchange exchange) throws IOException {
        Map<String, Object> body = HttpUtil.readJsonBody(exchange);
        String username = (String) body.get("username");
        String password = (String) body.get("password");
        String fullName = (String) body.get("fullName");
        String role = (String) body.get("role");
        String email = (String) body.get("email");
        String phone = (String) body.get("phone");
        String department = (String) body.get("department");
        String year = (String) body.get("year");
        String bloodGroup = (String) body.get("bloodGroup");
        String allergies = (String) body.get("allergies");
        String chronic = (String) body.get("chronicConditions");

        try {
            User user = authService.registerUser(username, password, fullName, role, email, phone,
                    department, year, bloodGroup, allergies, chronic);
            String sessionToken = authService.createSession(user);
            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("token", sessionToken);
            resp.put("user", user);

            HttpUtil.sendSuccess(exchange, "Account created successfully for " + user.getFullName(), resp);
        } catch (IllegalArgumentException e) {
            HttpUtil.sendError(exchange, 400, e.getMessage());
        } catch (Exception e) {
            HttpUtil.sendError(exchange, 500, "Registration failed: " + e.getMessage());
        }
    }

    private void handleMe(HttpExchange exchange) throws IOException {
        String authHeader = exchange.getRequestHeaders().getFirst("Authorization");
        String token = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
        }

        User user = authService.getUserBySession(token);
        if (user == null) {
            HttpUtil.sendError(exchange, 401, "Unauthorized session");
            return;
        }

        HttpUtil.sendSuccess(exchange, "Authenticated", user);
    }

    private void handleLogout(HttpExchange exchange) throws IOException {
        String authHeader = exchange.getRequestHeaders().getFirst("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            authService.removeSession(authHeader.substring(7));
        }
        HttpUtil.sendSuccess(exchange, "Logged out successfully", null);
    }
}

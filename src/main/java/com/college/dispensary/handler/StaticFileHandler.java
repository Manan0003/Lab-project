package com.college.dispensary.handler;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.*;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

public class StaticFileHandler implements HttpHandler {
    private final String baseDir;
    private static final Map<String, String> MIME_TYPES = new HashMap<>();

    static {
        MIME_TYPES.put("html", "text/html; charset=UTF-8");
        MIME_TYPES.put("htm", "text/html; charset=UTF-8");
        MIME_TYPES.put("css", "text/css; charset=UTF-8");
        MIME_TYPES.put("js", "application/javascript; charset=UTF-8");
        MIME_TYPES.put("json", "application/json; charset=UTF-8");
        MIME_TYPES.put("svg", "image/svg+xml");
        MIME_TYPES.put("png", "image/png");
        MIME_TYPES.put("webp", "image/webp");
        MIME_TYPES.put("jpg", "image/jpeg");
        MIME_TYPES.put("jpeg", "image/jpeg");
        MIME_TYPES.put("ico", "image/x-icon");
    }

    public StaticFileHandler(String baseDir) {
        this.baseDir = baseDir;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path == null || path.equals("/") || path.isBlank()) {
            path = "/index.html";
        }

        // Prevent directory traversal attacks
        if (path.contains("..")) {
            send404(exchange);
            return;
        }

        if (!path.startsWith("/")) {
            path = "/" + path;
        }

        byte[] bytes = null;
        String resolvedName = path;

        // 1. Try loading from filesystem (local dev / Docker)
        File file = new File(baseDir, path);
        if (!file.exists() || file.isDirectory()) {
            File htmlFile = new File(baseDir, path + ".html");
            if (htmlFile.exists() && !htmlFile.isDirectory()) {
                file = htmlFile;
            } else {
                file = null;
            }
        }

        if (file != null) {
            bytes = Files.readAllBytes(file.toPath());
            resolvedName = file.getName();
        } else {
            // 2. Fallback: load from JAR classpath (/web/...) for Maven/Railpack deployments
            String cpPath = "/web" + path;
            try (InputStream is = StaticFileHandler.class.getResourceAsStream(cpPath)) {
                if (is != null) {
                    bytes = is.readAllBytes();
                    resolvedName = cpPath;
                }
            }
            if (bytes == null) {
                String cpHtmlPath = "/web" + path + ".html";
                try (InputStream is = StaticFileHandler.class.getResourceAsStream(cpHtmlPath)) {
                    if (is != null) {
                        bytes = is.readAllBytes();
                        resolvedName = cpHtmlPath;
                    }
                }
            }
        }

        if (bytes == null) {
            send404(exchange);
            return;
        }

        String ext = getFileExtension(resolvedName);
        String contentType = MIME_TYPES.getOrDefault(ext.toLowerCase(), "application/octet-stream");

        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.getResponseHeaders().set("Cache-Control", "no-cache");
        exchange.sendResponseHeaders(200, bytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void send404(HttpExchange exchange) throws IOException {
        byte[] msg = "<h1>404 Not Found - Thapar Dispensary Portal</h1>".getBytes();
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(404, msg.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(msg);
        }
    }

    private String getFileExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        return (dot > 0 && dot < filename.length() - 1) ? filename.substring(dot + 1) : "";
    }
}

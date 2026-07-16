package cn.edu.neusoft.cs.datapipeline.crawl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.OutputStream;
import java.net.CookieManager;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;

public class HttpAuth implements AuthHandler {
    private static final Logger log = LoggerFactory.getLogger(HttpAuth.class);
    private static final int TIMEOUT_MS = 15000;

    private final String baseUrl;
    private final CookieManager cookieManager = new CookieManager();

    public HttpAuth(String baseUrl) {
        this.baseUrl = baseUrl;
        cookieManager.setCookiePolicy(java.net.CookiePolicy.ACCEPT_ALL);
        java.net.CookieHandler.setDefault(cookieManager);
    }

    @Override
    public String login(String username, String password) {
        var jwt = tryLogin(username, password);
        if (jwt != null) {
            return jwt;
        }
        log.info("Login failed, trying auto-register...");
        tryRegister(username, password);
        return tryLogin(username, password);
    }

    private String tryLogin(String username, String password) {
        try {
            var jwt = post("/api/auth/login", username, password);
            if (jwt != null) {
                log.info("Login success");
            }
            return jwt;
        } catch (Exception e) {
            log.warn("Login error: {}", e.getMessage());
            return null;
        }
    }

    private void tryRegister(String username, String password) {
        try {
            post("/api/auth/register", username, password);
        } catch (Exception e) {
            log.warn("Register error: {}", e.getMessage());
        }
    }

    private String post(String path, String username, String password) throws Exception {
        var uri = URI.create(baseUrl + path);
        cookieManager.getCookieStore().removeAll();

        var conn = (HttpURLConnection) uri.toURL().openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setConnectTimeout(TIMEOUT_MS);
        conn.setReadTimeout(TIMEOUT_MS);
        conn.setRequestProperty("Content-Type", "application/json");

        var body = credentialsJson(username, password);
        try (var os = conn.getOutputStream()) {
            os.write(body.getBytes(StandardCharsets.UTF_8));
        }

        int status = conn.getResponseCode();
        if (status >= 400) {
            log.warn("Auth request {} returned HTTP {}", path, status);
        }

        try (var is = conn.getInputStream()) {
            is.readAllBytes();
        } catch (Exception ignored) {
        }

        for (var cookie : cookieManager.getCookieStore().getCookies()) {
            if ("token".equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        log.warn("No token cookie in response");
        return null;
    }

    private static String credentialsJson(String username, String password) {
        return "{\"username\":\"" + escapeJson(username)
                + "\",\"password\":\"" + escapeJson(password) + "\"}";
    }

    private static String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    @Override
    public void close() {
    }
}

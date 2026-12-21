package com.careercompass.service;

import com.careercompass.model.Student;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Map;

public final class SupabaseService {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(15);
    private static final SupabaseService INSTANCE = new SupabaseService();

    private final HttpClient httpClient;

    private SupabaseService() {
        httpClient = HttpClient.newBuilder()
                .connectTimeout(REQUEST_TIMEOUT)
                .build();
    }

    public static SupabaseService getInstance() {
        return INSTANCE;
    }

    public static boolean isConfigured() {
        return hasText(setting("SUPABASE_URL")) && hasText(setting("SUPABASE_ANON_KEY"));
    }

    public Student register(String name, String email, String password, String degree, int semester)
            throws IOException, InterruptedException {
        requireConfiguration();
        Map<String, Object> metadata = Map.of(
                "name", name,
                "degree", degree,
                "semester", semester
        );
        Map<String, Object> payload = Map.of(
                "email", email,
                "password", password,
                "data", metadata
        );
        JsonNode response = send("/auth/v1/signup", "POST", payload, null);
        JsonNode user = response.has("user") ? response.path("user") : response;
        String id = user.path("id").asText("");
        if (id.isEmpty()) {
            throw new IOException("Supabase did not return a user id.");
        }
        return new Student(id, name, email, null, degree, semester,
                new ArrayList<>(), new ArrayList<>(), null, 0.0);
    }

    public Student login(String email, String password) throws IOException, InterruptedException {
        requireConfiguration();
        JsonNode response = send("/auth/v1/token?grant_type=password", "POST",
                Map.of("email", email, "password", password), null);
        if (response.path("access_token").asText("").isEmpty()) {
            throw new IOException("Supabase sign-in did not return an access token.");
        }

        JsonNode user = response.path("user");
        String id = user.path("id").asText("");
        if (id.isEmpty()) {
            throw new IOException("Supabase sign-in did not return a user id.");
        }
        JsonNode metadata = user.path("user_metadata");
        return new Student(
                id,
                metadata.path("name").asText(""),
                user.path("email").asText(email),
                null,
                metadata.path("degree").asText(""),
                metadata.path("semester").asInt(1),
                new ArrayList<>(), new ArrayList<>(), null, 0.0
        );
    }

    private JsonNode send(String path, String method, Object body, String token)
            throws IOException, InterruptedException {
        String projectUrl = normalizeUrl(setting("SUPABASE_URL"));
        String anonKey = setting("SUPABASE_ANON_KEY").trim();
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(projectUrl + path))
                .timeout(REQUEST_TIMEOUT)
                .header("apikey", anonKey)
                .header("Accept", "application/json");
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        if (body == null) {
            request.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            request.header("Content-Type", "application/json")
                    .method(method, HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(body)));
        }

        HttpResponse<String> response = httpClient.send(request.build(), HttpResponse.BodyHandlers.ofString());
        String responseBody = response.body();
        JsonNode parsed = responseBody == null || responseBody.isBlank()
            ? JSON.getNodeFactory().nullNode()
            : JSON.readTree(responseBody);
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            String message = parsed.path("msg").asText(
                    parsed.path("message").asText(
                            parsed.path("error_description").asText(parsed.path("error").asText(""))));
            if (message.isBlank()) {
                message = "Supabase request failed (HTTP " + response.statusCode() + ").";
            }
            throw new IOException(message);
        }
        return parsed;
    }

    private void requireConfiguration() throws IOException {
        if (!isConfigured()) {
            throw new IOException("Set SUPABASE_URL and SUPABASE_ANON_KEY before using account features.");
        }
    }

    private static String setting(String key) {
        String env = System.getenv(key);
        return hasText(env) ? env : System.getProperty(key);
    }

    private static String normalizeUrl(String value) {
        if (value == null) {
            return "";
        }
        String normalized = value.trim();
        while (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
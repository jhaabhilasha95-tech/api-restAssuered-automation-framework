package com.leadmanager.api.config;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

public final class ApiConfig {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = ApiConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new IllegalStateException("config.properties not found on classpath");
            }
            PROPS.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load config.properties", e);
        }
    }

    private ApiConfig() {}

    public static String baseUrl() {
        return require("base.url");
    }

    private static String originWithoutTrailingSlash() {
        String b = baseUrl();
        int n = b.length();
        return n > 0 && b.charAt(n - 1) == '/' ? b.substring(0, n - 1) : b;
    }

    /** Absolute URI so Rest Assured does not apply path-template logic to {@code /api/...} segments. */
    public static URI uriLogin() {
        return URI.create(originWithoutTrailingSlash() + "/api/login");
    }

    public static URI uriLeads() {
        return URI.create(originWithoutTrailingSlash() + "/api/leads");
    }

    public static String adminEmail() {
        return require("admin.email");
    }

    public static String adminPassword() {
        return require("admin.password");
    }

    public static Map<String, String> validAdminLoginBody() {
        return Map.of("email", adminEmail(), "password", adminPassword());
    }

    private static String require(String key) {
        String v = PROPS.getProperty(key);
        if (v == null || v.isEmpty()) {
            String fromSys = System.getProperty(key);
            if (fromSys != null && !fromSys.isEmpty()) {
                return fromSys;
            }
            String env = System.getenv(key.toUpperCase(Locale.ROOT).replace('.', '_'));
            if (env != null && !env.isEmpty()) {
                return env;
            }
            throw new IllegalStateException("Missing config: " + key);
        }
        return v;
    }
}

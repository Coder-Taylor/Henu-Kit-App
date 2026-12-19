package com.quizcraft.android;

import android.net.Uri;

/** Central product configuration. Keep URLs here so a staging build only changes one file. */
public final class AppConfig {
    public static final String APP_NAME = "HENU Kit";
    public static final String BASE_URL = "https://henukit.cn";
    public static final String UPDATE_MANIFEST_URL = "https://gitee.com/taylorchengitee/Android-exam-solving-assistant/raw/master/version.json";
    public static final String GITEE_REPOSITORY_URL = "https://gitee.com/taylorchengitee/Android-exam-solving-assistant";
    public static final String USER_AGENT_SUFFIX = " HENU-Kit-Android/" + BuildConfig.VERSION_NAME;

    private AppConfig() { }

    public static String route(String path) {
        if (path == null || path.trim().isEmpty() || "/".equals(path.trim())) return BASE_URL + "/";
        String normalized = path.startsWith("/") ? path : "/" + path;
        return BASE_URL + normalized;
    }

    public static boolean isAllowedHost(Uri uri) {
        if (uri == null || uri.getHost() == null) return false;
        String host = uri.getHost().toLowerCase();
        return host.equals("henukit.cn") || host.endsWith(".henukit.cn");
    }
}










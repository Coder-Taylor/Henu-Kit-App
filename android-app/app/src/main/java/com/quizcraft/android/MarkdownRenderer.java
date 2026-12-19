package com.quizcraft.android;

import android.text.Html;
import android.text.Spanned;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Small, dependency-free renderer for release notes and announcement text. */
public final class MarkdownRenderer {
    private static final Pattern HEADING = Pattern.compile("^(#{1,3})\\s+(.+)$");
    private static final Pattern BULLET = Pattern.compile("^\\s*[-*]\\s+(.+)$");
    private static final Pattern ORDERED = Pattern.compile("^\\s*\\d+[.)]\\s+(.+)$");

    private MarkdownRenderer() { }

    public static Spanned render(String markdown) {
        String source = markdown == null ? "" : markdown.replace("\\r\\n", "\\n").replace('\r', '\n');
        StringBuilder html = new StringBuilder();
        boolean codeBlock = false;
        boolean listOpen = false;
        for (String raw : source.split("\\n", -1)) {
            String line = raw.trim();
            if (line.startsWith("```")) {
                if (listOpen) { html.append("</ul>"); listOpen = false; }
                if (codeBlock) html.append("</pre>"); else html.append("<pre>");
                codeBlock = !codeBlock;
                continue;
            }
            if (codeBlock) { html.append(escape(raw)).append("\n"); continue; }
            if (line.isEmpty()) {
                if (listOpen) { html.append("</ul>"); listOpen = false; }
                html.append("<br>");
                continue;
            }
            Matcher heading = HEADING.matcher(line);
            if (heading.matches()) {
                if (listOpen) { html.append("</ul>"); listOpen = false; }
                int level = heading.group(1).length();
                html.append("<h").append(level).append(">").append(inline(heading.group(2)))
                        .append("</h").append(level).append(">");
                continue;
            }
            if (line.matches("-{3,}|_{3,}|\\*{3,}")) {
                if (listOpen) { html.append("</ul>"); listOpen = false; }
                html.append("<hr>");
                continue;
            }
            Matcher bullet = BULLET.matcher(line);
            Matcher ordered = ORDERED.matcher(line);
            if (bullet.matches() || ordered.matches()) {
                if (!listOpen) { html.append("<ul>"); listOpen = true; }
                String value = bullet.matches() ? bullet.group(1) : ordered.group(1);
                html.append("<li>").append(inline(value)).append("</li>");
                continue;
            }
            if (listOpen) { html.append("</ul>"); listOpen = false; }
            html.append(inline(line)).append("<br>");
        }
        if (listOpen) html.append("</ul>");
        if (codeBlock) html.append("</pre>");
        return Html.fromHtml(html.toString(), Html.FROM_HTML_MODE_LEGACY);
    }

    private static String inline(String value) {
        String escaped = escape(value);
        escaped = escaped.replaceAll("\\*\\*(.+?)\\*\\*", "<b>$1</b>");
        escaped = escaped.replaceAll("(?<!\\*)\\*([^*]+)\\*(?!\\*)", "<i>$1</i>");
        escaped = escaped.replaceAll("(?<!\\w)`([^`]+)`", "<tt>$1</tt>");
        return escaped;
    }

    private static String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}

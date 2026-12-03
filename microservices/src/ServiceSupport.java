import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;

public class ServiceSupport {
    static String readBody(HttpExchange x) throws IOException {
        return new String(x.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }
    static void send(HttpExchange x, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        x.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        x.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        x.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
        x.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        x.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = x.getResponseBody()) { out.write(bytes); }
    }
    static boolean options(HttpExchange x) throws IOException {
        if (!x.getRequestMethod().equalsIgnoreCase("OPTIONS")) return false;
        x.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        x.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
        x.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        x.sendResponseHeaders(204, -1); return true;
    }
    static String param(HttpExchange x, String key) {
        String query = x.getRequestURI().getRawQuery();
        if (query == null) return "";
        for (String pair : query.split("&")) {
            String[] p = pair.split("=", 2);
            if (p.length == 2 && p[0].equals(key)) {
                try { return URLDecoder.decode(p[1], StandardCharsets.UTF_8); }
                catch (Exception ignored) { return p[1]; }
            }
        }
        return "";
    }
    static String jsonString(String json, String key) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\\""+key+"\\\"\\s*:\\s*\\\"((?:\\\\.|[^\\\"])*)\\\"").matcher(json);
        if (!m.find()) return "";
        return m.group(1).replace("\\\"", "\"").replace("\\\\", "\\");
    }
    static int jsonInt(String json, String key) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\\""+key+"\\\"\\s*:\\s*(\\d+)").matcher(json);
        return m.find() ? Integer.parseInt(m.group(1)) : -1;
    }
    static String quote(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\"";
    }
    static String get(String url) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(url)).timeout(java.time.Duration.ofSeconds(3)).GET().build();
        return HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.ofString()).body();
    }
}

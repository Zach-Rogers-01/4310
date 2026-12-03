import com.sun.net.httpserver.*;
import java.net.*;
import java.util.regex.*;

public class NutritionSummaryService {
    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8083), 0);
        server.createContext("/summary", x -> {
            try {
                if (ServiceSupport.options(x)) return;
                String day = ServiceSupport.param(x, "day");
                String meals = ServiceSupport.get("http://localhost:8081/meals?day=" + URLEncoder.encode(day, "UTF-8"));
                Matcher m = Pattern.compile("\\\"calories\\\"\\s*:\\s*(\\d+)").matcher(meals);
                int total = 0; while (m.find()) total += Integer.parseInt(m.group(1));
                ServiceSupport.send(x, 200, "{\"day\":" + ServiceSupport.quote(day) + ",\"totalCalories\":" + total + "}");
            } catch (Exception e) { ServiceSupport.send(x, 503, "{\"error\":\"Nutrition summary is temporarily unavailable.\"}"); }
        });
        server.start(); System.out.println("Nutrition Summary Service: http://localhost:8083");
    }
}

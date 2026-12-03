import com.sun.net.httpserver.*;
import java.net.*;

public class DailyTrackingService {
    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8082), 0);
        server.createContext("/tracking", x -> {
            try {
                if (ServiceSupport.options(x)) return;
                String day = ServiceSupport.param(x, "day");
                String result = ServiceSupport.get("http://localhost:8081/meals?day=" + URLEncoder.encode(day, "UTF-8"));
                ServiceSupport.send(x, 200, result);
            } catch (Exception e) { ServiceSupport.send(x, 503, "{\"error\":\"Meal history is temporarily unavailable.\"}"); }
        });
        server.start(); System.out.println("Daily Tracking Service: http://localhost:8082");
    }
}

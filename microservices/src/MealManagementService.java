import com.sun.net.httpserver.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class MealManagementService {
    private static final Map<String, List<Meal>> meals = new ConcurrentHashMap<>();
    record Meal(String name, int calories) {}
    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8081), 0);
        server.createContext("/meals", x -> {
            try {
                if (ServiceSupport.options(x)) return;
                String method = x.getRequestMethod();
                if (method.equals("POST")) {
                    String body = ServiceSupport.readBody(x);
                    String day = ServiceSupport.jsonString(body, "day");
                    String name = ServiceSupport.jsonString(body, "name");
                    int calories = ServiceSupport.jsonInt(body, "calories");
                    if (day.isBlank() || name.isBlank() || calories < 0) { ServiceSupport.send(x, 400, "{\"error\":\"Enter a day, meal name, and non-negative calories.\"}"); return; }
                    meals.computeIfAbsent(day, k -> new CopyOnWriteArrayList<>()).add(new Meal(name, calories));
                    ServiceSupport.send(x, 201, "{\"message\":\"Meal added.\"}");
                } else if (method.equals("GET")) {
                    String day = ServiceSupport.param(x, "day");
                    ServiceSupport.send(x, 200, day.isEmpty() ? allMealsJson() : mealJson(day));
                } else if (method.equals("DELETE")) {
                    String day = ServiceSupport.param(x, "day"), name = ServiceSupport.param(x, "meal");
                    List<Meal> list = meals.get(day);
                    boolean removed = list != null && list.removeIf(m -> m.name().equalsIgnoreCase(name));
                    ServiceSupport.send(x, removed ? 200 : 404, "{\"message\":" + ServiceSupport.quote(removed ? "Meal removed." : "Meal not found.") + "}");
                } else ServiceSupport.send(x, 405, "{\"error\":\"Method not allowed.\"}");
            } catch (Exception e) { ServiceSupport.send(x, 500, "{\"error\":\"Meal service error.\"}"); }
        });
        server.start(); System.out.println("Meal Management Service: http://localhost:8081");
    }
    static String allMealsJson() {
        StringBuilder b = new StringBuilder("[\""); b.setLength(1);
        int count = 0;
        for (String day : meals.keySet()) { if (count++ > 0) b.append(','); b.append("{\"day\":").append(ServiceSupport.quote(day)).append(",\"meals\":").append(mealJson(day)).append('}'); }
        return b.append(']').toString();
    }
    static String mealJson(String day) {
        StringBuilder b = new StringBuilder("["); List<Meal> list = meals.getOrDefault(day, List.of());
        for (int i=0;i<list.size();i++) { Meal m=list.get(i); if(i>0)b.append(','); b.append("{\"name\":").append(ServiceSupport.quote(m.name())).append(",\"calories\":").append(m.calories()).append('}'); }
        return b.append(']').toString();
    }
}

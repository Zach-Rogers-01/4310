import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class MealHttpHandler implements HttpHandler {

    private MealTracker tracker;

    public MealHttpHandler(MealTracker tracker) {
        this.tracker = tracker;
    }

    private void addCorsHeaders(HttpExchange exchange) {

        exchange.getResponseHeaders().add(
                "Access-Control-Allow-Origin",
                "*"
        );

        exchange.getResponseHeaders().add(
                "Access-Control-Allow-Methods",
                "GET, POST, DELETE, PUT, OPTIONS"
        );

        exchange.getResponseHeaders().add(
                "Access-Control-Allow-Headers",
                "Content-Type"
        );
}

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        addCorsHeaders(exchange);

        String method = exchange.getRequestMethod();

        // Handle browser preflight request
        if (method.equalsIgnoreCase("OPTIONS")) {

            exchange.sendResponseHeaders(204, -1);

            return;
        }

        if (method.equalsIgnoreCase("POST")) {
            handlePost(exchange);
        }
        else if (method.equalsIgnoreCase("GET")) {
            handleGet(exchange);
        }
        else if (method.equalsIgnoreCase("DELETE")) {
            handleDelete(exchange);
        }
        else if (method.equalsIgnoreCase("PUT")) {
            handleExport(exchange);
}
    }

    private void handlePost(HttpExchange exchange) throws IOException {

        InputStream inputStream = exchange.getRequestBody();
        String body = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);

        String[] parts = body.split(",");

        String day = parts[0];
        String meal = parts[1];
        int calories = Integer.parseInt(parts[2]);

        tracker.addMeal(day, meal, calories);

        String response = "Meal added.";

        exchange.sendResponseHeaders(200, response.length());

        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }

    private void handleGet(HttpExchange exchange) throws IOException {

        String query = exchange.getRequestURI().getQuery();

        String day = query.split("=")[1];

        List<MealItem> meals = tracker.getMeals(day);

        StringBuilder response = new StringBuilder();

        response.append("[");

        for (int i = 0; i < meals.size(); i++) {

            MealItem meal = meals.get(i);

            response.append("{\"name\":\"")
                    .append(meal.getName())
                    .append("\",\"calories\":")
                    .append(meal.getCalories())
                    .append("}");

            if (i < meals.size() - 1) {
                response.append(",");
            }
        }

        response.append("]");

        byte[] responseBytes = response.toString().getBytes();

        exchange.getResponseHeaders().add("Content-Type", "application/json");

        exchange.sendResponseHeaders(200, responseBytes.length);

        OutputStream os = exchange.getResponseBody();

        os.write(responseBytes);

        os.close();
    }
    private void handleDelete(HttpExchange exchange) throws IOException {

            String query = exchange.getRequestURI().getQuery();

            String[] params = query.split("&");

            String day = params[0].split("=")[1];

            String mealName = params[1].split("=")[1];

            tracker.removeMeal(day, mealName);

            String response = "Meal removed.";

            exchange.sendResponseHeaders(200, response.length());

            OutputStream os = exchange.getResponseBody();

            os.write(response.getBytes());

            os.close();
        }

        private void handleExport(HttpExchange exchange) throws IOException {

        FileExporter.exportToTextFile(
                tracker.getAllMeals(),
                "exports/meals.txt"
        );

        String response = "Meals exported successfully.";

        exchange.sendResponseHeaders(200, response.length());

        OutputStream os = exchange.getResponseBody();

        os.write(response.getBytes());

        os.close();
    }
}


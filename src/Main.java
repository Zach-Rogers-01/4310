import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

public class Main {

    public static void main(String[] args) throws IOException {

        MealTracker tracker = new MealTracker();

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/meals", new MealHttpHandler(tracker));

        server.setExecutor(null);
        server.start();

        System.out.println("Server running at http://localhost:8080");

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            FileExporter.exportToTextFile(
                    tracker.getAllMeals(),
                    "exports/meals.txt"
            );
        }));
    }
}
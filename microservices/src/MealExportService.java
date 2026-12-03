import com.sun.net.httpserver.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.*;

public class MealExportService {
    private static final BlockingQueue<String> jobs = new LinkedBlockingQueue<>();
    private static final Map<String,String> status = new ConcurrentHashMap<>();
    private static final AtomicInteger ids = new AtomicInteger();
    public static void main(String[] args) throws Exception {
        Thread worker = new Thread(() -> { while (true) { try { String id=jobs.take(); status.put(id,"RUNNING"); export(id); status.put(id,"COMPLETE"); } catch (Exception e) { System.err.println("Export worker: " + e.getMessage()); } } });
        worker.setDaemon(true); worker.start();
        HttpServer server = HttpServer.create(new InetSocketAddress(8084), 0);
        server.createContext("/export", x -> {
            try {
                if (ServiceSupport.options(x)) return;
                if (x.getRequestMethod().equals("POST")) {
                    String id = "export-" + ids.incrementAndGet(); status.put(id,"QUEUED"); jobs.offer(id);
                    ServiceSupport.send(x, 202, "{\"jobId\":" + ServiceSupport.quote(id) + ",\"status\":\"QUEUED\"}");
                } else if (x.getRequestMethod().equals("GET")) {
                    String id=ServiceSupport.param(x,"id"); String s=status.getOrDefault(id,"NOT_FOUND");
                    ServiceSupport.send(x, s.equals("NOT_FOUND")?404:200, "{\"jobId\":"+ServiceSupport.quote(id)+",\"status\":"+ServiceSupport.quote(s)+"}");
                } else ServiceSupport.send(x,405,"{\"error\":\"Method not allowed.\"}");
            } catch (Exception e) { ServiceSupport.send(x,500,"{\"error\":\"Export service error.\"}"); }
        });
        server.start(); System.out.println("Meal Export Service: http://localhost:8084");
    }
    private static void export(String id) throws Exception {
        String json = ServiceSupport.get("http://localhost:8081/meals?all=true" );
        // The export endpoint obtains the complete set through the dedicated all-meals endpoint.
        Files.createDirectories(Path.of("exports"));
        StringBuilder text = new StringBuilder("Meal & Calorie Tracker Export\n\n");
        Matcher matcher = Pattern.compile("\\{\\\"day\\\":\\\"(.*?)\\\",\\\"meals\\\":(\\[.*?\\])\\}").matcher(json);
        while (matcher.find()) text.append(matcher.group(1)).append(": ").append(matcher.group(2)).append("\n");
        Files.writeString(Path.of("exports", "meals.txt"), text.toString());
    }
}

import com.sun.net.httpserver.*;
import java.net.*;
import java.net.http.*;
import java.io.*;
import java.time.Duration;

public class ApiGateway {
    private static final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8090), 0);
        server.createContext("/", x -> {
            try {
                String path=x.getRequestURI().getPath();
                String target;
                if (path.equals("/meals")) target="http://localhost:8081"+x.getRequestURI();
                else if (path.equals("/tracking")) target="http://localhost:8082"+x.getRequestURI();
                else if (path.equals("/summary")) target="http://localhost:8083"+x.getRequestURI();
                else if (path.equals("/export") || path.equals("/export/status")) target="http://localhost:8084"+x.getRequestURI().toString().replace("/export/status","/export");
                else { ServiceSupport.send(x,404,"{\"error\":\"Route not found.\"}"); return; }
                if (ServiceSupport.options(x)) return;
                HttpRequest.Builder b=HttpRequest.newBuilder(URI.create(target)).timeout(Duration.ofSeconds(5));
                String method=x.getRequestMethod();
                if(method.equals("GET")) b.GET(); else if(method.equals("DELETE")) b.DELETE(); else b.method(method,HttpRequest.BodyPublishers.ofString(ServiceSupport.readBody(x)));
                HttpResponse<String> response=client.send(b.build(),HttpResponse.BodyHandlers.ofString());
                ServiceSupport.send(x,response.statusCode(),response.body());
            } catch(Exception e) { ServiceSupport.send(x,503,"{\"error\":\"A service is temporarily unavailable. Please try again.\"}"); }
        });
        server.start(); System.out.println("API Gateway: http://localhost:8090");
    }
}

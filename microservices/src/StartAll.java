// Optional launcher: starts all five services in separate Java threads for a simple local demo.
public class StartAll {
    public static void main(String[] args) throws Exception {
        String[] services = {"ApiGateway", "MealManagementService", "DailyTrackingService", "NutritionSummaryService", "MealExportService"};
        for (String service : services) {
            ProcessBuilder pb = new ProcessBuilder("java", "-cp", "build", service);
            pb.inheritIO().start();
            Thread.sleep(500);
        }
        System.out.println("All services launched. Keep this terminal open; stop with Ctrl+C.");
        Thread.currentThread().join();
    }
}

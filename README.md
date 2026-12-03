# Meal & Calorie Tracker — Simple Microservices Version

This version keeps the original HTML/CSS/JavaScript frontend and uses Java's built-in HTTP server. It does not require Maven, Spring, Docker, or external libraries.

## Architecture

- **API Gateway (8090):** the frontend's single entry point; routes requests to the appropriate service.
- **Meal Management Service (8081):** owns meal data and handles adding, listing, and removing meals.
- **Daily Tracking Service (8082):** retrieves meals for a selected day by calling Meal Management synchronously.
- **Nutrition Summary Service (8083):** calculates daily calorie totals by calling Meal Management synchronously.
- **Meal Export Service (8084):** accepts export requests quickly, places them on a background queue, and writes `exports/meals.txt` asynchronously.

Meal data is kept in memory by the Meal Management Service, so it is shared by the other services through HTTP calls but is lost when that service restarts. This is a deliberately simple learning version; a managed SQL database would be the next persistence improvement. The export queue is in memory too, so queued jobs are not durable across restarts.

## Requirements

- JDK 17 or newer (uses the built-in `HttpServer` and `HttpClient` APIs).
- VS Code or another editor.
- A local static web server for the `Frontend` folder (such as VS Code Live Server).

## Run on Windows

1. Open the `MealTrackerProject` folder in VS Code.
2. Double-click `start.bat`, or run it from a terminal.
3. Keep the terminal open. It compiles the Java services and starts them.
4. Open `Frontend/index.html` with Live Server.
5. Add a meal, enter a day and click **Load Meals**, remove meals, or click **Export Meals**.
6. The export file is created at `exports/meals.txt` in the project folder.

## Run manually

From the project folder:

```bash
javac -d microservices/build microservices/src/*.java
java -cp microservices/build MealManagementService
java -cp microservices/build DailyTrackingService
java -cp microservices/build NutritionSummaryService
java -cp microservices/build MealExportService
java -cp microservices/build ApiGateway  # gateway listens on port 8090
```

Run each `java` command in its own terminal. Start the four services before the gateway.

## Request flow

- Add/remove meal: Browser → API Gateway → Meal Management (synchronous).
- Load meals: Browser → API Gateway → Daily Tracking → Meal Management (synchronous).
- Calorie total: Browser → API Gateway → Nutrition Summary → Meal Management (synchronous).
- Export: Browser → API Gateway → Meal Export (HTTP acknowledgement); the export worker processes the queued job in the background (asynchronous).

## Important limitations

- This is a small educational microservices demonstration, not a production deployment.
- Data is in memory; there are no user accounts, authentication, durable database, durable message broker, or production-grade service discovery.
- The API Gateway is a simple router, not a full security gateway or a load balancer for replicated instances.
- Services use simple local HTTP calls with timeouts. A production version would add stronger circuit-breaker logic, structured logging, health checks, and persistent storage.
- Each service currently runs as one instance. Clustering would require shared persistent data and a load balancer.

## Original project files

The original `src` and `Frontend` folders are retained for reference. The new distributed version is under `microservices/src` and the frontend now calls the gateway on port 8090.

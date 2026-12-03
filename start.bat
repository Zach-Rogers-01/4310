@echo off
cd /d "%~dp0"
if not exist microservices\build mkdir microservices\build
javac -d microservices\build microservices\src\*.java
if errorlevel 1 (
  echo Compilation failed. Make sure JDK 17 or newer is installed.
  pause
  exit /b 1
)
start "Meal Management" cmd /k java -cp microservices\build MealManagementService
start "Daily Tracking" cmd /k java -cp microservices\build DailyTrackingService
start "Nutrition Summary" cmd /k java -cp microservices\build NutritionSummaryService
start "Meal Export" cmd /k java -cp microservices\build MealExportService
 timeout /t 2 /nobreak >nul
start "API Gateway" cmd /k java -cp microservices\build ApiGateway
echo Services started. Open Frontend with Live Server.
pause

import java.util.*;

public class MealTracker {

    // Non-trivial data structure #1
    private HashMap<String, List<MealItem>> dailyMeals;

    public MealTracker() {
        dailyMeals = new HashMap<>();
    }

    public void addMeal(String day, String mealName, int calories) {
        dailyMeals.putIfAbsent(day, new ArrayList<>());

        // Non-trivial data structure #2
        dailyMeals.get(day).add(new MealItem(mealName, calories));
    }

    public boolean removeMeal(String day, String mealName) {
        if (!dailyMeals.containsKey(day)) {
            return false;
        }

        List<MealItem> meals = dailyMeals.get(day);

        return meals.removeIf(meal ->
                meal.getName().equalsIgnoreCase(mealName));
    }

    public List<MealItem> getMeals(String day) {
        return dailyMeals.getOrDefault(day, new ArrayList<>());
    }

    public int getTotalCalories(String day) {
        int total = 0;

        for (MealItem meal : getMeals(day)) {
            total += meal.getCalories();
        }

        return total;
    }

    public HashMap<String, List<MealItem>> getAllMeals() {
        return dailyMeals;
    }
}

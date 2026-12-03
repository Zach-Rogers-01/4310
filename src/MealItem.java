public class MealItem {
    private String name;
    private int calories;

    public MealItem(String name, int calories) {
        this.name = name;
        this.calories = calories;
    }

    public String getName() {
        return name;
    }

    public int getCalories() {
        return calories;
    }

    @Override
    public String toString() {
        return name + " - " + calories + " calories";
    }
}
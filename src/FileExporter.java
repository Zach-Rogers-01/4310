import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;

public class FileExporter {

    public static void exportToTextFile(
            HashMap<String, List<MealItem>> data,
            String fileName
    ) {

        try {

            File file = new File(fileName);

            File parentFolder = file.getParentFile();

            if (parentFolder != null && !parentFolder.exists()) {
                parentFolder.mkdirs();
            }

            FileWriter writer = new FileWriter(file);

            for (String day : data.keySet()) {

                writer.write("===== " + day + " =====\n");

                int total = 0;

                for (MealItem meal : data.get(day)) {

                    writer.write(meal.toString() + "\n");

                    total += meal.getCalories();
                }

                writer.write("Total Calories: " + total + "\n\n");
            }

            writer.close();

            System.out.println("Export complete.");

        } catch (IOException e) {

            e.printStackTrace();
        }
    }
}

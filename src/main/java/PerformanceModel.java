import weka.core.*;
import weka.classifiers.trees.J48;
import weka.core.converters.ConverterUtils.DataSource;

import java.util.Scanner;

public class PerformanceModel {
    public static void main(String[] args) {
        try {
            // 1. Load Data
            DataSource source = new DataSource("src/main/resources/students.arff");
            Instances data = source.getDataSet();
            data.setClassIndex(data.numAttributes() - 1);

            // 2. Train the "Brain"
            J48 tree = new J48();
            tree.buildClassifier(data);

            // 3. The Interactive Dashboard (Console Version)
            Scanner input = new Scanner(System.in);
            System.out.println("==========================================");
            System.out.println("   STUDENT PERFORMANCE PREDICTOR AI       ");
            System.out.println("==========================================");

            // Input simulation
            System.out.print("Enter Attendance % (0-100): ");
            double att = input.nextDouble();
            System.out.print("Enter Weekly Study Hours: ");
            double hours = input.nextDouble();
            System.out.print("Enter Mid-term Marks: ");
            double marks = input.nextDouble();

            // 4. Create a "Virtual Student" to test
            Instance newStudent = new DenseInstance(data.numAttributes());
            newStudent.setDataset(data);
            newStudent.setValue(0, att);
            newStudent.setValue(1, hours);
            newStudent.setValue(2, marks);
            // Defaulting others for now
            newStudent.setValue(3, "yes");
            newStudent.setValue(4, "yes");

            // 5. Predict!
            double label = tree.classifyInstance(newStudent);
            String prediction = data.classAttribute().value((int) label);

            System.out.println("\n------------------------------------------");
            System.out.println("AI ANALYSIS RESULT: " + prediction.toUpperCase());
            System.out.println("------------------------------------------");

            // Show the "Why" (Decision Logic)
            System.out.println("\nLogic used by AI:");
            System.out.println(tree.toString());

        } catch (Exception e) {
            System.out.println("Error: Make sure students.arff is in src/main/resources/");
            e.printStackTrace();
        }
    }
}
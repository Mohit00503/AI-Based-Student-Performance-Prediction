import javax.swing.*;
import java.awt.*;
import weka.core.*;
import weka.classifiers.trees.J48;
import weka.core.converters.ConverterUtils.DataSource;

public class StudentApp extends JFrame {
    private JTextField txtAttendance, txtHours, txtMarks;
    private JComboBox<String> cbAssignments, cbStress;
    private JLabel lblResult;
    private J48 classifier;
    private Instances dataStructure;

    public StudentApp() {
        setTitle("AI Student Performance Predictor");
        setSize(400, 450);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(8, 1, 10, 10));

        // 1. Initialize UI Elements
        txtAttendance = new JTextField();
        txtHours = new JTextField();
        txtMarks = new JTextField();
        cbAssignments = new JComboBox<>(new String[]{"yes", "no"});
        cbStress = new JComboBox<>(new String[]{"low", "medium", "high"});
        JButton btnPredict = new JButton("Predict Performance");
        lblResult = new JLabel("Result: Waiting for input...", SwingConstants.CENTER);
        lblResult.setFont(new Font("Arial", Font.BOLD, 16));

        // 2. Add Elements to Window
        add(new JLabel("  Attendance %:")); add(txtAttendance);
        add(new JLabel("  Weekly Study Hours:")); add(txtHours);
        add(new JLabel("  Mid-term Marks:")); add(txtMarks);
        add(new JLabel("  Assignments Done?")); add(cbAssignments);
        add(new JLabel("  Stress Level:")); add(cbStress);
        add(btnPredict); add(lblResult);

        // 3. Load AI Model
        initAI();

        // 4. Button Logic
        btnPredict.addActionListener(e -> performPrediction());

        setVisible(true);
    }

    private void initAI() {
        try {
            DataSource source = new DataSource("src/main/resources/students.arff");
            dataStructure = source.getDataSet();
            dataStructure.setClassIndex(dataStructure.numAttributes() - 1);
            classifier = new J48();
            classifier.buildClassifier(dataStructure);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading AI Model: " + e.getMessage());
        }
    }

    private void performPrediction() {
        try {
            Instance newStudent = new DenseInstance(dataStructure.numAttributes());
            newStudent.setDataset(dataStructure);
            newStudent.setValue(0, Double.parseDouble(txtAttendance.getText()));
            newStudent.setValue(1, Double.parseDouble(txtHours.getText()));
            newStudent.setValue(2, Double.parseDouble(txtMarks.getText()));
            newStudent.setValue(3, (String) cbAssignments.getSelectedItem());
            newStudent.setValue(4, (String) cbStress.getSelectedItem());

            double result = classifier.classifyInstance(newStudent);
            String prediction = dataStructure.classAttribute().value((int) result);

            lblResult.setText("Prediction: " + prediction);
            lblResult.setForeground(prediction.equals("Fail") ? Color.RED : new Color(0, 128, 0));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid Input. Please enter numbers.");
        }
    }

    public static void main(String[] args) {
        new StudentApp();
    }
}
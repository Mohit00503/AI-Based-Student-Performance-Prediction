import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import weka.core.*;
import weka.classifiers.trees.J48;
import weka.core.converters.ConverterUtils.DataSource;

public class AdvancedDashboard extends JFrame {
    private JTextField txtGPA, txtProject, txtAtt, txtStudy, txtSleep;
    private JComboBox<String> cbParticipation, cbStress;
    private JLabel lblResult, lblConfidence;
    private JTextArea txtTips;
    private J48 model;
    private Instances structure;

    // --- High-End Designer Palette ---
    Color colorPrimary = new Color(79, 70, 229);    // Modern Indigo
    Color colorBg = new Color(243, 244, 246);       // Soft Slate Grey
    Color colorCard = Color.WHITE;
    Color colorHeader = new Color(17, 24, 39);      // Midnight Blue/Black
    Color colorTextMain = new Color(31, 41, 55);    // Dark Grey
    Color colorTextMuted = new Color(107, 114, 128); // Muted Grey

    public AdvancedDashboard() {
        // Apply System Look and Feel
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}

        setTitle("Student Success Analytics Pro v6.0");
        setSize(1200, 850);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(colorBg);
        setLayout(new BorderLayout());

        // 1. LEFT NAVIGATION RAIL (Minimalist Sidebar)
        JPanel navRail = new JPanel();
        navRail.setBackground(colorHeader);
        navRail.setPreferredSize(new Dimension(80, 0));
        add(navRail, BorderLayout.WEST);

        // 2. MAIN WORKSPACE
        JPanel workspace = new JPanel(new BorderLayout(30, 25));
        workspace.setOpaque(false);
        workspace.setBorder(new EmptyBorder(40, 50, 50, 50));

        // --- HEADER SECTION ---
        JPanel headerArea = new JPanel(new BorderLayout());
        headerArea.setOpaque(false);

        JLabel title = new JLabel("Academic Insight Dashboard");
        title.setFont(new Font("SansSerif", Font.BOLD, 36));
        title.setForeground(colorHeader);

        JLabel subtitle = new JLabel("AI-Powered Behavioral Analytics & Performance Prediction");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 16));
        subtitle.setForeground(colorTextMuted);

        headerArea.add(title, BorderLayout.NORTH);
        headerArea.add(subtitle, BorderLayout.SOUTH);
        workspace.add(headerArea, BorderLayout.NORTH);

        // --- CENTER CONTENT (Two Column Card Layout) ---
        JPanel contentGrid = new JPanel(new GridLayout(1, 2, 40, 0));
        contentGrid.setOpaque(false);

        // LEFT COLUMN: INPUT CARD
        JPanel inputCard = createStyledCard();
        inputCard.setLayout(new BoxLayout(inputCard, BoxLayout.Y_AXIS));
        setupInputs(inputCard);

        // RIGHT COLUMN: RESULTS & TIPS
        JPanel resultCard = createStyledCard();
        resultCard.setLayout(new BorderLayout(0, 25));

        // Result Hero Area (The Big Display)
        JPanel resHero = new JPanel();
        resHero.setLayout(new BoxLayout(resHero, BoxLayout.Y_AXIS));
        resHero.setOpaque(false);

        lblResult = new JLabel("READY");
        // DECREASED FONT SIZE FROM 90 TO 64
        lblResult.setFont(new Font("SansSerif", Font.BOLD, 64));
        lblResult.setForeground(new Color(229, 231, 235));
        lblResult.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblConfidence = new JLabel("WAITING FOR DATA ENTRY");
        // DECREASED FONT SIZE FROM 14 TO 12
        lblConfidence.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblConfidence.setForeground(colorTextMuted);
        lblConfidence.setAlignmentX(Component.CENTER_ALIGNMENT);

        resHero.add(Box.createVerticalGlue());
        resHero.add(lblResult);
        resHero.add(lblConfidence);
        resHero.add(Box.createVerticalGlue());

        resultCard.add(resHero, BorderLayout.NORTH);

        // Insights / Tips Area
        txtTips = new JTextArea("Predictive insights and academic roadmaps will be generated here...");
        txtTips.setFont(new Font("Serif", Font.ITALIC, 18));
        txtTips.setLineWrap(true);
        txtTips.setWrapStyleWord(true);
        txtTips.setEditable(false);
        txtTips.setBackground(new Color(250, 251, 254));
        txtTips.setForeground(colorTextMain);
        txtTips.setBorder(new EmptyBorder(20, 20, 20, 20));

        JScrollPane scrollTips = new JScrollPane(txtTips);
        scrollTips.setBorder(new LineBorder(new Color(241, 245, 249), 1));
        resultCard.add(scrollTips, BorderLayout.CENTER);

        contentGrid.add(inputCard);
        contentGrid.add(resultCard);
        workspace.add(contentGrid, BorderLayout.CENTER);

        add(workspace, BorderLayout.CENTER);

        loadModel();
        setVisible(true);
    }

    private void setupInputs(JPanel card) {
        addHeading(card, "ACADEMIC PROFILE");
        txtGPA = addStyledField(card, "Cumulative GPA (0.0 - 4.0)", "3.8");
        txtProject = addStyledField(card, "Project Marks (0-100)", "85");
        txtAtt = addStyledField(card, "Attendance Percentage (%)", "92");

        addHeading(card, "BEHAVIORAL VECTORS");
        cbParticipation = addStyledCombo(card, "Classroom Engagement", new String[]{"low", "medium", "high"});
        txtStudy = addStyledField(card, "Self-Study Hours (Daily)", "5");
        txtSleep = addStyledField(card, "Sleep Cycle (Daily)", "7");
        cbStress = addStyledCombo(card, "Perceived Stress Level", new String[]{"low", "medium", "high"});

        card.add(Box.createRigidArea(new Dimension(0, 30)));

        JButton btnAnalyze = new JButton("COMPUTE PREDICTION");
        btnAnalyze.setBackground(colorPrimary);
        btnAnalyze.setForeground(Color.WHITE);
        btnAnalyze.setFont(new Font("SansSerif", Font.BOLD, 16));
        btnAnalyze.setOpaque(true);
        btnAnalyze.setBorderPainted(false);
        btnAnalyze.setFocusPainted(false);
        btnAnalyze.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
        btnAnalyze.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAnalyze.addActionListener(e -> runInference());
        card.add(btnAnalyze);
    }

    // --- UI DESIGN HELPERS ---
    private JPanel createStyledCard() {
        JPanel p = new JPanel();
        p.setBackground(colorCard);
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(226, 232, 240), 1),
                new EmptyBorder(30, 35, 35, 35)
        ));
        return p;
    }

    private void addHeading(JPanel p, String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 13));
        l.setForeground(colorPrimary);
        l.setBorder(new EmptyBorder(25, 0, 10, 0));
        p.add(l);
    }

    private JTextField addStyledField(JPanel p, String label, String def) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(colorTextMain);
        p.add(l);

        JTextField f = new JTextField(def);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        f.setBackground(new Color(251, 252, 255));
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(209, 213, 219), 1),
                new EmptyBorder(5, 12, 5, 12)
        ));
        p.add(f);
        p.add(Box.createRigidArea(new Dimension(0, 12)));
        return f;
    }

    private JComboBox<String> addStyledCombo(JPanel p, String label, String[] items) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(colorTextMain);
        p.add(l);

        JComboBox<String> c = new JComboBox<>(items);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        p.add(c);
        p.add(Box.createRigidArea(new Dimension(0, 12)));
        return c;
    }

    // --- CORE LOGIC (Weka Integration) ---
    private void loadModel() {
        try {
            // Ensure this file exists in your project path!
            DataSource source = new DataSource("src/main/resources/students.arff");
            structure = source.getDataSet();
            structure.setClassIndex(structure.numAttributes() - 1);
            model = new J48();
            model.buildClassifier(structure);
        } catch (Exception e) {
            System.err.println("Model Loading Failed. Check students.arff path.");
        }
    }

    private void runInference() {
        try {
            double gpa = Double.parseDouble(txtGPA.getText());
            double sleep = Double.parseDouble(txtSleep.getText());
            double attend = Double.parseDouble(txtAtt.getText());
            String stress = (String)cbStress.getSelectedItem();

            Instance s = new DenseInstance(structure.numAttributes());
            s.setDataset(structure);
            s.setValue(0, gpa);
            s.setValue(1, Double.parseDouble(txtProject.getText()));
            s.setValue(2, attend);
            s.setValue(3, Double.parseDouble(txtStudy.getText()));
            s.setValue(4, (String)cbParticipation.getSelectedItem());
            s.setValue(5, sleep);
            s.setValue(6, stress);

            double res = model.classifyInstance(s);
            String pred = structure.classAttribute().value((int) res);

            // UI Update: Result Animation
            lblResult.setText(pred.toUpperCase());
            if (pred.equals("Fail")) lblResult.setForeground(new Color(220, 38, 38));
            else if (pred.equals("Distinction")) lblResult.setForeground(new Color(16, 185, 129));
            else lblResult.setForeground(colorPrimary);

            lblConfidence.setText("AI ANALYSIS SUCCESSFUL");

            // UNIQUE TIP ENGINE (Personalized based on input values)
            StringBuilder tips = new StringBuilder("AI RECOMMENDATION:\n\n");
            if (pred.equals("Distinction")) {
                tips.append("★ Excellence detected! ");
                if (sleep < 6) tips.append("However, your sleep cycle is low. Prioritize rest to avoid burnout.");
                else tips.append("Maintain your current study-life balance to sustain this performance.");
            } else if (pred.equals("Pass")) {
                tips.append("✓ You are in the safe zone. ");
                if (attend < 80) tips.append("To move to Distinction, focus on increasing your attendance by 10%.");
                else if (stress.equals("high")) tips.append("Your stress levels are high. Try peer-group study to lower exam anxiety.");
                else tips.append("Increasing self-study by 1 hour daily could significantly boost your grades.");
            } else {
                tips.append("⚠ Critical Intervention Recommended. ");
                if (gpa < 2.0 && attend < 60) tips.append("Priority 1: Improve attendance. You are missing core foundational concepts.");
                else tips.append("Focus on technical project completion to secure a passing grade.");
            }
            txtTips.setText(tips.toString());

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Validation Error: Please check that all numeric fields are filled correctly.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdvancedDashboard());
    }
}
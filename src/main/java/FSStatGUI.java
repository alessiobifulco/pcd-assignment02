import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class FSStatGUI extends JFrame {

    private final JTextField dirField;
    private final JTextField maxFsField;
    private final JTextField nbField;
    private final JButton startButton;
    private final JButton stopButton;
    private final JTextArea outputArea;

    public FSStatGUI(FSStatController controller) {
        super("FSStat Monitor");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 400);
        setLayout(new BorderLayout(5, 5));

        dirField = new JTextField("", 20);
        maxFsField = new JTextField("1000", 6);
        nbField = new JTextField("4", 3);
        startButton = new JButton("Start");
        stopButton = new JButton("Stop");
        stopButton.setEnabled(false);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Dir:"));
        topPanel.add(dirField);
        topPanel.add(new JLabel("MaxFS:"));
        topPanel.add(maxFsField);
        topPanel.add(new JLabel("NB:"));
        topPanel.add(nbField);
        topPanel.add(startButton);
        topPanel.add(stopButton);

        outputArea = new JTextArea();
        outputArea.setEditable(false);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        startButton.addActionListener(_ -> {
            try {
                File dir = new File(dirField.getText().trim());
                long maxFS = Long.parseLong(maxFsField.getText().trim());
                int nb = Integer.parseInt(nbField.getText().trim());
                controller.startAnalysis(dir, maxFS, nb);
            } catch (NumberFormatException ex) {
                appendLog("Invalid numeric parameters.");
            }
        });

        stopButton.addActionListener(_ -> {
            stopButton.setEnabled(false);
            controller.stopAnalysis();
        });
    }

    public void setRunning(boolean running) {
        startButton.setEnabled(!running);
        stopButton.setEnabled(running);
        dirField.setEnabled(!running);
        maxFsField.setEnabled(!running);
        nbField.setEnabled(!running);
    }

    public void appendLog(String text) {
        outputArea.append(text + "\n");
        outputArea.setCaretPosition(outputArea.getDocument().getLength());
    }

    public void clearLog() {
        outputArea.setText("");
    }

    public void display() {
        SwingUtilities.invokeLater(() -> setVisible(true));
    }
}
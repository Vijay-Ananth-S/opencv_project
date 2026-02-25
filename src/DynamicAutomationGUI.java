import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.videoio.VideoCapture;
import org.opencv.imgcodecs.Imgcodecs;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;

public class DynamicAutomationGUI extends JFrame {

    static {
        System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
    }

    private JLabel cameraLabel;
    private JTextField textField;
    private JButton startButton;

    private VideoCapture camera;
    private Mat frame;

    public DynamicAutomationGUI() {

        setTitle("OCR Automation");
        setSize(800, 600);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        cameraLabel = new JLabel();
        add(cameraLabel, BorderLayout.CENTER);

        JPanel controlPanel = new JPanel();

        textField = new JTextField(15);
        startButton = new JButton("Start");

        controlPanel.add(new JLabel("Target Text:"));
        controlPanel.add(textField);
        controlPanel.add(startButton);

        add(controlPanel, BorderLayout.SOUTH);

        startButton.addActionListener(this::runAutomation);

        camera = new VideoCapture(0);
        frame = new Mat();

        new Thread(this::cameraLoop).start();

        setVisible(true);
    }

    private void cameraLoop() {
        while (camera.isOpened()) {
            camera.read(frame);

            if (!frame.empty()) {
                try {
                    BufferedImage img = matToBufferedImage(frame);
                    cameraLabel.setIcon(new ImageIcon(img));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            try {
                Thread.sleep(30);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void runAutomation(ActionEvent e) {
        String target = textField.getText().trim();

        if (target.isEmpty()) {
            System.out.println("Enter text to search");
            return;
        }

        try {
            // Capture current frame
            Imgcodecs.imwrite("frame.png", frame);

            // Run Tesseract
            ProcessBuilder pb = new ProcessBuilder(
                    "C:\\Program Files\\Tesseract-OCR\\tesseract.exe",
                    "frame.png",
                    "output"
            );

            pb.redirectErrorStream(true);
            Process process = pb.start();
            process.waitFor();

            // Read OCR result
            String text = readFile("output.txt");

            System.out.println("OCR Result:\n" + text);

            if (text.toLowerCase().contains(target.toLowerCase())) {
                System.out.println("Target found: " + target);

                movePlotter(2000, 1500); // example coordinates
                touch();
                movePlotter(0, 0); // return home
            } else {
                System.out.println("Target not found");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private String readFile(String path) throws Exception {
        BufferedReader br = new BufferedReader(new FileReader(path));
        StringBuilder sb = new StringBuilder();
        String line;

        while ((line = br.readLine()) != null) {
            sb.append(line).append("\n");
        }

        br.close();
        return sb.toString();
    }

    private void movePlotter(int x, int y) {
        System.out.println("Moving plotter to: X=" + x + " Y=" + y);
        // Replace with your serial EBB command
    }

    private void touch() {
        System.out.println("Touch action");
    }

    private BufferedImage matToBufferedImage(Mat mat) throws Exception {
        File temp = new File("temp.png");
        Imgcodecs.imwrite(temp.getAbsolutePath(), mat);
        return ImageIO.read(temp);
    }

    public static void main(String[] args) {
        new DynamicAutomationGUI();
    }
}

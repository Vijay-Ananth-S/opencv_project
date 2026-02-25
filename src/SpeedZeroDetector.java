import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import org.opencv.videoio.VideoCapture;

import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;

import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class SpeedZeroDetector {

    static {
        System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
    }

    public static void main(String[] args) {

        VideoCapture camera = new VideoCapture(0);

        if (!camera.isOpened()) {
            System.out.println("Camera not opened!");
            return;
        }

        ITesseract tesseract = new Tesseract();
        tesseract.setDatapath("C:\\Program Files\\Tesseract-OCR\\tessdata");
        tesseract.setTessVariable("tessedit_char_whitelist", "0123456789");

        Mat frame = new Mat();

        System.out.println("Monitoring started... Press CTRL+C to stop.");

        while (true) {

            if (!camera.read(frame)) {
                break;
            }

            // 👇 Adjust these coordinates to match speed display area
            Rect speedRegion = new Rect(400, 200, 200, 120);
            Mat cropped = new Mat(frame, speedRegion);

            Mat gray = new Mat();
            Imgproc.cvtColor(cropped, gray, Imgproc.COLOR_BGR2GRAY);
            Imgproc.threshold(gray, gray, 150, 255, Imgproc.THRESH_BINARY);

            Imgcodecs.imwrite("temp.png", gray);

            try {
                String result = tesseract.doOCR(new java.io.File("temp.png"));
                result = result.trim();

                System.out.println("Detected: " + result);

                if (result.equals("0")) {

                    String timestamp =
                            new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss-SSS")
                                    .format(new Date());

                    String imageName = "SpeedZero_" + timestamp + ".png";

                    Imgcodecs.imwrite(imageName, frame);

                    logEvent(timestamp);

                    System.out.println("🚨 Speed = 0 detected at " + timestamp);
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        camera.release();
    }

    private static void logEvent(String timestamp) {

        try {
            FileWriter writer = new FileWriter("SpeedZeroLog.csv", true);
            writer.append(timestamp);
            writer.append("\n");
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

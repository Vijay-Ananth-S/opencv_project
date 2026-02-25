package src;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import java.io.File;

public class TestOCR {

    public static void main(String[] args) {

        Tesseract tesseract = new Tesseract();

        // Only tessdata folder needed
        tesseract.setDatapath("C:\\Program Files\\Tesseract-OCR\\tessdata");

        try {
            String text = tesseract.doOCR(new File("music.png"));
            System.out.println("OCR Result:");
            System.out.println(text);
        }
        catch (TesseractException e) {
            e.printStackTrace();
        }
    }
}

package service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

public class FileService {
    
    public String extractTextFromPDF(String filePath) {
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                return "File not found: " + filePath;
            }
            PDDocument document = Loader.loadPDF(file);
            PDFTextStripper pdfStripper = new PDFTextStripper();
            String text = pdfStripper.getText(document);
            document.close();
            
            if (text == null || text.trim().isEmpty()) {
                return "No text content found in the PDF file.";
            }
            
            return text.trim();
        } catch (Exception e) {
            return "Error reading PDF: " + e.getMessage();
        }
    }
    public String extractTextFromImage(String filePath) {
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                return "File not found: " + filePath;
            }
            return "Image file detected. Content extraction requires OCR library implementation.";
        } catch (Exception e) {
            return "Error processing image: " + e.getMessage();
        }
    }
    
    public String readTextFile(String filePath) {
        try {
            return new String(Files.readAllBytes(Paths.get(filePath)));
        } catch (IOException e) {
            return "Error reading file: " + e.getMessage();
        }
    }
}

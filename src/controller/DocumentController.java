package controller;
import database.DatabaseManager;
import model.Document;
import service.FileService;
public class DocumentController {
    private DatabaseManager dbManager;
    private FileService fileService;
    public DocumentController() {
        this.dbManager = new DatabaseManager();
        this.fileService = new FileService();
    }
    public boolean uploadDocument(int userId, String filePath, String fileName) {
        String fileType = getFileType(fileName);
        String content = "";
        if (fileType.equals("pdf")) {
            content = fileService.extractTextFromPDF(filePath);
        } else if (fileType.equals("image")) {
            content = fileService.extractTextFromImage(filePath);
        } else {
            content = fileService.readTextFile(filePath);
        }   
        Document document = new Document(userId, fileName, filePath, fileType, content);
        return dbManager.saveDocument(document);
    }
    public Document getLatestDocument(int userId) {
        return dbManager.getDocumentByUserId(userId);
    }   
    private String getFileType(String fileName) {
        String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
        if (extension.equals("pdf")) {
            return "pdf";
        } else if (extension.matches("jpg|jpeg|png|gif|bmp")) {
            return "image";
        } else {
            return "text";
        }
    }
}
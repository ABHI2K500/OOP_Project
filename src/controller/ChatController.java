package controller;

import model.Document;
import service.GeminiService;

public class ChatController {
    private GeminiService geminiService;
    private DocumentController documentController;
    
    public ChatController() {
        this.geminiService = new GeminiService();
        this.documentController = new DocumentController();
    }
    
    public String getResponse(String question, int userId) {
        Document document = documentController.getLatestDocument(userId);
        String context = document != null ? document.getContent() : "No document uploaded yet.";
        return geminiService.getResponse(question, context);
    }
}

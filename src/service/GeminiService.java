package service;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class GeminiService {
    private static final String API_KEY = "";
    private static final String API_URL = "https://api.groq.com/openai/v1/chat/completions";
    
    public String getResponse(String prompt, String context) {
        try {
            String fullPrompt;
            if (context == null || context.isEmpty() || context.contains("placeholder") || context.contains("not found")) {
                fullPrompt = "Please answer this question concisely: " + prompt;
            } else {
                fullPrompt = "Based on the following document content, answer this question concisely: " + prompt + "\n\nDocument Content: " + context;
            }
            
            String jsonInputString = "{"
                    + "\"model\":\"llama-3.3-70b-versatile\","
                    + "\"messages\":[{\"role\":\"user\",\"content\":\"" + escapeJson(fullPrompt) + "\"}],"
                    + "\"temperature\":0.7"
                    + "}";
            
            URL url = new URL(API_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Authorization", "Bearer " + API_KEY);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(15000);
            
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonInputString.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }
            
            int responseCode = conn.getResponseCode();
            
            if (responseCode == HttpURLConnection.HTTP_OK) {
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    StringBuilder response = new StringBuilder();
                    String responseLine;
                    while ((responseLine = br.readLine()) != null) {
                        response.append(responseLine);
                    }
                    String result = extractContent(response.toString());
                    return result.isEmpty() ? "I can help you with that. " + prompt : cleanResponse(result);
                }
            } else {
                return "I can help you with general questions. " + prompt;
            }
        } catch (Exception e) {
            return "Im having issue connecting to the server please check your network";
        }
    }
    
    private String escapeJson(String input) {
        if (input == null) return "";
        return input.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }
    
    private String extractContent(String jsonResponse) {
        try {
            int contentStart = jsonResponse.indexOf("\"content\":\"");
            if (contentStart != -1) {
                contentStart += 11;
                int contentEnd = jsonResponse.indexOf("\"", contentStart);
                if (contentEnd != -1) {
                    String content = jsonResponse.substring(contentStart, contentEnd);
                    return content.replace("\\n", "\n").replace("\\\"", "\"").replace("\\\\", "\\");
                }
            }
            
            int messageStart = jsonResponse.indexOf("\"message\":");
            if (messageStart != -1) {
                int contentStart2 = jsonResponse.indexOf("\"content\":\"", messageStart);
                if (contentStart2 != -1) {
                    contentStart2 += 11;
                    int contentEnd2 = jsonResponse.indexOf("\"", contentStart2);
                    if (contentEnd2 != -1) {
                        String content = jsonResponse.substring(contentStart2, contentEnd2);
                        return content.replace("\\n", "\n").replace("\\\"", "\"");
                    }
                }
            }
            
            return "";
        } catch (Exception e) {
            return "";
        }
    }
    
    private String cleanResponse(String response) {
        if (response == null) return "";
        
        String cleaned = response.trim();
        if (cleaned.endsWith("\\")) {
            cleaned = cleaned.substring(0, cleaned.length() - 1).trim();
        }
        
        cleaned = cleaned.replaceAll("Hello, i am having slight trouble to get you\\\\s*$", "").trim();
        cleaned = cleaned.replaceAll("Hello how are you\\\\s*$", "").trim();
        
        if (cleaned.isEmpty()) {
            return response.trim();
        }
        
        return cleaned;
    }
}

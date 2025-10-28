package model;

public class Document {
    private int id;
    private int userId;
    private String fileName;
    private String filePath;
    private String fileType;
    private String content;
    
    public Document() {}
    
    public Document(int userId, String fileName, String filePath, String fileType, String content) {
        this.userId = userId;
        this.fileName = fileName;
        this.filePath = filePath;
        this.fileType = fileType;
        this.content = content;
    }
    
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    
    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}

package database;

import model.User;
import model.Document;
import java.sql.*;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/chatbot_db";
    private static final String DB_USER = "ABA";
    private static final String DB_PASSWORD = "asdfghjkl;'";
    
    public DatabaseManager() {
        initializeDatabase();
    }
    
    private void initializeDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            createDatabase();
            createTables();
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Database initialization error!");
            e.printStackTrace();
        }
    }
    
    private void createDatabase() throws SQLException {
        String serverUrl = "jdbc:mysql://localhost:3306?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";
        try (Connection conn = DriverManager.getConnection(serverUrl, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE DATABASE IF NOT EXISTS chatbot_db");
            stmt.execute("USE chatbot_db");
        }
    }
    
    private void createTables() throws SQLException {
        try (Connection conn = DriverManager.getConnection(DB_URL + "?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC", DB_USER, DB_PASSWORD)) {
            String createUserTable = "CREATE TABLE IF NOT EXISTS users (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "email VARCHAR(255) UNIQUE NOT NULL, " +
                    "password VARCHAR(255) NOT NULL)";
            
            String createDocumentTable = "CREATE TABLE IF NOT EXISTS documents (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "user_id INT NOT NULL, " +
                    "file_name VARCHAR(255) NOT NULL, " +
                    "file_path VARCHAR(500) NOT NULL, " +
                    "file_type VARCHAR(50) NOT NULL, " +
                    "content TEXT, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)";
            
            Statement stmt = conn.createStatement();
            stmt.execute(createUserTable);
            stmt.execute(createDocumentTable);
            
            System.out.println("Database tables created successfully!");
        }
    }
    
    public boolean registerUser(String email, String password) {
        String sql = "INSERT INTO users (email, password) VALUES (?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL + "?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC", DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            pstmt.setString(2, password);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Registration error: " + e.getMessage());
            return false;
        }
    }
    
    public User authenticateUser(String email, String password) {
        String sql = "SELECT id, email, password FROM users WHERE email = ? AND password = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL + "?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC", DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new User(rs.getInt("id"), rs.getString("email"), rs.getString("password"));
            }
        } catch (SQLException e) {
            System.err.println("Authentication error: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    public boolean saveDocument(Document document) {
        String sql = "INSERT INTO documents (user_id, file_name, file_path, file_type, content) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL + "?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC", DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, document.getUserId());
            pstmt.setString(2, document.getFileName());
            pstmt.setString(3, document.getFilePath());
            pstmt.setString(4, document.getFileType());
            pstmt.setString(5, document.getContent());
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Document save error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public Document getDocumentByUserId(int userId) {
        String sql = "SELECT * FROM documents WHERE user_id = ? ORDER BY created_at DESC LIMIT 1";
        try (Connection conn = DriverManager.getConnection(DB_URL + "?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC", DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Document doc = new Document();
                doc.setId(rs.getInt("id"));
                doc.setUserId(rs.getInt("user_id"));
                doc.setFileName(rs.getString("file_name"));
                doc.setFilePath(rs.getString("file_path"));
                doc.setFileType(rs.getString("file_type"));
                doc.setContent(rs.getString("content"));
                return doc;
            }
        } catch (SQLException e) {
            System.err.println("Document retrieval error: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
}

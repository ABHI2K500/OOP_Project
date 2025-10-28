package view;

import controller.ChatController;
import controller.DocumentController;
import model.ChatMessage;
import model.User;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

public class ChatFrame extends JFrame {
    private User currentUser;
    private JTextArea chatArea;
    private JTextField inputField;
    private JButton sendButton;
    private JButton uploadButton;
    private ChatController chatController;
    private DocumentController documentController;
    private List<ChatMessage> chatHistory;
    
    public ChatFrame(User user) {
        this.currentUser = user;
        this.chatController = new ChatController();
        this.documentController = new DocumentController();
        this.chatHistory = new ArrayList<>();
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("AI Chatbot - Welcome " + user.getEmail());
        setSize(900, 700);
        setLocationRelativeTo(null);
        setVisible(true);
    }
    
    private void initializeComponents() {
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        chatArea.setBackground(new Color(245, 245, 245));
        chatArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        inputField = new JTextField(50);
        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        inputField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        
        sendButton = new JButton("Send");
        sendButton.setBackground(new Color(70, 130, 180));
        sendButton.setForeground(Color.WHITE);
        sendButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        sendButton.setFocusPainted(false);
        sendButton.setBorderPainted(false);
        
        uploadButton = new JButton("Upload Document");
        uploadButton.setBackground(new Color(34, 139, 34));
        uploadButton.setForeground(Color.WHITE);
        uploadButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        uploadButton.setFocusPainted(false);
        uploadButton.setBorderPainted(false);
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        topPanel.setBackground(new Color(240, 240, 240));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        topPanel.add(uploadButton);
        add(topPanel, BorderLayout.NORTH);
        
        JScrollPane scrollPane = new JScrollPane(chatArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        add(scrollPane, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        bottomPanel.setBackground(new Color(240, 240, 240));
        
        bottomPanel.add(inputField, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(new Color(240, 240, 240));
        buttonPanel.add(sendButton);
        bottomPanel.add(buttonPanel, BorderLayout.EAST);
        
        add(bottomPanel, BorderLayout.SOUTH);
        
        addWelcomeMessage();
    }
    
    private void setupEventHandlers() {
        sendButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                sendMessage();
            }
        });
        
        inputField.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    sendMessage();
                }
            }
        });
        
        uploadButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                uploadDocument();
            }
        });
    }
    private void addWelcomeMessage() {
        String welcomeMsg = "🤖 Welcome to AI Chatbot!\n\n" +
                           "📋 Please upload a document (PDF/Image/Text) to get started.\n" +
                           "❓ Once uploaded, you can ask questions about the document content.\n" +
                           "📤 Use the 'Upload Document' button above to get started!\n";
        addMessage(new ChatMessage(welcomeMsg, false));
    }
    
    private void sendMessage() {
        String message = inputField.getText().trim();
        if (message.isEmpty()) return;
        
        addMessage(new ChatMessage(message, true));
        inputField.setText("");
        
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                String response = chatController.getResponse(message, currentUser.getId());
                addMessage(new ChatMessage(response, false));
            }
        });
    }
    private void addMessage(ChatMessage chatMessage) {
        chatHistory.add(chatMessage);
        String formattedMessage = String.format("[%s] %s: %s%n", 
                chatMessage.getTimestamp(),
                chatMessage.isUser() ? "👤 You" : "🤖 AI Bot",
                chatMessage.getMessage());
        
        if (chatArea.getText().isEmpty()) {
            chatArea.setText(formattedMessage);
        } else {
            chatArea.append("\n" + formattedMessage);
        }
        
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }
    
    private void uploadDocument() {
        JFileChooser fileChooser = new JFileChooser();
        FileNameExtensionFilter filter = new FileNameExtensionFilter(
                "Documents (PDF, Images, Text)", "pdf", "jpg", "jpeg", "png", "txt", "doc", "docx");
        fileChooser.setFileFilter(filter);
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            String filePath = fileChooser.getSelectedFile().getAbsolutePath();
            String fileName = fileChooser.getSelectedFile().getName();
            
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    boolean success = documentController.uploadDocument(currentUser.getId(), filePath, fileName);
                    if (success) {
                        addMessage(new ChatMessage("✅ Document uploaded successfully! You can now ask questions about it.", false));
                    } else {
                        addMessage(new ChatMessage("❌ Failed to upload document. Please try again.", false));
                    }
                }
            });
        }
    }
}

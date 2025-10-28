package controller;

import database.DatabaseManager;
import model.User;
import utils.PasswordUtils;

public class AuthController {
    private DatabaseManager dbManager;
    
    public AuthController() {
        this.dbManager = new DatabaseManager();
    }
    public boolean register(String email, String password) {
        String hashedPassword = PasswordUtils.hashPassword(password);
        return dbManager.registerUser(email, hashedPassword);
    }
    public User login(String email, String password) {
        String hashedPassword = PasswordUtils.hashPassword(password);
        return dbManager.authenticateUser(email, hashedPassword);
    }
}

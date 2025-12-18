package main.ui;

import main.dao.AdminDAO;

public class LoginController {

    private final LoginUI view;
    private final AdminDAO adminDAO;

    public LoginController(LoginUI view) {
        this.view = view;
        this.adminDAO = new AdminDAO();
    }

    public void handleLogin(String username, String password) {
        // Run in background thread to avoid freezing GUI
        new Thread(() -> {
            try {
                Thread.sleep(500); // simulate checking delay
            } catch (InterruptedException ignored) {}

            boolean valid = adminDAO.validateLogin(username, password);

            if (valid) {
                view.onLoginSuccess(username);
            } else {
                view.onLoginFailed("Invalid username or password");
            }
        }).start();
    }
}

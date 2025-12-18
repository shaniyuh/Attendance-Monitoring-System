package main;

import javax.swing.SwingUtilities;
import main.ui.LoginUI;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginUI().setVisible(true);
        });
    }
}

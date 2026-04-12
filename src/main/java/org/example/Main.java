package org.example;

import com.formdev.flatlaf.FlatLightLaf;
import view.LoginView;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
            java.awt.EventQueue.invokeLater(() -> {
                LoginView login = new LoginView();
                login.setVisible(true);
            });

            System.out.println("🚀 Hệ thống khởi động thành công!");

        } catch (Exception e) {
            System.err.println("❌ Lỗi khởi động giao diện: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
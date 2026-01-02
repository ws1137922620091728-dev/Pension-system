package com.yanglao;

import com.yanglao.ui.LoginFrame;
import com.yanglao.ui.UIScale;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        // 全局UI缩放：1.25 比较适合（原 1.5 偏大）
        UIScale.forceApplyAfterLaf(1.25);

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}

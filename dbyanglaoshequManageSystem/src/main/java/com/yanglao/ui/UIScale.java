package com.yanglao.ui;

import javax.swing.*;
import javax.swing.plaf.FontUIResource;
import java.awt.*;
import java.util.Enumeration;

/**
 * Swing 全局放大（主要靠字体放大 + 表格行高/滚动条宽度等微调）。
 * 注意：Windows 上很多控件默认字体本来就不大，
 * 仅改 UIManager 可能被系统 LAF 覆盖，所以这里提供 forceApplyAfterLaf。
 */
public class UIScale {
    private UIScale() {}

    /**
     * 在设置 LookAndFeel 之后调用。
     */
    public static void forceApplyAfterLaf(double factor) {
        // 放大所有默认字体
        UIDefaults defaults = UIManager.getLookAndFeelDefaults();
        Enumeration<Object> keys = defaults.keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object value = defaults.get(key);
            if (value instanceof FontUIResource) {
                Font f = (Font) value;
                int newSize = (int) Math.round(f.getSize() * factor);
                defaults.put(key, new FontUIResource(f.getName(), f.getStyle(), newSize));
            }
        }

        // 常见组件字体再强制一遍（防止某些key没覆盖到）
        Font base = UIManager.getFont("Label.font");
        if (base == null) base = new Font("Microsoft YaHei", Font.PLAIN, 12);
        Font scaled = base.deriveFont((float) Math.round(base.getSize2D() * factor));

        String[] fontKeys = new String[]{
                "Label.font", "Button.font", "ToggleButton.font", "RadioButton.font", "CheckBox.font",
                "ComboBox.font", "TextField.font", "PasswordField.font", "TextArea.font", "TextPane.font",
                "EditorPane.font", "TitledBorder.font", "Menu.font", "MenuItem.font", "PopupMenu.font",
                "OptionPane.messageFont", "OptionPane.buttonFont", "Table.font", "TableHeader.font",
                "List.font", "Tree.font", "TabbedPane.font", "ToolTip.font"
        };
        for (String k : fontKeys) {
            UIManager.put(k, new FontUIResource(scaled));
        }

        // 表格行高：按“字体高度”一致性来算（你要求：行高跟字体高度调整一样）
        // 经验值：行高 = 字体size + padding(约8)
        int fontSize = scaled.getSize();
        int rowHeight = fontSize + 8;
        // 给一个下限避免太挤
        if (rowHeight < 22) rowHeight = 22;
        UIManager.put("Table.rowHeight", rowHeight);

        // 滚动条更宽一点（按字体大小适配）
        int sbw = (int) Math.round(Math.max(14, fontSize * 1.1));
        UIManager.put("ScrollBar.width", sbw);

        // 内边距/边框（跟随字体大小）
        int vPad = Math.max(3, (int) Math.round(fontSize * 0.25));
        int hPad = Math.max(6, (int) Math.round(fontSize * 0.6));
        UIManager.put("Button.margin", new Insets(vPad, hPad, vPad, hPad));

        int tfVPad = Math.max(3, (int) Math.round(fontSize * 0.2));
        int tfHPad = Math.max(6, (int) Math.round(fontSize * 0.45));
        UIManager.put("TextField.margin", new Insets(tfVPad, tfHPad, tfVPad, tfHPad));
    }

    /**
     * 兜底：强制设置所有 Frame/Dialog 的默认字体（对已经创建的组件不一定完全生效）。
     */
    public static void updateComponentTreeFont(Component root) {
        if (root == null) return;
        SwingUtilities.updateComponentTreeUI(root);
    }
}

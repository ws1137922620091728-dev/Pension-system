package com.yanglao.ui;

import javax.swing.*;
import javax.swing.plaf.FontUIResource;
import java.awt.*;
import java.util.Enumeration;

public class UIStyle {
    private UIStyle() {}


    public static void applyGlobalFont(int size) {
        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object value = UIManager.get(key);
            if (value instanceof FontUIResource) {
                Font f = (Font) value;
                UIManager.put(key, new FontUIResource(f.getName(), f.getStyle(), size));
            }
        }
    }
}


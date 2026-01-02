package com.yanglao.ui;

import javax.swing.*;
import java.awt.*;

public class TableUIUtil {
    private TableUIUtil() {}

    public static void applyRowHeight(JTable table) {
        if (table == null) return;
        Font f = table.getFont();
        if (f == null) return;
        int h = f.getSize() + 10;
        if (h < 24) h = 24;
        table.setRowHeight(h);
    }

    public static void applyRowHeight(JTable... tables) {
        if (tables == null) return;
        for (JTable t : tables) applyRowHeight(t);
    }
}


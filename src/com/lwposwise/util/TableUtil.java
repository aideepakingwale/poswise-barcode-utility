/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.lwposwise.util;

import java.awt.Component;
import java.awt.event.MouseEvent;
import javax.swing.JTable;

/**
 *
 * @author LogicoWise
 */
public class TableUtil {

    public static void updateRowHeights(JTable table) {
        for (int row = 0; row < table.getRowCount(); row++) {
            int rowHeight = table.getRowHeight();

            for (int column = 0; column < table.getColumnCount(); column++) {
                Component comp = table.prepareRenderer(table.getCellRenderer(row, column), row, column);
                rowHeight = Math.max(rowHeight, comp.getPreferredSize().height);
            }

            table.setRowHeight(row, rowHeight);
        }
    }

    public static int getClickedColumnIdx(JTable table, MouseEvent e) {
        int index = -1;
        index = table.convertColumnIndexToModel(table.columnAtPoint(e.getPoint())); //To change body of generated methods, choose Tools | Templates.
        return index;
    }
}

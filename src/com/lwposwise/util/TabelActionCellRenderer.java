/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.lwposwise.util;

import java.awt.Color;
import java.awt.Component;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

/**
 *
 * @author LogicoWise
 */
public class TabelActionCellRenderer extends DefaultTableCellRenderer{
    private Icon icon;

    public TabelActionCellRenderer() {
    }
    
    public TabelActionCellRenderer(String name) {
        //getClass().getResource("/images/bcgnew.png")
        icon = new ImageIcon(getClass().getResource("/images/deletexs.png"));
    }

    public Component getTableCellRendererComponent(
            JTable table, Object value, boolean selected, boolean focus, int row, int col) {
        super.getTableCellRendererComponent(table, value, selected, focus, row, col);
        setIcon(icon);
        
        return this;
    }
}

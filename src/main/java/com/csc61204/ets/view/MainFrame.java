package com.csc61204.ets.view;

import com.csc61204.ets.AppBranding;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.BorderLayout;

/** Top-level application window. */
public class MainFrame extends JFrame {

    public MainFrame() {
        super(AppBranding.FULL_TITLE);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setSize(1100, 720);
        getContentPane().setBackground(UiTheme.BACKGROUND);
        setLocationRelativeTo(null);
    }

    public void showPanel(JPanel panel) {
        getContentPane().removeAll();
        add(panel, BorderLayout.CENTER);
        revalidate();
        repaint();
        setVisible(true);
    }
}

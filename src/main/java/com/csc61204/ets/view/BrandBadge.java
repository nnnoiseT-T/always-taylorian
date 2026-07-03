package com.csc61204.ets.view;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;

/** Brand badge. */
public class BrandBadge extends JComponent {

    private static final int BADGE_WIDTH = 58;
    private static final int BADGE_HEIGHT = 58;

    public BrandBadge() {
        setPreferredSize(new Dimension(BADGE_WIDTH, BADGE_HEIGHT));
        setMinimumSize(new Dimension(BADGE_WIDTH, BADGE_HEIGHT));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D graphics2D = (Graphics2D) graphics.create();
        graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        graphics2D.setColor(new Color(35, 31, 32));
        Polygon topBar = new Polygon();
        topBar.addPoint(5, 5);
        topBar.addPoint(53, 5);
        topBar.addPoint(53, 21);
        topBar.addPoint(47, 28);
        topBar.addPoint(47, 17);
        topBar.addPoint(11, 17);
        topBar.addPoint(11, 28);
        topBar.addPoint(5, 21);
        graphics2D.fillPolygon(topBar);

        graphics2D.setColor(UiTheme.TAYLORS_RED);
        Polygon leftPillar = new Polygon();
        leftPillar.addPoint(18, 20);
        leftPillar.addPoint(24, 20);
        leftPillar.addPoint(24, 48);
        leftPillar.addPoint(18, 42);
        graphics2D.fillPolygon(leftPillar);

        Polygon rightPillar = new Polygon();
        rightPillar.addPoint(34, 20);
        rightPillar.addPoint(40, 20);
        rightPillar.addPoint(40, 42);
        rightPillar.addPoint(34, 48);
        graphics2D.fillPolygon(rightPillar);

        graphics2D.setColor(new Color(35, 31, 32));
        Polygon centerPillar = new Polygon();
        centerPillar.addPoint(27, 20);
        centerPillar.addPoint(31, 20);
        centerPillar.addPoint(31, 52);
        centerPillar.addPoint(29, 55);
        centerPillar.addPoint(27, 52);
        graphics2D.fillPolygon(centerPillar);

        graphics2D.dispose();
    }
}

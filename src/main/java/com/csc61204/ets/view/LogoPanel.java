package com.csc61204.ets.view;

import javax.swing.ImageIcon;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Image;
import java.net.URL;

/** Taylor's logo badge for page headers. */
public class LogoPanel extends JPanel {

    private static final String[] LOGO_PATHS = {
            "/images/taylors-logo.png",
            "/images/taylors-logo.jpeg",
            "/images/taylors-logo.jpg",
            "/images/taylor-logo.png",
            "/images/logo.png",
            "/images/logo.jpeg",
            "/images/logo.jpg",
            "/images/new-logo.png"
    };
    private static final int CARD_WIDTH = 76;
    private static final int CARD_HEIGHT = 76;
    private static final int MAX_LOGO_WIDTH = 58;
    private static final int MAX_LOGO_HEIGHT = 58;

    public LogoPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setPreferredSize(new Dimension(CARD_WIDTH, CARD_HEIGHT));
        setMinimumSize(new Dimension(CARD_WIDTH, CARD_HEIGHT));

        URL logoUrl = findLogoUrl();
        JPanel cardPanel = createLogoCard();
        if (logoUrl == null) {
            cardPanel.add(new BrandBadge(), BorderLayout.CENTER);
            add(cardPanel, BorderLayout.CENTER);
            return;
        }

        ImageIcon logoIcon = new ImageIcon(logoUrl);
        Dimension logoSize = calculateLogoSize(logoIcon);
        Image scaledImage = logoIcon.getImage().getScaledInstance(
                logoSize.width,
                logoSize.height,
                Image.SCALE_SMOOTH
        );
        JLabel logoLabel = new JLabel(new ImageIcon(scaledImage), JLabel.CENTER);
        cardPanel.add(logoLabel, BorderLayout.CENTER);

        add(cardPanel, BorderLayout.CENTER);
    }

    private JPanel createLogoCard() {
        JPanel cardPanel = new JPanel(new BorderLayout());
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        return cardPanel;
    }

    private URL findLogoUrl() {
        for (String path : LOGO_PATHS) {
            URL logoUrl = getClass().getResource(path);
            if (logoUrl != null) {
                return logoUrl;
            }
        }
        return null;
    }

    private Dimension calculateLogoSize(ImageIcon logoIcon) {
        int originalWidth = logoIcon.getIconWidth();
        int originalHeight = logoIcon.getIconHeight();
        if (originalWidth <= 0 || originalHeight <= 0) {
            return new Dimension(MAX_LOGO_WIDTH, MAX_LOGO_HEIGHT);
        }

        double scale = Math.min(
                (double) MAX_LOGO_WIDTH / originalWidth,
                (double) MAX_LOGO_HEIGHT / originalHeight
        );
        int width = Math.max(1, (int) Math.round(originalWidth * scale));
        int height = Math.max(1, (int) Math.round(originalHeight * scale));
        return new Dimension(width, height);
    }
}

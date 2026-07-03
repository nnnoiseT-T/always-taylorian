package com.csc61204.ets.view;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/** Shared selectable card list behaviour for admin dashboards. */
public final class SelectableCardList {

    private SelectableCardList() {
    }

    public static void highlight(JPanel selectedCard, List<JPanel> allCards) {
        for (JPanel card : allCards) {
            UiTheme.applyCompactListCardStyle(card);
        }
        selectedCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.TAYLORS_RED, 2),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));
    }

    public static void wireSelection(JPanel card, Runnable onSelect, Component... clickableChildren) {
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        MouseAdapter handler = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                onSelect.run();
            }
        };
        card.addMouseListener(handler);
        for (Component child : clickableChildren) {
            child.addMouseListener(handler);
        }
    }
}

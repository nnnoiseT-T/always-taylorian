package com.csc61204.ets.view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

/** Admin form for creating and deleting lecturer accounts by domain. */
public class AdminLecturerManagementPanel extends JPanel {

    private JTextField lecturerNameField;
    private JTextField lecturerEmailField;
    private JPasswordField lecturerPasswordField;
    private JComboBox<String> lecturerDomainComboBox;
    private JButton backButton;
    private JButton addLecturerButton;

    public AdminLecturerManagementPanel() {
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);
        backButton = UiTheme.secondaryButton("Back to Admin Dashboard");
        add(UiLayout.pageHeader(
                "Lecturer Management",
                "Add a new lecturer account for a skill domain.",
                backButton
        ), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);
    }

    private JPanel createMainPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        JPanel formCard = new JPanel(new BorderLayout(8, 8));
        UiTheme.applyCompactCardStyle(formCard);
        JPanel form = new JPanel(new GridLayout(2, 2, 10, 8));
        form.setOpaque(false);
        lecturerNameField = new JTextField();
        lecturerEmailField = new JTextField();
        lecturerPasswordField = new JPasswordField();
        lecturerDomainComboBox = new JComboBox<>();
        form.add(UiLayout.labelledField("Lecturer Name", lecturerNameField, 30));
        form.add(UiLayout.labelledField("Account (Email)", lecturerEmailField, 30));
        form.add(UiLayout.labelledField("Password", lecturerPasswordField, 30));
        form.add(UiLayout.labelledField("Skill Domain", lecturerDomainComboBox, 30));
        addLecturerButton = UiTheme.primaryButton("Add Lecturer");
        addLecturerButton.setPreferredSize(new Dimension(120, 30));
        JPanel formActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        formActions.setOpaque(false);
        formActions.add(addLecturerButton);
        formCard.add(UiTheme.sectionLabel("Add Lecturer"), BorderLayout.NORTH);
        formCard.add(form, BorderLayout.CENTER);
        formCard.add(formActions, BorderLayout.SOUTH);

        wrapper.add(formCard, BorderLayout.NORTH);
        return wrapper;
    }

    public void setDomainOptions(List<String> domains) {
        lecturerDomainComboBox.removeAllItems();
        for (String domain : domains) {
            lecturerDomainComboBox.addItem(domain);
        }
    }

    public String getLecturerName() {
        return lecturerNameField.getText().trim();
    }

    public String getLecturerEmail() {
        return lecturerEmailField.getText().trim();
    }

    public String getLecturerPassword() {
        return new String(lecturerPasswordField.getPassword()).trim();
    }

    public String getSelectedLecturerDomain() {
        Object selected = lecturerDomainComboBox.getSelectedItem();
        return selected == null ? "" : selected.toString();
    }

    public void clearLecturerForm() {
        lecturerNameField.setText("");
        lecturerEmailField.setText("");
        lecturerPasswordField.setText("");
    }

    public JButton getBackButton() {
        return backButton;
    }

    public JButton getAddLecturerButton() {
        return addLecturerButton;
    }
}

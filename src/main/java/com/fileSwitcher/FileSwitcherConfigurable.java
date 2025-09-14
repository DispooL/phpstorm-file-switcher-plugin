package com.fileSwitcher;

import com.intellij.openapi.options.Configurable;
import com.intellij.openapi.options.ConfigurationException;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;

public class FileSwitcherConfigurable implements Configurable {
    
    private final Project project;
    private JPanel mainPanel;
    private JSpinner intervalSpinner;
    private JComboBox<String> timeUnitCombo;
    private JCheckBox autoStartCheckBox;
    
    public FileSwitcherConfigurable(Project project) {
        this.project = project;
    }
    
    @Nls(capitalization = Nls.Capitalization.Title)
    @Override
    public String getDisplayName() {
        return "File Switcher";
    }
    
    @Nullable
    @Override
    public JComponent createComponent() {
        mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Interval setting
        gbc.gridx = 0;
        gbc.gridy = 0;
        mainPanel.add(new JLabel("Switch interval:"), gbc);
        
        gbc.gridx = 1;
        SpinnerNumberModel model = new SpinnerNumberModel(5, 1, 999, 1);
        intervalSpinner = new JSpinner(model);
        intervalSpinner.setPreferredSize(new Dimension(80, intervalSpinner.getPreferredSize().height));
        mainPanel.add(intervalSpinner, gbc);
        
        gbc.gridx = 2;
        timeUnitCombo = new JComboBox<>(new String[]{"Seconds", "Minutes"});
        mainPanel.add(timeUnitCombo, gbc);
        
        // Auto-start setting
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 3;
        autoStartCheckBox = new JCheckBox("Auto-start on project open");
        mainPanel.add(autoStartCheckBox, gbc);
        
        // Instructions
        gbc.gridy = 2;
        gbc.gridwidth = 3;
        gbc.insets = new Insets(20, 5, 5, 5);
        JTextArea instructions = new JTextArea(
            "The File Switcher will automatically cycle through\n" +
            "all open editor tabs at the specified interval.\n\n" +
            "• Switches to the next tab every X seconds/minutes\n" +
            "• Loops back to the first tab after the last one\n" +
            "• Continues from current tab when started\n\n" +
            "Use Tools -> File Switcher to start/stop manually."
        );
        instructions.setEditable(false);
        instructions.setOpaque(false);
        instructions.setFont(UIManager.getFont("Label.font"));
        mainPanel.add(instructions, gbc);
        
        return mainPanel;
    }
    
    @Override
    public boolean isModified() {
        FileSwitcherSettings settings = FileSwitcherSettings.getInstance(project);
        String selectedUnit = timeUnitCombo.getSelectedItem().toString().toUpperCase();
        return settings.getSwitchInterval() != (Integer) intervalSpinner.getValue() ||
               !settings.getTimeUnit().equals(selectedUnit) ||
               settings.isAutoStartOnProjectOpen() != autoStartCheckBox.isSelected();
    }
    
    @Override
    public void apply() throws ConfigurationException {
        FileSwitcherSettings settings = FileSwitcherSettings.getInstance(project);
        settings.setSwitchInterval((Integer) intervalSpinner.getValue());
        
        String selectedUnit = timeUnitCombo.getSelectedItem().toString().toUpperCase();
        settings.setTimeUnit(selectedUnit);
        
        settings.setAutoStartOnProjectOpen(autoStartCheckBox.isSelected());
        
        // Update the service if it's running
        FileSwitcherService service = FileSwitcherService.getInstance(project);
        if (service.isRunning()) {
            service.updateInterval();
        }
    }
    
    @Override
    public void reset() {
        FileSwitcherSettings settings = FileSwitcherSettings.getInstance(project);
        intervalSpinner.setValue(settings.getSwitchInterval());
        
        String unit = settings.getTimeUnit();
        if ("SECONDS".equals(unit)) {
            timeUnitCombo.setSelectedItem("Seconds");
        } else {
            timeUnitCombo.setSelectedItem("Minutes");
        }
        
        autoStartCheckBox.setSelected(settings.isAutoStartOnProjectOpen());
    }
}
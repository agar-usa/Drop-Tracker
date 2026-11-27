// CoD Zombies Drop Tracker v1.2
// Simple GUI that allows the player to track their drops

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DropTracker extends JFrame {
    
    // Drop names; common to all maps in the videogame
    private static final String[] DROP_NAMES = {
        "Insta-Kill",
        "Nuke",
        "Max Ammo",
        "Double Points"
    };
    
    private JButton[] dropButtons;
    private Set<Integer> appearedDrops;
    private Color defaultButtonColor;
    private Color activatedButtonColor;
    
    // Special drops
    private JButton deathMachineButton;
    private JButton carpenterButton;
    private JButton fireSaleButton;
    private JCheckBox deathMachineSwitch;
    private JCheckBox carpenterSwitch;
    private JCheckBox fireSaleSwitch;
    private boolean deathMachineActivated = false;
    private boolean carpenterActivated = false;
    private boolean fireSaleActivated = false;
    private boolean deathMachineEnabled = false;
    private boolean carpenterEnabled = false;
    private boolean fireSaleEnabled = false;
    
    // Cycle tracking
    private List<String> currentCycleOrder;
    private List<String> cycleHistory;
    private JTextArea cycleHistoryArea;
    private JPanel historyPanel;
    private int cycleNumber = 1;
    private int dropsAppeared = 0;
    
    public DropTracker() {
        super("Call of Duty Zombies - Drop Tracker");
        
        appearedDrops = new HashSet<>();
        dropButtons = new JButton[DROP_NAMES.length];
        currentCycleOrder = new ArrayList<>();
        cycleHistory = new ArrayList<>();
        
        // Color scheme: Dark gray for not activated, Red for activated
        defaultButtonColor = new Color(60, 60, 60); // Dark gray
        activatedButtonColor = new Color(200, 50, 50); // Red
        
        initializeUI();
    }
    
    private void initializeUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setSize(900, 600);
        setLocationRelativeTo(null);
        
        // Main panel for the drop buttons (3 rows, 3 columns to fit 7 buttons)
        JPanel mainPanel = new JPanel(new GridLayout(3, 3, 10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Create buttons for each drop
        for (int i = 0; i < DROP_NAMES.length; i++) {
            final int index = i;
            JButton button = new JButton(DROP_NAMES[i]);
            button.setFont(new Font("Arial", Font.BOLD, 18));
            
            // Style the button
            button.setOpaque(true);
            button.setBorderPainted(false);
            button.setForeground(Color.WHITE);
            button.setBackground(defaultButtonColor);
            
            // Add hover effect
            button.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    if (button.getBackground() != activatedButtonColor) {
                        button.setBackground(new Color(80, 80, 80));
                    }
                }
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    if (button.getBackground() != activatedButtonColor) {
                        button.setBackground(defaultButtonColor);
                    }
                }
            });
            
            // Add click listener
            button.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    handleDropClick(index);
                }
            });
            
            dropButtons[i] = button;
            mainPanel.add(button);
        }
        
        // Add Death Machine button to main panel (toggleable, but only if enabled)
        deathMachineButton = createDropButton("Death Machine");
        deathMachineButton.setEnabled(false); // Disabled by default until switch is on
        deathMachineButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (deathMachineEnabled) {
                    deathMachineActivated = !deathMachineActivated;
                    if (deathMachineActivated) {
                        activateSpecialButton(deathMachineButton);
                        addToCycleOrder("Death Machine");
                        incrementDropsAppeared();
                    } else {
                        resetSpecialButton(deathMachineButton);
                        removeFromCycleOrder("Death Machine");
                        decrementDropsAppeared();
                    }
                    checkAndResetCycle();
                }
            }
        });
        mainPanel.add(deathMachineButton);
        
        // Add Fire Sale button to main panel (toggleable, but only if enabled)
        fireSaleButton = createDropButton("Fire Sale");
        fireSaleButton.setEnabled(false); // Disabled by default until switch is on
        fireSaleButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (fireSaleEnabled) {
                    fireSaleActivated = !fireSaleActivated;
                    if (fireSaleActivated) {
                        activateSpecialButton(fireSaleButton);
                        addToCycleOrder("Fire Sale");
                        incrementDropsAppeared();
                    } else {
                        resetSpecialButton(fireSaleButton);
                        removeFromCycleOrder("Fire Sale");
                        decrementDropsAppeared();
                    }
                    checkAndResetCycle();
                }
            }
        });
        mainPanel.add(fireSaleButton);
        
        // Add Carpenter button to main panel
        carpenterButton = createDropButton("Carpenter");
        carpenterButton.setEnabled(false); // Disabled by default until switch is on
        carpenterButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (carpenterEnabled) {
                    if (!carpenterActivated) {
                        // Activate
                        carpenterActivated = true;
                        activateSpecialButton(carpenterButton);
                        addToCycleOrder("Carpenter");
                        incrementDropsAppeared();
                    } else {
                        // Deactivate
                        carpenterActivated = false;
                        resetSpecialButton(carpenterButton);
                        removeFromCycleOrder("Carpenter");
                        decrementDropsAppeared();
                    }
                    checkAndResetCycle();
                }
            }
        });
        mainPanel.add(carpenterButton);
        
        // Add empty space for 9th position
        mainPanel.add(new JLabel());
        
        add(mainPanel, BorderLayout.CENTER);
        
        // Top panel for cycle availability switches
        JPanel switchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        switchPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));
        
        // Death Machine availability switch (one-way until Clear History)
        deathMachineSwitch = new JCheckBox("Death Machines");
        styleCheckBox(deathMachineSwitch);
        deathMachineSwitch.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!deathMachineSwitch.isSelected()) {
                    deathMachineSwitch.setSelected(true);
                    return;
                }
                deathMachineEnabled = true;
                deathMachineButton.setEnabled(true);
            }
        });
        switchPanel.add(deathMachineSwitch);
        
        // Fire Sale availability switch (one-way until Clear History)
        fireSaleSwitch = new JCheckBox("Fire Sales");
        styleCheckBox(fireSaleSwitch);
        fireSaleSwitch.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!fireSaleSwitch.isSelected()) {
                    fireSaleSwitch.setSelected(true);
                    return;
                }
                fireSaleEnabled = true;
                fireSaleButton.setEnabled(true);
            }
        });
        switchPanel.add(fireSaleSwitch);

        // Carpenter availability switch
        carpenterSwitch = new JCheckBox("Carpenters");
        styleCheckBox(carpenterSwitch);
        carpenterSwitch.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                carpenterEnabled = carpenterSwitch.isSelected();
                carpenterButton.setEnabled(carpenterEnabled);
                if (!carpenterEnabled) {
                    // Reset if disabled
                    carpenterActivated = false;
                    resetSpecialButton(carpenterButton);
                }
            }
        });
        switchPanel.add(carpenterSwitch);
        
        switchPanel.setOpaque(false);
        add(switchPanel, BorderLayout.NORTH);
        
        // Right panel for cycle history
        historyPanel = new JPanel(new BorderLayout());
        updateHistoryPanelTitle();
        historyPanel.setPreferredSize(new Dimension(500, 0));
        
        cycleHistoryArea = new JTextArea();
        cycleHistoryArea.setEditable(false);
        cycleHistoryArea.setFont(new Font("Arial", Font.PLAIN, 12));
        cycleHistoryArea.setForeground(Color.WHITE);
        cycleHistoryArea.setBackground(new Color(30, 30, 30));
        cycleHistoryArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JScrollPane scrollPane = new JScrollPane(cycleHistoryArea);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        
        // Export button (player chooses where to export to)
        JButton exportButton = new JButton("Export to File");
        exportButton.setFont(new Font("Arial", Font.BOLD, 12));
        exportButton.setPreferredSize(new Dimension(150, 30));
        exportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exportToFile();
            }
        });
        
        // Clear button (clears cycle history and toggled powerups)
        JButton clearButton = new JButton("Clear History");
        clearButton.setFont(new Font("Arial", Font.BOLD, 12));
        clearButton.setPreferredSize(new Dimension(150, 30));
        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                confirmAndClearHistory();
            }
        });
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false);
        buttonPanel.add(exportButton);
        buttonPanel.add(clearButton);
        
        historyPanel.add(scrollPane, BorderLayout.CENTER);
        historyPanel.add(buttonPanel, BorderLayout.SOUTH);
        historyPanel.setOpaque(false);
        add(historyPanel, BorderLayout.EAST);
        
        // Set frame background
        getContentPane().setBackground(new Color(40, 40, 40));
    }
    
    private JButton createDropButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 18));
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setForeground(Color.WHITE);
        button.setBackground(defaultButtonColor);
        
        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (button.getBackground() != activatedButtonColor && button.isEnabled()) {
                    button.setBackground(new Color(80, 80, 80));
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (button.getBackground() != activatedButtonColor && button.isEnabled()) {
                    button.setBackground(defaultButtonColor);
                }
            }
        });
        
        return button;
    }
    
    /* Unused locally for now; think I still need it for the two other methods
    private JButton createSpecialButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setPreferredSize(new Dimension(150, 50));
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setForeground(Color.WHITE);
        button.setBackground(defaultButtonColor);
        
        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (button.getBackground() != activatedButtonColor && button.isEnabled()) {
                    button.setBackground(new Color(80, 80, 80));
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (button.getBackground() != activatedButtonColor && button.isEnabled()) {
                    button.setBackground(defaultButtonColor);
                }
            }
        });
        
        return button;
    }
    */
    
    private void activateSpecialButton(JButton button) {
        button.setBackground(activatedButtonColor);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 100, 100), 3),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
    }
    
    private void resetSpecialButton(JButton button) {
        button.setBackground(defaultButtonColor);
        button.setBorder(null);
        button.setBorderPainted(false);
    }
    
    private void styleCheckBox(JCheckBox checkBox) {
        checkBox.setForeground(Color.WHITE);
        checkBox.setOpaque(false);
        checkBox.setFont(new Font("Arial", Font.PLAIN, 14));
    }
    
    private void handleDropClick(int index) {
        // If this drop hasn't appeared yet, mark it as appeared
        if (!appearedDrops.contains(index)) {
            appearedDrops.add(index);
            activateButton(index);
            addToCycleOrder(DROP_NAMES[index]);
            incrementDropsAppeared();
            
            // Check if all enabled drops have been activated
            checkAndResetCycle();
        } else {
            // If already appeared, deselect it
            appearedDrops.remove(index);
            resetButton(index);
            removeFromCycleOrder(DROP_NAMES[index]);
            decrementDropsAppeared();
        }
    }
    
    private void resetButton(int index) {
        JButton button = dropButtons[index];
        button.setBackground(defaultButtonColor);
        button.setBorder(null);
        button.setBorderPainted(false);
    }
    
    private void checkAndResetCycle() {
        // Check if all main drops have appeared
        boolean allMainDropsAppeared = (appearedDrops.size() == DROP_NAMES.length);
        
        // Check if all enabled special drops have been activated
        boolean allSpecialDropsActivated = true;
        
        if (deathMachineEnabled && !deathMachineActivated) {
            allSpecialDropsActivated = false;
        }
        if (fireSaleEnabled && !fireSaleActivated) {
            allSpecialDropsActivated = false;
        }
        if (carpenterEnabled && !carpenterActivated) {
            allSpecialDropsActivated = false;
        }
        
        // Only reset if ALL enabled drops (main + special) have been activated
        if (allMainDropsAppeared && allSpecialDropsActivated) {
            // Resets after a short delay to show all are activated
            Timer timer = new Timer(100, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    resetCycle();
                }
            });
            timer.setRepeats(false);
            timer.start();
        }
    }
    
    private void addToCycleOrder(String dropName) {
        if (!currentCycleOrder.contains(dropName)) {
            currentCycleOrder.add(dropName);
            updateCycleHistory();
        }
    }
    
    private void removeFromCycleOrder(String dropName) {
        currentCycleOrder.remove(dropName);
        updateCycleHistory();
    }
    
    private void updateCycleHistory() {
        // Update the display with current cycle order
        StringBuilder sb = new StringBuilder();
        for (String cycle : cycleHistory) {
            sb.append(cycle).append("\n");
        }
        if (!currentCycleOrder.isEmpty()) {
            sb.append(cycleNumber).append(". ");
            sb.append(String.join(", ", currentCycleOrder));
        }
        cycleHistoryArea.setText(sb.toString());
    }
    
    private void incrementDropsAppeared() {
        dropsAppeared++;
        updateHistoryPanelTitle();
    }
    
    private void decrementDropsAppeared() {
        if (dropsAppeared > 0) {
            dropsAppeared--;
            updateHistoryPanelTitle();
        }
    }
    
    private void updateHistoryPanelTitle() {
        String title = "Cycle History - Drops Appeared: " + dropsAppeared;
        historyPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            title,
            0, 0,
            new Font("Arial", Font.BOLD, 14),
            Color.WHITE
        ));
    }
    
    private void exportToFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Cycle History");
        fileChooser.setSelectedFile(new java.io.File("drop_tracker_history.txt"));
        
        int userSelection = fileChooser.showSaveDialog(this);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            java.io.File fileToSave = fileChooser.getSelectedFile();
            
            try (FileWriter writer = new FileWriter(fileToSave)) {
                writer.write("Call of Duty Zombies - Drop Tracker Export\n");
                writer.write("==========================================\n\n");
                writer.write("Total Drops Appeared: " + dropsAppeared + "\n\n");
                writer.write("Cycle History:\n");
                
                for (String cycle : cycleHistory) {
                    writer.write(cycle + "\n");
                }
                
                // Write current cycle if it exists
                if (!currentCycleOrder.isEmpty()) {
                    writer.write(cycleNumber + ". ");
                    writer.write(String.join(", ", currentCycleOrder));
                    writer.write(" (in progress)\n");
                }
                
                writer.flush();
                
                JOptionPane.showMessageDialog(this,
                    "Cycle history exported successfully to:\n" + fileToSave.getAbsolutePath(),
                    "Export Successful",
                    JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this,
                    "Error exporting file: " + e.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void confirmAndClearHistory() {
        int choice = JOptionPane.showConfirmDialog(
            this,
            "Clear all cycle history and reset gained powerups?\nThis cannot be undone.",
            "Confirm Clear",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (choice == JOptionPane.YES_OPTION) {
            clearHistoryAndPowerups();
        }
    }
    
    private void clearHistoryAndPowerups() {
        cycleHistory.clear();
        currentCycleOrder.clear();
        appearedDrops.clear();
        cycleNumber = 1;
        dropsAppeared = 0;
        
        for (JButton button : dropButtons) {
            button.setBackground(defaultButtonColor);
            button.setBorder(null);
            button.setBorderPainted(false);
        }
        
        deathMachineActivated = false;
        deathMachineEnabled = false;
        deathMachineSwitch.setSelected(false);
        deathMachineButton.setEnabled(false);
        resetSpecialButton(deathMachineButton);
        
        fireSaleActivated = false;
        fireSaleEnabled = false;
        fireSaleSwitch.setSelected(false);
        fireSaleButton.setEnabled(false);
        resetSpecialButton(fireSaleButton);
        
        carpenterActivated = false;
        carpenterEnabled = false;
        carpenterSwitch.setSelected(false);
        carpenterButton.setEnabled(false);
        resetSpecialButton(carpenterButton);
        
        updateCycleHistory();
        updateHistoryPanelTitle();
    }
    
    private void activateButton(int index) {
        JButton button = dropButtons[index];
        button.setBackground(activatedButtonColor);
        
        // Add a subtle glow effect using border
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 100, 100), 3),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
    }
    
    private void resetCycle() {
        // Save current cycle to history
        if (!currentCycleOrder.isEmpty()) {
            cycleHistory.add(cycleNumber + ". " + String.join(", ", currentCycleOrder));
            cycleNumber++;
        }
        
        // Clear current cycle
        currentCycleOrder.clear();
        appearedDrops.clear();
        
        // Reset all main drop buttons
        for (JButton button : dropButtons) {
            button.setBackground(defaultButtonColor);
            button.setBorder(null);
            button.setBorderPainted(false);
        }
        
        // Reset Death Machine if enabled
        if (deathMachineEnabled) {
            deathMachineActivated = false;
            resetSpecialButton(deathMachineButton);
        }
        
        // Reset Carpenter if enabled
        if (carpenterEnabled) {
            carpenterActivated = false;
            resetSpecialButton(carpenterButton);
            carpenterButton.setEnabled(true); // Re-enable for next cycle
        }
        
        // Reset Fire Sale if enabled
        if (fireSaleEnabled) {
            fireSaleActivated = false;
            resetSpecialButton(fireSaleButton);
        }
        
        updateCycleHistory();
    }
    
    public static void main(String[] args) {
        // Set system look and feel for better appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new DropTracker().setVisible(true);
            }
        });
    }
}
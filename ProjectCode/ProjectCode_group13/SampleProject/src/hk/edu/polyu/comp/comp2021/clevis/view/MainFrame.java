package hk.edu.polyu.comp.comp2021.clevis.view;

import hk.edu.polyu.comp.comp2021.clevis.model.Clevis;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.JScrollBar;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * The main application window (View). [BON1]
 * use java swing and awt to build the user gui
 *
 * This JFrame contains the DrawingPanel, the command input, and the status output.
 */
public class MainFrame extends JFrame {


    // Constants

    // Default width of the application window.
    private static final int DEFAULT_WIDTH = 800;

    // Default height of the application window.
    private static final int DEFAULT_HEIGHT = 600;

    // Default height of the bottom control panel.
    private static final int CONTROL_PANEL_HEIGHT = 150;

    // Width of the virtual drawing canvas.
    private static final int DRAWING_PANEL_WIDTH = 2000;

    // Height of the virtual drawing canvas.
    private static final int DRAWING_PANEL_HEIGHT = 2000;

    // Preferred width of the 'Execute' button.
    private static final int BUTTON_WIDTH = 100;

    // Preferred height of the 'Execute' button.
    private static final int BUTTON_HEIGHT = 25;

    // Font size for the status output area.
    private static final int FONT_SIZE = 12;

    // Resize weight for the bottom split pane.
    private static final double BOTTOM_PANE_RESIZE_WEIGHT = 0.0;


    // Fields


    private final Clevis clevis; //Reference to the main Clevis model.

    private final DrawingPanel drawingPanel;   //The panel where all shapes are drawn.


    private final JTextField commandInput; //The text field for user command input.


    private final JTextArea statusOutput; //The text area for displaying command results and errors.


    /**
     * Constructor for MainFrame.
     * @param clevis The Clevis model instance.
     */
    public MainFrame(Clevis clevis) {
        this.clevis = clevis ;

        // Frame setup

        setTitle("CLEVIS - Command Line Vector Graphics Software");
        setSize(DEFAULT_WIDTH, DEFAULT_HEIGHT);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // Handle closing manually
        setLocationRelativeTo(null); // Center on screen
        setLayout(new BorderLayout());

        // 1. Drawing Panel (Center)

        drawingPanel = new DrawingPanel(clevis);
        drawingPanel.setBackground(Color.WHITE);
        JScrollPane scrollPane = new JScrollPane(drawingPanel);
        drawingPanel.setPreferredSize(new Dimension(DRAWING_PANEL_WIDTH, DRAWING_PANEL_HEIGHT));
        add(scrollPane, BorderLayout.CENTER);

        // 2. Command Panel (South)

        JPanel commandPanel = new JPanel(new BorderLayout());
        commandPanel.add(new JLabel(" Command: "), BorderLayout.WEST);
        commandInput = new JTextField();
        commandPanel.add(commandInput, BorderLayout.CENTER);

        JButton executeButton = new JButton("Execute");
        executeButton.setPreferredSize(new Dimension(BUTTON_WIDTH, BUTTON_HEIGHT));
        commandPanel.add(executeButton, BorderLayout.EAST) ;

        // 3. Status Output (South of Command Panel)

        statusOutput = new JTextArea() ;
        statusOutput.setEditable(false);
        statusOutput.setWrapStyleWord(true);
        statusOutput.setLineWrap(true);
        statusOutput.setFont(new Font("Monospaced", Font.PLAIN, FONT_SIZE));
        JScrollPane outputScrollPane = new JScrollPane(statusOutput);

        // 4. Control Panel (Bottom)
        // Use JSplitPane to make output resizable
        JSplitPane bottomPane =  new JSplitPane(JSplitPane.VERTICAL_SPLIT, commandPanel, outputScrollPane);
        bottomPane.setResizeWeight(BOTTOM_PANE_RESIZE_WEIGHT); // Give all extra space to output
        bottomPane.setPreferredSize(new Dimension(DEFAULT_WIDTH, CONTROL_PANEL_HEIGHT));
        add(bottomPane, BorderLayout.SOUTH);

        // Add Listeners
        commandInput.addActionListener(e -> processCommand());
        executeButton.addActionListener(e -> processCommand());

        // Handle window closing
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                // Run "quit" command to ensure logger is closed
                processCommand("quit");
                dispose(); // Close the window
                System.exit(0); // Exit the application
            }
        });

        // Center the JScrollPane on the (0,0) origin after the frame is visible
        SwingUtilities.invokeLater(() -> {
            JScrollBar horizontal = scrollPane.getHorizontalScrollBar();
            JScrollBar vertical =  scrollPane.getVerticalScrollBar();

            // Center = (TotalSize - VisibleSize) / 2
            int hValue = (drawingPanel.getPreferredSize().width - horizontal.getVisibleAmount()) / 2;
            int vValue = (drawingPanel.getPreferredSize().height - vertical.getVisibleAmount()) / 2;
            horizontal.setValue(hValue);
            vertical.setValue(vValue);
            drawingPanel.repaint();
        });
    }

    /**
     * Processes the command from the input field.
     * Sends it to the Clevis model and updates the status and drawing.
     */
    private void processCommand() {
        String command = commandInput.getText().trim();
        if (command.isEmpty()) {
            return;
        }

        // Send command to model
        String result = clevis.processCommand(command);

        // Update view
        statusOutput.setText(result);
        drawingPanel.repaint(); // Redraw the panel
        commandInput.setText(""); // Clear input field
    }

    /**
     * Overloaded processCommand for handling internal commands like "quit".
     * @param command The command to process.
     */
    private void processCommand(String command) {
        clevis.processCommand(command);
    }
}


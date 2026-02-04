import javax.swing.*; // Import Swing UI components
import javax.swing.border.EmptyBorder; // Import border styling
import javax.swing.border.LineBorder;  // Import line border
import java.awt.*; // Import AWT graphics
import java.awt.event.*; // Import event listeners
import java.awt.geom.Arc2D; // Import Arc shape for drawing
import java.awt.geom.Point2D; // Import Point math
import java.util.List; // Import List

// Main class extending JFrame (The Window)
public class SimonGUI extends JFrame {

    // --- Instantiate Dependencies ---
    private final PatternModel model = new PatternModel(); // The Data
    private final GameJudge judge = new GameJudge(model);  // The Logic
    private final Leaderboard leaderboard = Leaderboard.load(); // The Scores
    private final SoundManager soundManager = new SoundManager(); // The Audio

    // --- Define UI Colors (Constants) ---
    private final Color BG_COLOR = new Color(40, 44, 52);       // Dark Slate Background
    private final Color TEXT_COLOR = new Color(220, 223, 228);  // Soft White Text
    private final Color ACCENT_COLOR = new Color(97, 175, 239); // Soft Blue Accent

    // --- Define UI Components ---
    private final GamePanel gamePanel; // Custom drawing panel for the circle
    private final JLabel infoLabel = new JLabel("SIMON SAYS"); // Status text
    private final JTextField nameField = new JTextField("Player 1", 10); // Name input
    private final JButton startButton = new JButton("START GAME"); // Start button
    private final JButton scoresButton = new JButton("Leaderboard"); // Score button

    // --- Define Game State Variables ---
    private int userIndex = 0; // Tracks which step user is currently clicking
    private boolean inputEnabled = false; // Locks input during computer sequence
    private SimonColor activeColor = null; // Which color is currently flashing

    // Constructor to set up the window
    public SimonGUI() {
        setTitle("Simon"); // Set window title
        setSize(550, 680); // Set window dimensions (width, height)
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Stop program on close
        setLayout(new BorderLayout()); // Use Border layout
        getContentPane().setBackground(BG_COLOR); // Set background color

        // Add listener to close sound system when window closes
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                soundManager.close(); // Clean up audio
            }
        });

        // --- 1. Top Panel Setup (Controls) ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15)); // Flow layout with gaps
        topPanel.setBackground(BG_COLOR); // Set panel background

        styleTextField(nameField); // Apply custom style to text field
        topPanel.add(createLabel("Name:")); // Add "Name:" label
        topPanel.add(nameField); // Add input field

        styleButton(startButton); // Apply custom style to button
        styleButton(scoresButton); // Apply custom style to button
        topPanel.add(startButton); // Add start button
        topPanel.add(scoresButton); // Add score button

        // --- 2. Center Panel Setup (The Game Circle) ---
        gamePanel = new GamePanel(); // Create instance of custom panel
        gamePanel.setBackground(BG_COLOR); // Set background

        // --- 3. Bottom Panel Setup (Status Text) ---
        JPanel bottomPanel = new JPanel(); // Create panel
        bottomPanel.setBackground(BG_COLOR); // Set background
        bottomPanel.setBorder(new EmptyBorder(10, 0, 30, 0)); // Add padding

        infoLabel.setFont(new Font("Segoe UI", Font.BOLD, 24)); // Set large font
        infoLabel.setForeground(TEXT_COLOR); // Set text color
        bottomPanel.add(infoLabel); // Add label to panel

        // --- Add Panels to Main Frame ---
        add(topPanel, BorderLayout.NORTH);   // Add top controls
        add(gamePanel, BorderLayout.CENTER); // Add game circle
        add(bottomPanel, BorderLayout.SOUTH);// Add status text

        // --- Add Button Logic ---
        startButton.addActionListener(e -> startGame()); // Link Start button
        scoresButton.addActionListener(e -> showLeaderboard()); // Link Score button
    }

    // Helper to style buttons consistently
    private void styleButton(JButton btn) {
        btn.setBackground(BG_COLOR.brighter()); // Slightly lighter background
        btn.setForeground(TEXT_COLOR); // White text
        btn.setFocusPainted(false); // Remove focus border
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12)); // Set font
        btn.setBorder(new LineBorder(ACCENT_COLOR, 1, true)); // Add blue border
        btn.setPreferredSize(new Dimension(110, 30)); // Set size
    }

    // Helper to style text fields
    private void styleTextField(JTextField tf) {
        tf.setBackground(BG_COLOR.darker()); // Darker background
        tf.setForeground(TEXT_COLOR); // White text
        tf.setCaretColor(TEXT_COLOR); // White cursor
        tf.setBorder(new LineBorder(Color.GRAY, 1)); // Gray border
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14)); // Font
    }

    // Helper to create styled labels
    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text); // Create label
        lbl.setForeground(TEXT_COLOR); // Set color
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14)); // Set font
        return lbl; // Return it
    }

    // --- Game Logic Methods ---

    // Method called when Start is clicked
    private void startGame() {
        if (nameField.getText().trim().isEmpty()) { // Check if name is empty
            infoLabel.setText("Enter name!"); // Warn user
            return; // Stop execution
        }

        model.reset(); // Clear previous game data
        nameField.setEnabled(false); // Lock name input
        startButton.setEnabled(false); // Disable start button
        infoLabel.setText("Watch..."); // Update status
        playNextRound(); // Begin round 1
    }

    // Method to handle a new round
    private void playNextRound() {
        userIndex = 0; // Reset user progress for this round
        inputEnabled = false; // Lock user input
        judge.startNewRound(); // Generate next color in model

        // Run sequence display on a background thread
        new Thread(() -> {
            try {
                Thread.sleep(800); // Wait a bit before starting
                // Loop through every color in the current sequence
                for (SimonColor sc : model.getSequence()) {
                    flashColor(sc); // Flash the color (visual + audio)
                    Thread.sleep(150); // Small gap between notes
                }
                // Once done, update UI on the Main Thread
                SwingUtilities.invokeLater(() -> {
                    infoLabel.setText("YOUR TURN"); // Tell user to play
                    inputEnabled = true; // Unlock input
                });
            } catch (InterruptedException e) {} // Ignore interruptions
        }).start(); // Start the thread
    }

    // Method to briefly light up a specific color
    private void flashColor(SimonColor sc) throws InterruptedException {
        activeColor = sc; // Set the active color state
        gamePanel.repaint(); // Request a redraw (to show bright color)

        // Play sound (blocks thread for 300ms)
        soundManager.playTone(sc.midiNote, 300);

        activeColor = null; // Reset to no active color
        gamePanel.repaint(); // Request a redraw (to show dark color)
    }

    // Method called when user clicks a color slice
    private void handleColorClick(SimonColor sc) {
        if (!inputEnabled || sc == null) return; // If locked or invalid, ignore

        // Visual flash in background thread (so it doesn't freeze UI)
        new Thread(() -> {
            try { flashColor(sc); } catch (InterruptedException e) {}
        }).start();

        // Check with Judge if this click is correct
        if (judge.validateStep(userIndex, sc)) {
            userIndex++; // Increment user progress

            // Check if user finished the whole sequence
            if (userIndex == model.size()) {
                inputEnabled = false; // Lock input
                infoLabel.setText("Great! Score: " + model.getCurrentScore()); // Update score
                playNextRound(); // Start next level
            }
        } else {
            gameOver(); // If wrong, end game
        }
    }

    // Method called on failure
    private void gameOver() {
        inputEnabled = false; // Lock input
        int score = model.getCurrentScore(); // Get final score
        leaderboard.addScore(nameField.getText(), score); // Save to leaderboard
        infoLabel.setText("GAME OVER (Score: " + score + ")"); // Update text

        // Play error sound
        new Thread(soundManager::playErrorSound).start();

        // Show popup
        JOptionPane.showMessageDialog(this,
                "Nice try, " + nameField.getText() + "!\nFinal Score: " + score,
                "Game Over", JOptionPane.INFORMATION_MESSAGE);

        nameField.setEnabled(true); // Unlock name field
        startButton.setEnabled(true); // Unlock start button
    }

    // Method to show leaderboard popup
    private void showLeaderboard() {
        StringBuilder sb = new StringBuilder(); // String builder for text
        List<Leaderboard.ScoreEntry> tops = leaderboard.getTopScores(); // Get list

        if(tops.isEmpty()) sb.append("No scores yet!"); // Handle empty
        else {
            // Loop through scores
            for (int i = 0; i < tops.size(); i++) {
                // Format: "1. Bob - 5"
                sb.append(String.format("%d. %s - %d\n", i+1, tops.get(i).name, tops.get(i).score));
            }
        }
        // Show message dialog
        JOptionPane.showMessageDialog(this, sb.toString(), "Leaderboard", JOptionPane.PLAIN_MESSAGE);
    }

    // --- Inner Class: The Custom Drawing Panel ---
    private class GamePanel extends JPanel {
        // Constructor
        public GamePanel() {
            // Add mouse listener to handle clicks
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    handleMouseClick(e.getX(), e.getY()); // Pass coords to handler
                }
            });
        }

        // Logic to determine which pie slice was clicked
        private void handleMouseClick(int x, int y) {
            int w = getWidth(); // Panel width
            int h = getHeight(); // Panel height
            int diameter = (int) (Math.min(w, h) * 0.85); // Circle diameter
            int centerX = w / 2; // Center X
            int centerY = h / 2; // Center Y
            double outerRadius = diameter / 2.0; // Radius
            double innerRadius = outerRadius * 0.35; // Hole radius

            // Calculate distance from click to center
            double dist = Point2D.distance(x, y, centerX, centerY);

            // If outside circle or inside hole, ignore
            if (dist > outerRadius || dist < innerRadius) return;

            // Calculate angle of click relative to center
            double angleRad = Math.atan2(centerY - y, x - centerX);
            double angleDeg = Math.toDegrees(angleRad); // Convert to degrees
            if (angleDeg < 0) angleDeg += 360; // Normalize negative angles

            // Determine color based on angle
            SimonColor clicked = null;
            if (angleDeg >= 0 && angleDeg < 90) clicked = SimonColor.RED;
            else if (angleDeg >= 90 && angleDeg < 180) clicked = SimonColor.GREEN;
            else if (angleDeg >= 180 && angleDeg < 270) clicked = SimonColor.YELLOW;
            else if (angleDeg >= 270 && angleDeg < 360) clicked = SimonColor.BLUE;

            handleColorClick(clicked); // Trigger game logic
        }

        // The Painting Method (Draws the graphics)
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g); // Clear screen
            Graphics2D g2 = (Graphics2D) g; // Cast to Graphics2D
            // Enable Anti-aliasing for smooth edges
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth(); // Width
            int h = getHeight(); // Height
            int diameter = (int) (Math.min(w, h) * 0.85); // Calculate size
            int x = (w - diameter) / 2; // Calc top-left X
            int y = (h - diameter) / 2; // Calc top-left Y

            // Loop through all 4 colors to draw their slices
            for (SimonColor sc : SimonColor.values()) {
                // If this color is "active", use bright color, else use dark
                g2.setColor( (activeColor == sc) ? sc.bright : sc.dark );
                // Draw Arc (Pie Slice)
                // "88" degrees instead of 90 creates the gaps between slices
                g2.fill(new Arc2D.Double(x, y, diameter, diameter, sc.startAngle + 1, 88, Arc2D.PIE));
            }

            // Draw the inner "Hole" to make it a donut shape
            int innerDiameter = (int)(diameter * 0.35); // Calc inner size
            int ix = (w - innerDiameter) / 2; // Inner X
            int iy = (h - innerDiameter) / 2; // Inner Y

            g2.setColor(BG_COLOR); // Use background color to "erase" center
            g2.fillOval(ix, iy, innerDiameter, innerDiameter); // Draw hole

            // Draw a faint decorative ring around the hole
            g2.setColor(BG_COLOR.brighter()); // Light gray
            g2.setStroke(new BasicStroke(2)); // Line thickness
            g2.drawOval(ix, iy, innerDiameter, innerDiameter); // Draw ring
        }
    }

    // Main Entry Point
    public static void main(String[] args) {
        // Optional system properties for better text rendering on some OSs
        System.setProperty("awt.useSystemAAFontSettings","on");
        System.setProperty("swing.aatext", "true");

        // Start the UI on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new SimonGUI().setVisible(true));
    }
}
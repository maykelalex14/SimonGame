import java.awt.Color; // Import Color class for UI painting
import java.util.Random; // Import Random for generating sequences

// Enum defining the four fixed colors used in the game
public enum SimonColor {

    // Define GREEN: Bright shade, Dark shade, 90 degrees (Top), MIDI Note 76 (E5)
    GREEN(new Color(100, 255, 140), new Color(34, 139, 34), 90, 76),

    // Define RED: Bright shade, Dark shade, 0 degrees (Right), MIDI Note 69 (A4)
    RED(new Color(255, 100, 110), new Color(178, 34, 34), 0, 69),

    // Define BLUE: Bright shade, Dark shade, 270 degrees (Bottom), MIDI Note 52 (E3)
    BLUE(new Color(100, 180, 255), new Color(25, 25, 112), 270, 52),

    // Define YELLOW: Bright shade, Dark shade, 180 degrees (Left), MIDI Note 61 (C#4)
    YELLOW(new Color(255, 240, 100), new Color(218, 165, 32), 180, 61);

    public final Color bright; // Variable to hold the "lit up" color
    public final Color dark;   // Variable to hold the "idle" color
    public final int startAngle; // Variable for the starting angle of the arc
    public final int midiNote;   // Variable for the musical note pitch
    private static final Random RNG = new Random(); // Static random generator shared by all

    // Constructor to initialize the enum constants
    SimonColor(Color bright, Color dark, int startAngle, int midiNote) {
        this.bright = bright; // Assign the bright color
        this.dark = dark;     // Assign the dark color
        this.startAngle = startAngle; // Assign the geometry angle
        this.midiNote = midiNote;     // Assign the sound note
    }

    // Static method to pick a random color from the list
    public static SimonColor getRandomColor() {
        SimonColor[] allColors = values(); // Get an array of all enum values
        int randomIndex = RNG.nextInt(allColors.length); // Pick a random index
        return allColors[randomIndex]; // Return the color at that index
    }
}
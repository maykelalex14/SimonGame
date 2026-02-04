import java.util.ArrayList; // Import ArrayList for dynamic lists
import java.util.List;      // Import List interface

public class PatternModel {
    // A private list to store the sequence of colors generated so far
    private final List<SimonColor> sequence = new ArrayList<>();

    // Method to add one new random color to the sequence
    public void addToSequence() {
        sequence.add(SimonColor.getRandomColor()); // Add a random color to list
    }

    // Method to return a copy of the sequence (prevents external modification)
    public List<SimonColor> getSequence() {
        return new ArrayList<>(sequence); // Create and return a new list copy
    }

    // Method to get a specific color at a specific step index
    public SimonColor getColorAt(int index) {
        return sequence.get(index); // Return the color at the requested index
    }

    // Method to get the total size of the current sequence
    public int size() {
        return sequence.size(); // Return list size
    }

    // Method to calculate the user's score
    public int getCurrentScore() {
        // Score is total size minus 1 (since the current round isn't finished yet)
        // We use Math.max to ensure we never return a negative number
        return Math.max(0, sequence.size() - 1);
    }

    // Method to wipe the game state for a restart
    public void reset() {
        sequence.clear(); // Remove all items from the list
    }
}
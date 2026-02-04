import java.io.*; // Import IO classes for file saving
import java.util.*; // Import utility classes like List and ArrayList

// Class must implement Serializable to be saved to a file
public class Leaderboard implements Serializable {
    // Version ID for serialization compatibility
    private static final long serialVersionUID = 1L;

    // List to store score entries
    private final List<ScoreEntry> scores = new ArrayList<>();

    // Constant for the filename
    private static final String FILE_NAME = "leaderboard.dat";

    // Method to add a new score
    public void addScore(String name, int score) {
        // Create a new entry and add it to the list
        scores.add(new ScoreEntry(name, score));

        // Sort the list: compare score 2 vs score 1 (Descending order)
        scores.sort((s1, s2) -> Integer.compare(s2.score, s1.score));

        // If we have more than 10 scores, remove the lowest one
        if (scores.size() > 10) {
            scores.remove(scores.size() - 1);
        }

        // Save the updated list to the disk
        save();
    }

    // Method to retrieve the list of scores
    public List<ScoreEntry> getTopScores() {
        return new ArrayList<>(scores); // Return a copy
    }

    // Private method to save to file
    private void save() {
        // Try-with-resources to automatically close the stream
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(scores); // Write the list object to file
        } catch (IOException e) {
            System.err.println("Error saving: " + e.getMessage()); // Log error
        }
    }

    // Static method to load the leaderboard from file
    @SuppressWarnings("unchecked") // Suppress warning about list casting
    public static Leaderboard load() {
        File f = new File(FILE_NAME); // Create file reference
        if (f.exists()) { // Check if file exists
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
                Leaderboard lb = new Leaderboard(); // Create new instance
                // Read object and cast it to List<ScoreEntry>
                lb.scores.addAll((List<ScoreEntry>) ois.readObject());
                return lb; // Return loaded data
            } catch (Exception e) {
                return new Leaderboard(); // On error, return empty leaderboard
            }
        }
        return new Leaderboard(); // Return empty if no file exists
    }

    // Inner class defining what a "Score" looks like
    public static class ScoreEntry implements Serializable {
        String name; // Player name
        int score;   // Player score

        // Constructor
        public ScoreEntry(String name, int score) {
            this.name = name;
            this.score = score;
        }
    }
}
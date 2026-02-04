public class GameJudge {
    // Reference to the data model containing the true sequence
    private final PatternModel model;

    // Constructor receiving the model dependency
    public GameJudge(PatternModel model) {
        this.model = model; // Store the model reference
    }

    // Method to validate a single click from the user
    public boolean validateStep(int stepIndex, SimonColor inputColor) {
        // Rule 1: Check if the index is out of bounds (too high or negative)
        if (stepIndex >= model.size() || stepIndex < 0) {
            return false; // Return false (invalid)
        }

        // Rule 2: Get the correct color expected at this step
        SimonColor expected = model.getColorAt(stepIndex);

        // Rule 3: Check if input matches expected
        return inputColor == expected; // Return true if they match, false otherwise
    }

    // Method to trigger the start of a new round
    public void startNewRound() {
        model.addToSequence(); // Tell model to grow the pattern by one
    }
}
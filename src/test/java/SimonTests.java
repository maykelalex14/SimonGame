import org.junit.jupiter.api.BeforeEach; // Import setup annotation
import org.junit.jupiter.api.Test; // Import test annotation
import java.io.File; // Import File class
import java.util.List; // Import List
import static org.junit.jupiter.api.Assertions.*; // Import assertions

public class SimonTests {

    private PatternModel model; // Reference to model
    private GameJudge judge;    // Reference to judge
    private Leaderboard leaderboard; // Reference to leaderboard

    // Method runs before every single test
    @BeforeEach
    void setUp() {
        model = new PatternModel(); // Reset model
        judge = new GameJudge(model); // Reset judge
        leaderboard = new Leaderboard(); // Reset leaderboard

        // Delete the test file to ensure a clean state for leaderboard tests
        new File("leaderboard.dat").delete();
    }


    // 2 UNIT TESTS (Testing isolated logic)

    // Unit Test 1: Verify PatternModel calculates score correctly (Isolation)
    @Test
    void unitTest_ScoreCalculation() {
        // Initially size is 0, score should be 0
        assertEquals(0, model.getCurrentScore(), "Score should start at 0");

        // Add 3 items to the internal sequence
        model.addToSequence();
        model.addToSequence();
        model.addToSequence();

        // Size is 3. In this game logic, score = size - 1 (completed rounds)
        // So score should be 2.
        assertEquals(2, model.getCurrentScore(), "Score should be size - 1");
    }

    // Unit Test 2: Verify Leaderboard sorts entries correctly (Isolation)
    @Test
    void unitTest_LeaderboardSorting() {
        leaderboard.addScore("Alice", 10); // Add score 10
        leaderboard.addScore("Bob", 20);   // Add score 20
        leaderboard.addScore("Charlie", 5); // Add score 5

        List<Leaderboard.ScoreEntry> scores = leaderboard.getTopScores(); // Get list

        // Verify the list is sorted Descending (Highest first)
        assertEquals("Bob", scores.get(0).name, "Bob should be first (20)");
        assertEquals("Alice", scores.get(1).name, "Alice should be second (10)");
        assertEquals("Charlie", scores.get(2).name, "Charlie should be third (5)");
    }

    // 2 INTEGRATION TESTS (Testing class interactions)

    // Integration Test 1: Verify GameJudge validates data from PatternModel
    @Test
    void integrationTest_JudgeValidatesModel() {
        // 1. Action: Start a new round (Judge tells Model to grow)
        judge.startNewRound();

        // 2. Setup: Retrieve the actual color generated inside the Model
        SimonColor correctColor = model.getColorAt(0);

        // 3. Assertion: Judge should confirm this color is correct
        assertTrue(judge.validateStep(0, correctColor), "Judge should approve the correct color from Model");

        // 4. Assertion: Judge should reject a wrong color
        SimonColor wrongColor = (correctColor == SimonColor.RED) ? SimonColor.BLUE : SimonColor.RED;
        assertFalse(judge.validateStep(0, wrongColor), "Judge should reject the wrong color");
    }

    // Integration Test 2: Verify Reset Flow impacts both Judge and Model
    @Test
    void integrationTest_ResetFlow() {
        // 1. Action: Play a few rounds
        judge.startNewRound();
        judge.startNewRound();
        assertEquals(2, model.size()); // Verify Model grew

        // 2. Action: Reset the Model
        model.reset();

        // 3. Assertion: Verify Model is empty
        assertEquals(0, model.size(), "Model should be empty after reset");

        // 4. Assertion: Verify Judge handles the empty Model correctly (Validation should fail safely)
        assertFalse(judge.validateStep(0, SimonColor.RED), "Judge should not validate anything if Model is empty");
    }
}
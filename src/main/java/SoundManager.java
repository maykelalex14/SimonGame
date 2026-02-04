import javax.sound.midi.*; // Import all MIDI sound classes

public class SoundManager {
    private Synthesizer synthesizer; // The object that generates sound
    private MidiChannel channel;     // The specific audio channel (instrument)

    // Constructor to set up audio
    public SoundManager() {
        try {
            // Get the default synthesizer from the OS
            synthesizer = MidiSystem.getSynthesizer();
            synthesizer.open(); // Open the audio line

            // Get available channels (instruments)
            MidiChannel[] channels = synthesizer.getChannels();
            // Assign channel 0 (usually a Piano sound) to our variable
            channel = channels[0];

        } catch (MidiUnavailableException e) {
            // Print error if sound card is busy or missing
            System.err.println("Audio not available: " + e.getMessage());
        }
    }

    // Method to play a specific note for a specific time duration
    public void playTone(int midiNote, int durationMs) {
        if (channel == null) return; // If audio failed to load, do nothing

        try {
            // Note On: Start playing the note (velocity 100 = loud)
            channel.noteOn(midiNote, 100);

            // Pause the thread to let the note ring
            Thread.sleep(durationMs);

            // Note Off: Stop playing the note
            channel.noteOff(midiNote);

        } catch (InterruptedException e) {
            // If interrupted, ensure sound stops immediately
            channel.noteOff(midiNote);
        }
    }

    // Method to play a specific "Error" sound
    public void playErrorSound() {
        if (channel == null) return; // Safety check

        // Play a low pitch (40) to indicate failure
        channel.noteOn(40, 100);

        try {
            Thread.sleep(500); // Let it ring for half a second
        } catch (Exception e) {} // Ignore thread interruptions

        channel.noteOff(40); // Stop the sound
    }

    // Method to clean up resources when closing the app
    public void close() {
        // Check if synthesizer exists and is open
        if (synthesizer != null && synthesizer.isOpen()) {
            synthesizer.close(); // Close the hardware connection
        }
    }
}
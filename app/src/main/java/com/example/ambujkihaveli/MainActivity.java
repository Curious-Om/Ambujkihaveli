package com.example.ambujkihaveli;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

/**
 * MainActivity.java - The main (and only) Activity for the game.
 *
 * This class handles ALL user interface logic:
 *   - Displaying story text with a typewriter animation
 *   - Showing choice buttons dynamically
 *   - Managing inventory display popup
 *   - Sound and vibration toggle
 *   - Restart game functionality
 *
 * ARCHITECTURE:
 *   MainActivity acts as the VIEW layer.
 *   StoryManager acts as the CONTROLLER/MODEL layer (game logic).
 *   SoundManager handles audio/haptic effects.
 *
 * The flow is simple:
 *   1. Display current scene's text (typewriter effect)
 *   2. After text completes, show choice buttons
 *   3. Player taps a choice → StoryManager processes it
 *   4. New scene is loaded → repeat from step 1
 */
public class MainActivity extends AppCompatActivity {

    // --- Core game components ---
    private StoryManager storyManager;  // Manages story flow and branching
    private SoundManager soundManager;  // Manages sound and vibration

    // --- UI elements ---
    private TextView storyText;          // The main story text display
    private ScrollView storyScrollView;  // Scrollable container for story text
    private LinearLayout choicesContainer; // Container for choice buttons
    private Button inventoryButton;      // Shows inventory count
    private Button soundButton;          // Toggles sound on/off

    // --- Typewriter effect ---
    private Handler typewriterHandler;   // Handler for posting delayed characters
    private String fullText = "";        // The complete text to display
    private int charIndex = 0;           // Current position in the typewriter animation
    private boolean isTyping = false;    // Whether typewriter animation is active
    private static final int TYPE_DELAY = 18; // Milliseconds between each character

    // --- UI styling constants ---
    private static final String COLOR_BG = "#0A0A0A";         // Main background
    private static final String COLOR_SURFACE = "#111111";    // Surface elements
    private static final String COLOR_BLOOD = "#CC0000";      // Title/accent
    private static final String COLOR_TEXT = "#CCCCCC";       // Story text
    private static final String COLOR_DIM = "#888888";        // Dim text
    private static final String COLOR_CHOICE_BG = "#1A0000";  // Choice button bg
    private static final String COLOR_CHOICE_TEXT = "#DDDDDD";// Choice button text
    private static final String COLOR_BORDER = "#330000";     // Border/divider
    private static final String COLOR_ITEM = "#FFD700";       // Item found text (gold)
    private static final String COLOR_ENDING = "#FF3333";     // Ending title

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Enable edge-to-edge display (modern immersive look)
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Handle system bar insets (notch, navigation bar, etc.)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize core components
        storyManager = new StoryManager();
        soundManager = new SoundManager(this);
        typewriterHandler = new Handler(Looper.getMainLooper());

        // Find all UI elements by their ID
        initializeViews();

        // Set up button click listeners
        setupButtons();

        // Display the first scene of the game
        displayCurrentScene();
    }

    /**
     * Find and store references to all UI elements.
     */
    private void initializeViews() {
        storyText = findViewById(R.id.storyText);
        storyScrollView = findViewById(R.id.storyScrollView);
        choicesContainer = findViewById(R.id.choicesContainer);
        inventoryButton = findViewById(R.id.inventoryButton);
        soundButton = findViewById(R.id.soundButton);
    }

    /**
     * Set up click listeners for the inventory and sound buttons.
     */
    private void setupButtons() {
        // Inventory button: shows a dialog with the player's items
        inventoryButton.setOnClickListener(v -> showInventoryDialog());

        // Sound toggle button: turns ambient sound on/off
        soundButton.setOnClickListener(v -> {
            boolean enabled = soundManager.toggleSound();
            soundButton.setText(enabled ? "\uD83D\uDD0A" : "\uD83D\uDD07"); // 🔊 or 🔇
        });

        // Tap on story text to skip typewriter animation
        storyText.setOnClickListener(v -> {
            if (isTyping) {
                skipTypewriter();
            }
        });
    }

    // ==================== SCENE DISPLAY ====================

    /**
     * Display the current scene from StoryManager.
     *
     * This is the MAIN DISPLAY METHOD. It:
     * 1. Gets the current scene
     * 2. Processes any new items the player receives
     * 3. Builds the display text (story + item notifications)
     * 4. Starts the typewriter animation
     * 5. Triggers vibration if the scene is a jump scare
     * 6. After animation completes, shows either choices or the restart button
     */
    private void displayCurrentScene() {
        Scene scene = storyManager.getCurrentScene();
        if (scene == null) return;

        // Clear previous choice buttons
        choicesContainer.removeAllViews();

        // Process items from this scene (only given on first visit)
        List<String> newItems = storyManager.giveCurrentSceneItems();

        // Build the complete display text
        StringBuilder displayText = new StringBuilder();

        // If this is an ending, show the ending title first
        if (scene.isEnding()) {
            displayText.append("━━━━━━━━━━━━━━━━━━━━\n");
            displayText.append("       ").append(scene.getEndingTitle().toUpperCase()).append("\n");
            displayText.append("━━━━━━━━━━━━━━━━━━━━\n\n");
        }

        // Add the main story text
        displayText.append(scene.getText());

        // Add item notifications
        if (!newItems.isEmpty()) {
            displayText.append("\n\n");
            for (String item : newItems) {
                displayText.append("📦 Found: ").append(item).append("\n");
            }
        }

        // Update inventory button text
        updateInventoryButton();

        // Trigger vibration for jump scare scenes
        if (scene.shouldVibrate()) {
            soundManager.triggerJumpScare();
        }

        // Start the typewriter animation
        startTypewriter(displayText.toString(), () -> {
            // Callback: runs AFTER typewriter animation completes
            if (scene.isEnding()) {
                showRestartButton();
            } else {
                showChoiceButtons(scene);
            }
        });
    }

    /**
     * Show choice buttons for the current scene.
     * Buttons are added dynamically to the choices container.
     * Each button fades in with a slight delay for a polished effect.
     */
    private void showChoiceButtons(Scene scene) {
        choicesContainer.removeAllViews();
        List<Choice> choices = scene.getChoices();

        for (int i = 0; i < choices.size(); i++) {
            final int choiceIndex = i;
            Choice choice = choices.get(i);

            // Create a styled button for this choice
            Button button = createChoiceButton(choice.getText());

            // Set click listener: process the choice and display the next scene
            button.setOnClickListener(v -> {
                // Disable all buttons to prevent double-tap
                disableAllChoiceButtons();

                // Process the choice through StoryManager
                storyManager.makeChoice(choiceIndex);

                // Display the new scene
                displayCurrentScene();
            });

            // Add button to the container
            choicesContainer.addView(button);

            // Fade-in animation with a staggered delay
            button.setAlpha(0f);
            button.animate()
                    .alpha(1f)
                    .setStartDelay(i * 120L)  // Each button appears 120ms after the last
                    .setDuration(300)
                    .start();
        }
    }

    /**
     * Show a restart button after reaching an ending.
     */
    private void showRestartButton() {
        choicesContainer.removeAllViews();

        Button restartBtn = createChoiceButton("\uD83D\uDD04  RESTART GAME");  // 🔄
        restartBtn.setOnClickListener(v -> {
            storyManager.restart();
            updateInventoryButton();
            displayCurrentScene();
        });

        choicesContainer.addView(restartBtn);

        // Fade in
        restartBtn.setAlpha(0f);
        restartBtn.animate().alpha(1f).setDuration(500).start();
    }

    /**
     * Creates a styled choice button matching the horror theme.
     *
     * @param text The button text
     * @return A styled Button ready to be added to the layout
     */
    private Button createChoiceButton(String text) {
        Button button = new Button(this);

        // Layout: full width, wrap height, with margins
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        int marginPx = dpToPx(4);
        params.setMargins(0, marginPx, 0, marginPx);
        button.setLayoutParams(params);

        // Text styling
        button.setText(text);
        button.setTextColor(Color.parseColor(COLOR_CHOICE_TEXT));
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        button.setTypeface(Typeface.SERIF);
        button.setAllCaps(false);  // Don't auto-capitalize
        button.setPadding(dpToPx(16), dpToPx(14), dpToPx(16), dpToPx(14));
        button.setTextAlignment(View.TEXT_ALIGNMENT_TEXT_START); // Left-align text

        // Background: dark rounded rectangle with subtle border
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.RECTANGLE);
        shape.setCornerRadius(dpToPx(8));
        shape.setColor(Color.parseColor(COLOR_CHOICE_BG));
        shape.setStroke(dpToPx(1), Color.parseColor(COLOR_BORDER));
        button.setBackground(shape);

        // Remove Material Design elevation/shadow
        button.setStateListAnimator(null);

        return button;
    }

    /**
     * Disable all choice buttons (prevents double-tap during scene transition).
     */
    private void disableAllChoiceButtons() {
        for (int i = 0; i < choicesContainer.getChildCount(); i++) {
            choicesContainer.getChildAt(i).setEnabled(false);
        }
    }

    // ==================== TYPEWRITER EFFECT ====================

    /**
     * Start the typewriter text animation.
     *
     * HOW IT WORKS:
     * 1. Store the full text and reset the character index to 0
     * 2. Use a Handler to post a Runnable that adds one character at a time
     * 3. Each character is added with a small delay (TYPE_DELAY ms)
     * 4. When all characters are displayed, run the onComplete callback
     *
     * The player can tap the text area to skip to the end instantly.
     *
     * @param text       The full text to display character by character
     * @param onComplete Callback to run when animation finishes
     */
    private Runnable typewriterRunnable;
    private Runnable onTypewriterComplete;

    private void startTypewriter(String text, Runnable onComplete) {
        // Stop any existing animation
        if (typewriterRunnable != null) {
            typewriterHandler.removeCallbacks(typewriterRunnable);
        }

        // Store the target text and callback
        fullText = text;
        charIndex = 0;
        isTyping = true;
        onTypewriterComplete = onComplete;

        // Clear the text view and scroll to top
        storyText.setText("");
        storyScrollView.scrollTo(0, 0);

        // Create the repeating runnable
        typewriterRunnable = new Runnable() {
            @Override
            public void run() {
                if (charIndex < fullText.length()) {
                    // Add the next character
                    storyText.setText(fullText.substring(0, charIndex + 1));
                    charIndex++;

                    // Auto-scroll to bottom as text grows
                    storyScrollView.post(() ->
                            storyScrollView.fullScroll(View.FOCUS_DOWN));

                    // Schedule the next character
                    typewriterHandler.postDelayed(this, TYPE_DELAY);
                } else {
                    // Animation complete
                    isTyping = false;
                    if (onTypewriterComplete != null) {
                        onTypewriterComplete.run();
                    }
                }
            }
        };

        // Start the animation
        typewriterHandler.post(typewriterRunnable);
    }

    /**
     * Skip the typewriter animation and show all text immediately.
     * Called when the player taps the text area.
     */
    private void skipTypewriter() {
        if (!isTyping) return;

        // Stop the animation
        typewriterHandler.removeCallbacks(typewriterRunnable);
        isTyping = false;

        // Show the full text instantly
        storyText.setText(fullText);

        // Scroll to bottom
        storyScrollView.post(() ->
                storyScrollView.fullScroll(View.FOCUS_DOWN));

        // Run the completion callback (show buttons)
        if (onTypewriterComplete != null) {
            onTypewriterComplete.run();
        }
    }

    // ==================== INVENTORY ====================

    /**
     * Update the inventory button text to show the item count.
     */
    private void updateInventoryButton() {
        int count = storyManager.getInventory().getItemCount();
        inventoryButton.setText("\uD83C\uDF92 " + count); // 🎒 + count
    }

    /**
     * Show a popup dialog listing all items in the player's inventory.
     */
    private void showInventoryDialog() {
        String inventoryText = storyManager.getInventory().getInventoryDisplay();

        // Create a dark-themed AlertDialog
        AlertDialog dialog = new AlertDialog.Builder(this, R.style.HorrorDialogTheme)
                .setTitle("\uD83C\uDF92  Inventory")  // 🎒
                .setMessage(inventoryText)
                .setPositiveButton("Close", null)
                .create();

        dialog.show();

        // Style the dialog text
        TextView messageView = dialog.findViewById(android.R.id.message);
        if (messageView != null) {
            messageView.setTextColor(Color.parseColor(COLOR_TEXT));
            messageView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            messageView.setLineSpacing(0, 1.4f);
        }
    }

    // ==================== UTILITY ====================

    /**
     * Convert dp (density-independent pixels) to actual pixels.
     * This ensures UI elements look consistent across different screen densities.
     */
    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return (int) (dp * density + 0.5f);
    }

    // ==================== LIFECYCLE ====================

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Release sound resources to prevent memory leaks
        if (soundManager != null) {
            soundManager.release();
        }
        // Stop any pending typewriter animations
        if (typewriterHandler != null && typewriterRunnable != null) {
            typewriterHandler.removeCallbacks(typewriterRunnable);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Stop sound when app goes to background
        if (soundManager != null && soundManager.isSoundEnabled()) {
            soundManager.toggleSound(); // Turn off
            soundButton.setText("\uD83D\uDD07"); // 🔇
        }
    }
}
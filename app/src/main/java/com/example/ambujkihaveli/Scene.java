package com.example.ambujkihaveli;

import java.util.ArrayList;
import java.util.List;

/**
 * Scene.java - Represents a single scene/room/moment in the story.
 *
 * A scene is the fundamental building block of the game. Each scene has:
 *   - A unique ID (used to link scenes together)
 *   - Story text (what the player reads)
 *   - A list of choices (what the player can do next)
 *   - Optional items to give the player
 *   - Optional special effects (vibration for jump scares)
 *   - Optional ending flag (marks this scene as a game ending)
 *
 * Uses a BUILDER PATTERN for easy scene construction:
 *   new Scene("library", "You enter the dusty library...")
 *       .addChoice("Read the journal", "read_journal")
 *       .addChoice("Search the shelf", "search_shelf")
 *       .giveItem("Rusty Key")
 *       .setVibration(true);
 */
public class Scene {

    // Unique identifier for this scene (e.g., "entrance_hall", "library")
    private String id;

    // The story text displayed to the player
    private String text;

    // List of choices available in this scene
    private List<Choice> choices;

    // Items the player receives when entering this scene
    private List<String> itemsToGive;

    // Whether to trigger vibration (for jump scare moments)
    private boolean triggerVibration;

    // Whether this scene is a game ending
    private boolean isEnding;

    // Title shown when reaching this ending (e.g., "ESCAPED!", "TRAPPED FOREVER")
    private String endingTitle;

    /**
     * Creates a new scene.
     *
     * @param id   Unique identifier for this scene
     * @param text The story text displayed to the player
     */
    public Scene(String id, String text) {
        this.id = id;
        this.text = text;
        this.choices = new ArrayList<>();
        this.itemsToGive = new ArrayList<>();
        this.triggerVibration = false;
        this.isEnding = false;
        this.endingTitle = "";
    }

    // ==================== BUILDER METHODS ====================
    // These return 'this' so you can chain them: scene.addChoice(...).giveItem(...)

    /**
     * Add a simple choice to this scene.
     */
    public Scene addChoice(String text, String nextSceneId) {
        this.choices.add(new Choice(text, nextSceneId));
        return this;
    }

    /**
     * Add a conditional choice that requires an inventory item.
     * If the player has the item → success scene.
     * If not → fail scene.
     */
    public Scene addConditionalChoice(String text, String nextSceneId,
                                       String requiredItem, String failSceneId) {
        this.choices.add(new Choice(text, nextSceneId, requiredItem, failSceneId));
        return this;
    }

    /**
     * Mark that the player receives an item when entering this scene.
     */
    public Scene giveItem(String item) {
        this.itemsToGive.add(item);
        return this;
    }

    /**
     * Enable vibration effect for this scene (jump scare).
     */
    public Scene setVibration(boolean vibrate) {
        this.triggerVibration = vibrate;
        return this;
    }

    /**
     * Mark this scene as a game ending with a title.
     */
    public Scene setEnding(String title) {
        this.isEnding = true;
        this.endingTitle = title;
        return this;
    }

    // ==================== GETTERS ====================

    public String getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public List<Choice> getChoices() {
        return choices;
    }

    public List<String> getItemsToGive() {
        return itemsToGive;
    }

    public boolean shouldVibrate() {
        return triggerVibration;
    }

    public boolean isEnding() {
        return isEnding;
    }

    public String getEndingTitle() {
        return endingTitle;
    }
}

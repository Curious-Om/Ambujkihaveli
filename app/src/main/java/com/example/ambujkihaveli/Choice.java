package com.example.ambujkihaveli;

/**
 * Choice.java - Represents a single choice/option the player can make.
 *
 * Each choice has:
 *   - Display text (shown on the button)
 *   - Target scene ID (where this choice leads)
 *   - Optional item requirement (player must have this item)
 *   - Optional fail scene (where to go if item requirement is not met)
 *
 * USAGE EXAMPLE:
 *   new Choice("Open the door", "next_room")                           // Simple choice
 *   new Choice("Unlock the chest", "treasure", "Rusty Key", "locked")  // Needs an item
 */
public class Choice {

    // The text displayed on the choice button
    private String text;

    // The scene ID to go to when this choice is selected
    private String nextSceneId;

    // Optional: Item name required to select this choice successfully
    private String requiredItem;

    // Optional: Scene to go to if the player does NOT have the required item
    private String failSceneId;

    /**
     * Creates a simple choice with no item requirement.
     *
     * @param text        Button text shown to the player
     * @param nextSceneId ID of the scene this choice leads to
     */
    public Choice(String text, String nextSceneId) {
        this.text = text;
        this.nextSceneId = nextSceneId;
        this.requiredItem = null;
        this.failSceneId = null;
    }

    /**
     * Creates a conditional choice that requires a specific inventory item.
     * If the player has the item → goes to nextSceneId.
     * If the player does NOT have the item → goes to failSceneId.
     *
     * @param text         Button text shown to the player
     * @param nextSceneId  Scene if player HAS the required item
     * @param requiredItem Name of the required inventory item
     * @param failSceneId  Scene if player DOES NOT have the item
     */
    public Choice(String text, String nextSceneId, String requiredItem, String failSceneId) {
        this.text = text;
        this.nextSceneId = nextSceneId;
        this.requiredItem = requiredItem;
        this.failSceneId = failSceneId;
    }

    // ==================== GETTERS ====================

    public String getText() {
        return text;
    }

    public String getNextSceneId() {
        return nextSceneId;
    }

    public String getRequiredItem() {
        return requiredItem;
    }

    public String getFailSceneId() {
        return failSceneId;
    }

    /**
     * Check if this choice requires an inventory item.
     *
     * @return true if an item is required, false otherwise
     */
    public boolean hasItemRequirement() {
        return requiredItem != null && !requiredItem.isEmpty();
    }
}

package com.example.ambujkihaveli;

import java.util.ArrayList;
import java.util.List;

/**
 * Inventory.java - Manages the player's collected items.
 *
 * The inventory tracks items the player finds during exploration
 * (keys, notes, clues, etc.). It's used by StoryManager to determine
 * whether certain choices are available.
 *
 * DESIGN: Uses a simple ArrayList for storage. Items are identified
 * by their display name (e.g., "Rusty Key", "Newspaper Clipping").
 */
public class Inventory {

    // List of items the player currently holds
    private List<String> items;

    public Inventory() {
        items = new ArrayList<>();
    }

    /**
     * Add an item to the inventory.
     * Duplicates are prevented — each item can only be held once.
     *
     * @param item The item name to add
     * @return true if newly added, false if already possessed
     */
    public boolean addItem(String item) {
        if (!items.contains(item)) {
            items.add(item);
            return true; // New item added successfully
        }
        return false; // Player already has this item
    }

    /**
     * Check if the player has a specific item.
     *
     * @param item The item name to check
     * @return true if the player has the item
     */
    public boolean hasItem(String item) {
        return items.contains(item);
    }

    /**
     * Remove an item from the inventory (e.g., after using a key).
     *
     * @param item The item name to remove
     */
    public void removeItem(String item) {
        items.remove(item);
    }

    /**
     * Get all items as a formatted string for display in the inventory popup.
     *
     * @return A bullet-pointed list of items, or "Empty" if no items
     */
    public String getInventoryDisplay() {
        if (items.isEmpty()) {
            return "Your bag is empty.\n\nExplore the haveli to find useful items.";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            // Add an appropriate emoji icon based on the item
            String icon = getItemIcon(items.get(i));
            sb.append(icon).append("  ").append(items.get(i));
            if (i < items.size() - 1) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }

    /**
     * Get the number of items in the inventory.
     */
    public int getItemCount() {
        return items.size();
    }

    /**
     * Clear all items (used when restarting the game).
     */
    public void clear() {
        items.clear();
    }

    /**
     * Returns an emoji icon based on the item type.
     * This is purely for visual decoration in the UI.
     */
    private String getItemIcon(String item) {
        String lower = item.toLowerCase();
        if (lower.contains("key")) return "\uD83D\uDD11";       // 🔑
        if (lower.contains("note") || lower.contains("letter")
                || lower.contains("diary") || lower.contains("map")
                || lower.contains("clipping")) return "\uD83D\uDCDC"; // 📜
        if (lower.contains("matchbox") || lower.contains("candle")
                || lower.contains("torch")) return "\uD83D\uDD25";    // 🔥
        return "\uD83D\uDCE6"; // 📦 default
    }
}

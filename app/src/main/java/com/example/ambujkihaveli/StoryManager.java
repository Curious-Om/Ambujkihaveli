package com.example.ambujkihaveli;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * StoryManager.java - The heart of the game engine.
 *
 * This class manages the entire story flow:
 *   - Stores all scenes in a HashMap (scene ID → Scene object)
 *   - Tracks the current scene
 *   - Manages the player's inventory
 *   - Handles branching logic (including conditional item-based choices)
 *   - Supports game restart
 *
 * STORY STRUCTURE:
 *   The haveli is divided into areas, each containing multiple scenes:
 *     1. ENTRANCE — Where the player starts and gets trapped
 *     2. CORRIDOR — Central hub connecting all areas
 *     3. LIBRARY — Find clues about Ambuj and a rusty key
 *     4. KITCHEN — Newspaper clippings and trapdoor to cellar
 *     5. PRAYER ROOM — Fresh offerings, victim's note, secret passage
 *     6. UPPER FLOOR — Bedroom, encounters with Ambuj
 *     7. AMBUJ ENCOUNTERS — Dialogue scenes with the killer
 *     8. TERRACE — Moonlit confrontation zone
 *     9. CELLAR & TUNNEL — Underground escape route
 *    10. SECRET PASSAGE — Hidden ancient chamber
 *    11. GARDEN — Final escape point
 *    12. ENDINGS — Multiple endings based on player choices
 *
 * BRANCHING SYSTEM:
 *   Each Scene has a list of Choices. Each Choice points to a next scene ID.
 *   Some choices are CONDITIONAL — they require an inventory item.
 *   If the player has the item → go to the success scene.
 *   If the player doesn't → go to the fail scene.
 *
 *   Example flow:
 *     "Open the trapdoor" → requires "Rusty Key"
 *       Has key → cellar_entrance (success!)
 *       No key → trapdoor_locked (need to find key first)
 *
 * ENDINGS (5 total):
 *   1. "Escaped!" — Found a way out through cellar tunnel or garden
 *   2. "Trapped Forever" — Failed to find the right keys/paths
 *   3. "An Unexpected Love" — Fell in love with Ambuj (the quirky ending)
 *   4. "Confrontation" — Faced Ambuj and resolved the conflict
 *   5. "The Truth Beneath" — Discovered the haveli's ancient secret
 *   6. "The Dark Choice" — Made a morally dark decision
 */
public class StoryManager {

    // HashMap storing all scenes: key = scene ID, value = Scene object
    private HashMap<String, Scene> scenes;

    // The scene the player is currently viewing
    private Scene currentScene;

    // The player's inventory
    private Inventory inventory;

    // Tracks which scenes have already given their items
    // (prevents getting duplicate items on revisit)
    private Set<String> itemsAlreadyGiven;

    /**
     * Creates a new StoryManager and initializes the complete story.
     */
    public StoryManager() {
        scenes = new HashMap<>();
        inventory = new Inventory();
        itemsAlreadyGiven = new HashSet<>();
        initializeStory();
        currentScene = scenes.get("intro");
    }

    // ==================== PUBLIC API ====================

    /**
     * Get the current scene.
     */
    public Scene getCurrentScene() {
        return currentScene;
    }

    /**
     * Get the player's inventory.
     */
    public Inventory getInventory() {
        return inventory;
    }

    /**
     * Process the player's choice and advance the story.
     *
     * This is THE core method of the branching system:
     * 1. Get the selected choice from the current scene
     * 2. If the choice has an item requirement, check the inventory
     * 3. Navigate to the appropriate next scene
     * 4. Give any items from the new scene (first visit only)
     *
     * @param choiceIndex The index of the choice (0-based)
     * @return The new current scene, or null if something went wrong
     */
    public Scene makeChoice(int choiceIndex) {
        // Safety check
        if (currentScene == null || choiceIndex < 0
                || choiceIndex >= currentScene.getChoices().size()) {
            return currentScene;
        }

        // Get the selected choice
        Choice choice = currentScene.getChoices().get(choiceIndex);

        // Determine the next scene ID based on item requirements
        String nextId;
        if (choice.hasItemRequirement()) {
            // This choice requires a specific item
            if (inventory.hasItem(choice.getRequiredItem())) {
                nextId = choice.getNextSceneId(); // Player has the item → success
            } else {
                nextId = choice.getFailSceneId(); // Player lacks the item → fail
            }
        } else {
            // No item requirement — go directly to the next scene
            nextId = choice.getNextSceneId();
        }

        // Navigate to the next scene
        currentScene = scenes.get(nextId);

        return currentScene;
    }

    /**
     * Give items from the current scene to the player.
     * Only gives items on the FIRST visit to a scene.
     *
     * @return List of newly added item names (empty if nothing new)
     */
    public List<String> giveCurrentSceneItems() {
        List<String> newItems = new ArrayList<>();
        if (currentScene == null) return newItems;

        // Only give items once per scene
        if (!itemsAlreadyGiven.contains(currentScene.getId())) {
            itemsAlreadyGiven.add(currentScene.getId());
            for (String item : currentScene.getItemsToGive()) {
                if (inventory.addItem(item)) {
                    newItems.add(item);
                }
            }
        }
        return newItems;
    }

    /**
     * Restart the game from the beginning.
     * Clears inventory and resets to the intro scene.
     */
    public void restart() {
        inventory.clear();
        itemsAlreadyGiven.clear();
        currentScene = scenes.get("intro");
    }

    // ==================== PRIVATE HELPERS ====================

    /**
     * Shorthand to create a new Scene and add it to the scenes map.
     */
    private Scene scene(String id, String text) {
        Scene s = new Scene(id, text);
        scenes.put(id, s);
        return s;
    }

    // ==================== STORY INITIALIZATION ====================

    /**
     * Initializes ALL scenes in the game.
     *
     * This is a large method by design — it contains the entire story script.
     * Each scene is created with its text, choices, items, and effects.
     *
     * The scenes are organized by area/section for readability.
     */
    private void initializeStory() {

        // ============================================================
        //  SECTION 1: INTRO & ENTRANCE
        //  The player arrives at the haveli and gets trapped.
        // ============================================================

        scene("intro",
            "The year is 2024. You are a freelance journalist investigating " +
            "a series of disappearances in rural Rajasthan. Every trail leads " +
            "to one place — the abandoned Verma Haveli.\n\n" +
            "You arrive at dusk. The haveli looms before you — a massive " +
            "crumbling mansion silhouetted against a blood-red sky. Carved " +
            "stone pillars frame a heavy wooden door, slightly ajar.\n\n" +
            "The locals warned you: \"Woh haveli khooni hai. Mat jao.\" " +
            "(That mansion is cursed. Don't go.)\n\n" +
            "But you didn't come this far to turn back.")
            .addChoice("Push the door open and enter", "entrance_hall")
            .addChoice("Examine the outside first", "examine_outside");

        scene("examine_outside",
            "You walk around the perimeter. The walls are thick, ancient stone " +
            "covered in creeping vines. Every window is barred with rusted iron " +
            "grilles. The back of the haveli faces a walled garden — but the " +
            "garden gate is locked with a heavy brass padlock.\n\n" +
            "There's only one way in: the front door.\n\n" +
            "An owl hoots from the crumbling watchtower above. Somewhere inside, " +
            "you think you see the flicker of a flame.")
            .addChoice("Enter through the front door", "entrance_hall");

        scene("entrance_hall",
            "You step inside. The entrance hall is vast — marble floors covered " +
            "in decades of dust, a grand staircase leading upward into darkness, " +
            "and a faded portrait of the Verma family hanging crooked on the wall.\n\n" +
            "The air is thick with the smell of damp stone and something " +
            "faintly sweet — like old incense... or decay.\n\n" +
            "SLAM!\n\n" +
            "The door crashes shut behind you. You spin around and push — it " +
            "won't budge. Heavy iron chains rattle on the other side.\n\n" +
            "Someone has locked you in.")
            .setVibration(true)
            .addChoice("Search the entrance hall", "explore_entrance")
            .addChoice("Walk toward the dark corridor ahead", "corridor")
            .addChoice("Bang on the door and scream for help", "scream_help");

        scene("explore_entrance",
            "You examine the entrance hall carefully. Behind the crooked portrait, " +
            "you find deep scratch marks gouged into the stone wall — as if " +
            "someone clawed desperately to get out.\n\n" +
            "Under a broken side table, your foot kicks something. You kneel " +
            "down and find a box of matchsticks, still half-full. They look " +
            "relatively recent.\n\n" +
            "The welcome mat near the door has stiff, dark stains.")
            .giveItem("Matchbox")
            .addChoice("Examine the dark stains", "examine_stains")
            .addChoice("Head into the corridor", "corridor");

        scene("examine_stains",
            "You kneel beside the stains. Dry. Dark reddish-brown. Unmistakable.\n\n" +
            "Blood. Old blood.\n\n" +
            "And there are drag marks — smeared streaks leading from the entrance " +
            "toward the corridor, as if someone... or something... was pulled deeper " +
            "into the haveli.\n\n" +
            "Your stomach turns. Every instinct says run. But the door is locked, " +
            "and the only way forward is... forward.")
            .addChoice("Follow the drag marks into the corridor", "corridor")
            .addChoice("Sit down and think", "wait_entrance");

        scene("wait_entrance",
            "You sit against the cold wall, trying to steady your breathing.\n\n" +
            "Then you hear it.\n\n" +
            "A soft humming. A lullaby, ancient and melancholic, drifting from " +
            "somewhere deep within the haveli. The melody is hauntingly beautiful " +
            "— and deeply, deeply wrong.\n\n" +
            "Someone is in here with you.")
            .addChoice("Follow the humming sound", "corridor")
            .addChoice("Stay absolutely still", "wait_entrance_2");

        scene("wait_entrance_2",
            "You press yourself against the wall, holding your breath.\n\n" +
            "The humming stops.\n\n" +
            "Silence.\n\n" +
            "Then — footsteps. Slow, deliberate footsteps on marble. " +
            "Coming closer.\n\n" +
            "Closer.\n\n" +
            "You scramble to your feet and dash blindly into the corridor. " +
            "You have no choice anymore.")
            .setVibration(true)
            .addChoice("Continue into the corridor", "corridor");

        scene("scream_help",
            "\"HELLO? CAN ANYONE HEAR ME?\"\n\n" +
            "Your voice echoes through the empty halls, bouncing off stone and " +
            "fading into silence.\n\n" +
            "For a moment — nothing.\n\n" +
            "Then, from somewhere behind you, barely a whisper:\n\n" +
            "\"...hello?\"\n\n" +
            "You spin around. Nobody. The entrance hall is empty. But the air " +
            "feels heavier now, and there's a smell — sweet, like fresh " +
            "marigold flowers mixed with something metallic.")
            .setVibration(true)
            .addChoice("Whisper back: \"Who's there?\"", "whisper_back")
            .addChoice("Run into the corridor", "corridor")
            .addChoice("Search the entrance hall", "explore_entrance");

        scene("whisper_back",
            "\"Who's there?\" you whisper.\n\n" +
            "Silence stretches like a held breath.\n\n" +
            "Then, so close you feel warm breath on the back of your neck:\n\n" +
            "\"Welcome home.\"\n\n" +
            "You stumble forward with a strangled cry, heart hammering, " +
            "and sprint into the dark corridor without looking back.")
            .setVibration(true)
            .addChoice("Keep running into the corridor", "corridor");

        // ============================================================
        //  SECTION 2: THE CORRIDOR (Central Hub)
        //  The corridor connects to the Library, Kitchen, and Prayer Room.
        // ============================================================

        scene("corridor",
            "The grand corridor stretches before you, lit only by thin slivers " +
            "of moonlight through cracked stained-glass windows. Shadows pool " +
            "in every corner.\n\n" +
            "Three passages branch off:\n\n" +
            "To the LEFT — a heavy door with \"पुस्तकालय\" (Library) carved " +
            "into weathered wood.\n\n" +
            "To the RIGHT — a passage reeking of rust and old spices. The " +
            "kitchen, perhaps.\n\n" +
            "STRAIGHT AHEAD — a dimly glowing room. You hear the faint " +
            "tinkling of brass bells.\n\n" +
            "At the end of the corridor, a wooden staircase leads UP to the " +
            "upper floor.")
            .addChoice("Enter the Library", "library")
            .addChoice("Go to the Kitchen", "kitchen")
            .addChoice("Follow the bells — Prayer Room", "prayer_room")
            .addChoice("Go upstairs to the Upper Floor", "upper_floor");

        // ============================================================
        //  SECTION 3: THE LIBRARY
        //  Clues about Ambuj. The Rusty Key is hidden here.
        // ============================================================

        scene("library",
            "The library is vast and suffocating. Floor-to-ceiling bookshelves " +
            "sag under the weight of rotting books. A thick layer of dust covers " +
            "everything — except one bookshelf near the corner, where fresh " +
            "fingerprints are clearly visible in the dust.\n\n" +
            "On a reading desk in the center, an old leather-bound journal " +
            "lies open, its pages yellowed but the handwriting sharp and recent.")
            .addChoice("Read the journal", "read_journal")
            .addChoice("Examine the disturbed bookshelf", "search_shelf")
            .addChoice("Go back to the corridor", "corridor");

        scene("read_journal",
            "The journal belongs to someone named Ambuj. The handwriting is " +
            "elegant, almost artistic. The last entry reads:\n\n" +
            "\"April 14th.\n" +
            "They think I'm gone. They think the haveli is empty. Fools.\n\n" +
            "I've been here all along. Watching. Waiting.\n\n" +
            "Every visitor, every curious soul who pushes open that door — " +
            "they all stay. They all become part of my collection.\n\n" +
            "The haveli feeds. And I feed the haveli.\n\n" +
            "Someone new will come soon. I can feel it.\"\n\n" +
            "The page is dated... three days ago.\n\n" +
            "Your hands tremble as you set the journal down.")
            .addChoice("Search the bookshelf with fingerprints", "search_shelf")
            .addChoice("Leave the library — NOW", "corridor");

        scene("search_shelf",
            "You approach the disturbed bookshelf. Several books have been " +
            "pulled forward and pushed back — someone accessed something hidden " +
            "behind them recently.\n\n" +
            "You move the books aside. Behind them, your fingers close around " +
            "cold metal — a heavy, rusty iron key. There's also a folded " +
            "piece of paper.\n\n" +
            "You unfold it: a crude hand-drawn map of the haveli. A dotted " +
            "line leads from the kitchen to a trapdoor, then underground " +
            "through a tunnel to the outside.\n\n" +
            "Someone drew an escape route.")
            .giveItem("Rusty Key")
            .giveItem("Cellar Map")
            .addChoice("Head to the Kitchen immediately", "kitchen")
            .addChoice("Visit the Prayer Room first", "prayer_room")
            .addChoice("Return to the corridor", "corridor");

        // ============================================================
        //  SECTION 4: THE KITCHEN
        //  Newspaper clippings and the trapdoor to the cellar.
        // ============================================================

        scene("kitchen",
            "The kitchen is large and decrepit. Massive stone stoves line one " +
            "wall, blackened by centuries of cooking fires. Copper pots hang " +
            "from iron hooks on the ceiling.\n\n" +
            "Among the hanging utensils, you notice something else — ropes. " +
            "Several ropes tied in loops, swaying gently in a draft that you " +
            "cannot feel. Your blood chills.\n\n" +
            "In the center of the stone floor, partially hidden under a " +
            "moth-eaten rug, a large wooden trapdoor is set into the ground. " +
            "A heavy iron padlock holds it shut.")
            .addChoice("Search the kitchen for clues", "search_kitchen")
            .addConditionalChoice("Open the trapdoor", "cellar_entrance",
                    "Rusty Key", "trapdoor_locked")
            .addChoice("Go back to the corridor", "corridor");

        scene("search_kitchen",
            "Among the rusted utensils and crumbling shelves, you find a " +
            "newspaper clipping tucked behind a jar of dried spices. It's " +
            "from a local paper, dated six months ago:\n\n" +
            "\"SERIAL KILLER AMBUJ VERMA — STILL AT LARGE\n" +
            "Police continue search for Ambuj Verma (28), suspected in the " +
            "disappearance of at least 7 people. Last traced to the vicinity " +
            "of the old Verma family haveli in Rajasthan. The haveli has been " +
            "abandoned since 2015. Local villagers report strange lights and " +
            "sounds from the property at night.\"\n\n" +
            "Seven people. And the haveli isn't abandoned at all.")
            .giveItem("Newspaper Clipping")
            .addConditionalChoice("Open the trapdoor", "cellar_entrance",
                    "Rusty Key", "trapdoor_locked")
            .addChoice("Go to the Prayer Room", "prayer_room")
            .addChoice("Go back to the corridor", "corridor");

        scene("trapdoor_locked",
            "You pull at the trapdoor, but the iron padlock holds firm. " +
            "The lock is old but solid — you'd need a key to open it.\n\n" +
            "The cellar map from the library showed this trapdoor as the " +
            "entrance to an underground tunnel... your possible escape route.\n\n" +
            "You need to find a key.")
            .addChoice("Search the kitchen for clues", "search_kitchen")
            .addChoice("Go look for a key elsewhere", "corridor");

        // ============================================================
        //  SECTION 5: THE PRAYER ROOM (Puja Room)
        //  Fresh offerings. Victim's note. The secret passage entrance.
        // ============================================================

        scene("prayer_room",
            "Small brass bells hang from the doorframe, tinkling softly as " +
            "you enter. The prayer room is dimly lit by a single brass oil " +
            "lamp that flickers on a stone altar.\n\n" +
            "On the altar sits a stone idol of a deity, garlanded with " +
            "fresh marigold flowers. FRESH. Bright orange petals, not yet " +
            "wilted.\n\n" +
            "Incense still smoulders in a brass holder, curling thin blue " +
            "smoke toward the ceiling.\n\n" +
            "Someone performed puja here. Today.")
            .addChoice("Examine the offerings on the altar", "examine_altar")
            .addChoice("Look behind the idol", "behind_idol")
            .addChoice("Leave quickly — this feels wrong", "corridor");

        scene("examine_altar",
            "Among the ritual items on the altar — sindoor, kumkum, rice, " +
            "flowers — you find a small folded note, crumpled and stained " +
            "with what might be tears. It's written in shaky Hindi:\n\n" +
            "\"Whoever reads this — you are not the first.\n\n" +
            "He watches from the walls. He knows the haveli like his own body.\n\n" +
            "The only way out is DOWN. Through the darkness beneath the " +
            "kitchen.\n\n" +
            "There is also a garden door at the back. It needs the brass " +
            "key from HIS room upstairs.\n\n" +
            "Whatever you do — don't go to the terrace at night. He waits " +
            "there.\n\n" +
            "I wasn't fast enough. Maybe you will be.\n\n" +
            "— S.\"\n\n" +
            "The note was written by a previous victim.")
            .giveItem("Victim's Note")
            .addChoice("Find 'his room' — go upstairs", "upper_floor")
            .addChoice("Go to the kitchen for the cellar", "kitchen")
            .addChoice("Look behind the idol", "behind_idol");

        scene("behind_idol",
            "You peer behind the heavy stone idol. There's a gap in the " +
            "wall — narrow, but unmistakable. A crack that's been widened, " +
            "just enough for a person to squeeze through.\n\n" +
            "Cool, ancient air flows from the opening, carrying the scent " +
            "of earth and something older. Much older.\n\n" +
            "This passage isn't part of the haveli's original design. It " +
            "leads somewhere beneath... or beyond.")
            .addChoice("Move the idol and crawl through", "move_idol")
            .addChoice("Not yet — explore more first", "corridor");

        scene("move_idol",
            "You push the stone idol with all your strength. It scrapes " +
            "across the altar with a grinding screech that echoes through " +
            "the haveli.\n\n" +
            "Behind it — a hole in the wall, just large enough to crawl " +
            "through on hands and knees. Darkness gapes beyond, absolute " +
            "and cold.\n\n" +
            "This could be a way out... or a trap.\n\n" +
            "From somewhere upstairs, you hear movement. The scraping sound " +
            "didn't go unnoticed.")
            .addChoice("Crawl into the secret passage", "secret_passage")
            .addChoice("Not yet — someone heard you", "corridor");

        // ============================================================
        //  SECTION 6: UPPER FLOOR & BEDROOM
        //  The Brass Key is here. Ambuj encounter.
        // ============================================================

        scene("upper_floor",
            "A creaking wooden staircase leads upward. Each step groans " +
            "under your weight, announcing your presence to anyone " +
            "listening.\n\n" +
            "The upper corridor is narrow and dark. Two doors:\n\n" +
            "To the LEFT — a door covered in deep claw marks, wood " +
            "splintered and scarred. A faded nameplate reads: \"कक्ष\" " +
            "(Chamber). The Master Bedroom.\n\n" +
            "To the RIGHT — a door leading to what appears to be an open " +
            "terrace. Pale moonlight spills through.")
            .addChoice("Enter the Master Bedroom", "bedroom")
            .addChoice("Go to the Terrace", "terrace")
            .addChoice("Go back downstairs", "corridor");

        scene("bedroom",
            "The master bedroom is shockingly well-maintained compared to " +
            "the rest of the haveli. A large bed with clean silk sheets. " +
            "On the nightstand — a glass of water, still cold.\n\n" +
            "Someone LIVES here.\n\n" +
            "On the dresser, a row of framed photographs: a young man with " +
            "sharp, handsome features and intense dark eyes, smiling in " +
            "each photo. The backgrounds change — gardens, temples, the " +
            "haveli itself — but those eyes remain fixed, almost following " +
            "you.\n\n" +
            "Below the photographs, glinting in the dim light: a small " +
            "brass key on a silk ribbon.")
            .giveItem("Brass Key")
            .addChoice("Take the key and search the room more", "search_bedroom")
            .addChoice("Take the key and leave immediately", "upper_floor")
            .addChoice("Hide under the bed", "hide_bed");

        scene("search_bedroom",
            "You open the carved wooden wardrobe. Inside: men's clothes, " +
            "freshly laundered, neatly folded. The smell of detergent is " +
            "recent.\n\n" +
            "A loose journal page falls from a shirt pocket. You catch it:\n\n" +
            "\"They call me a killer. But I am an artist.\n\n" +
            "This haveli is my canvas. Every soul that enters adds to its " +
            "beauty, its LIFE.\n\n" +
            "I can hear someone downstairs right now. Exploring. Touching " +
            "my things. Reading my words.\n\n" +
            "Another piece for my collection.\"\n\n" +
            "The page is dated... TODAY.\n\n" +
            "A floorboard creaks behind you.")
            .setVibration(true)
            .giveItem("Diary Page")
            .addChoice("Run!", "run_from_bed")
            .addChoice("Hide under the bed", "hide_bed");

        scene("hide_bed",
            "You squeeze under the massive wooden bed, pressing yourself " +
            "flat on the cold stone floor. Dust fills your nostrils. You " +
            "clamp a hand over your mouth and hold your breath.\n\n" +
            "Footsteps.\n\n" +
            "Bare feet on cold stone. Slow. Deliberate. They enter the room " +
            "and stop beside the bed.\n\n" +
            "The bed creaks — someone sits down. You feel the weight settle " +
            "above you. Through the gap between the bed frame and the floor, " +
            "you see scarred, dirty feet just inches from your face.\n\n" +
            "A voice, surprisingly gentle:\n\n" +
            "\"I know you're here. I can smell your fear.\"\n\n" +
            "A pause.\n\n" +
            "\"It's... beautiful.\"")
            .setVibration(true)
            .addChoice("Stay absolutely silent", "stay_silent_bed")
            .addChoice("Burst out and run", "run_from_bed")
            .addChoice("Speak to him", "talk_to_ambuj");

        scene("stay_silent_bed",
            "You don't move. Don't breathe. Minutes stretch into eternity.\n\n" +
            "The feet shift. The bed creaks. More minutes pass.\n\n" +
            "Then — the weight lifts. Footsteps recede. A door opens and " +
            "closes softly.\n\n" +
            "You wait another agonizing minute before crawling out, drenched " +
            "in cold sweat. Your hands won't stop shaking.\n\n" +
            "He's gone. For now.")
            .addChoice("Go to the Terrace — find a way down", "terrace")
            .addChoice("Sneak downstairs", "corridor")
            .addChoice("Follow where he went", "follow_ambuj");

        scene("run_from_bed",
            "You burst from your hiding spot and sprint for the door. " +
            "Behind you — laughter. Not threatening, not manic. Amused.\n\n" +
            "\"Running makes the game more interesting!\" a voice calls " +
            "out, echoing down the corridor.\n\n" +
            "You don't look back. Your heart pounds so hard you can hear " +
            "it in your ears.")
            .addChoice("Run to the Terrace", "terrace_chase")
            .addChoice("Run downstairs", "corridor")
            .addConditionalChoice("Run to the garden exit", "garden_escape",
                    "Brass Key", "garden_locked");

        scene("follow_ambuj",
            "You creep after the receding footsteps. They lead to a section " +
            "of the upper corridor wall that looks solid — but he pushed " +
            "it. A hidden door swings inward.\n\n" +
            "Inside: a small room. And what you see freezes your blood.\n\n" +
            "Dozens of photographs pinned to the walls. Men, women, young, " +
            "old. Some smiling, unaware they were being watched. Some... " +
            "with red X marks over their faces. Beneath each photo: a date.\n\n" +
            "A stalker's gallery. A hunter's trophy wall.\n\n" +
            "Seven photos have X marks. Seven victims from the newspaper.\n\n" +
            "And on the desk, a fresh photo — candid, slightly blurry — " +
            "of YOU. Entering the haveli tonight.")
            .setVibration(true)
            .addConditionalChoice("Escape through the garden", "garden_escape",
                    "Brass Key", "garden_locked")
            .addConditionalChoice("Escape through the cellar", "cellar_entrance",
                    "Rusty Key", "corridor")
            .addChoice("Go downstairs", "corridor");

        // ============================================================
        //  SECTION 7: AMBUJ ENCOUNTER SCENES
        //  Deep dialogue with the killer. Multiple paths diverge here.
        // ============================================================

        scene("talk_to_ambuj",
            "\"I'm not afraid of you,\" you say. Your voice betrays you " +
            "with a tremor.\n\n" +
            "The bed creaks. A face appears upside-down, peering under " +
            "the bed frame at you. Young, sharp features, dark intense " +
            "eyes — not the monster you imagined. He could be anyone. " +
            "A college student. A neighbor.\n\n" +
            "But those eyes — there's something broken behind them. A " +
            "vast, echoing emptiness.\n\n" +
            "\"Everyone says that at first,\" he says softly. \"Why did " +
            "you come here?\"")
            .addChoice("\"I'm a journalist. I came for the truth.\"", "ambuj_truth")
            .addChoice("\"What do you want from me?\"", "ambuj_want")
            .addChoice("Try to escape while he's talking", "run_from_bed");

        scene("ambuj_truth",
            "Ambuj pulls back and sits on the floor cross-legged, like a " +
            "child. You crawl out cautiously. He makes no move to stop you.\n\n" +
            "\"The truth,\" he repeats, tasting the word. \"The truth is " +
            "boring. The truth is that I'm alone. I've always been alone.\"\n\n" +
            "He gestures at the room. \"This haveli is all I have. The " +
            "people who came before... I just wanted them to STAY. Everyone " +
            "always leaves.\"\n\n" +
            "His eyes glisten. For a moment, beneath the killer, you see " +
            "a broken, desperately lonely soul.\n\n" +
            "\"Nobody ever stayed.\"\n\n" +
            "The confession hangs in the dark air between you.")
            .addChoice("\"You need help, Ambuj. This isn't right.\"", "ambuj_confront")
            .addChoice("Feel a strange sympathy for him", "ambuj_sympathy")
            .addChoice("Use his vulnerability — run now", "run_from_bed");

        scene("ambuj_want",
            "He's quiet for a long time. Then:\n\n" +
            "\"Company. Just... company. The silence here is so loud " +
            "sometimes I can't bear it.\"\n\n" +
            "He stands and walks to the window. Moonlight catches the " +
            "scars on his hands.\n\n" +
            "\"The first person who came, years ago, I tried to talk to " +
            "them. They screamed and ran. So I made sure the next one " +
            "couldn't run.\"\n\n" +
            "He turns to you. \"But you're different. You came LOOKING " +
            "for me. Not by accident. You chose to be here.\"\n\n" +
            "\"So I'll give you a choice too.\"")
            .addChoice("\"What choice?\"", "ambuj_sympathy")
            .addChoice("\"I choose to leave.\"", "ambuj_confront");

        scene("ambuj_sympathy",
            "\"You're lonely,\" you say quietly.\n\n" +
            "Something shifts in his expression. Surprise. Vulnerability. " +
            "Nobody has ever said that to him.\n\n" +
            "\"Stay,\" he whispers. \"Stay with me. I'll show you the " +
            "haveli the way I see it. Not this ruin — the beauty hidden " +
            "underneath. The stars from the terrace. The garden I tend. " +
            "The music in the silence.\"\n\n" +
            "\"I've never hurt anyone who wanted to be here.\"\n\n" +
            "His hand extends toward you, trembling.")
            .addChoice("Take his hand: \"Show me.\"", "love_path")
            .addChoice("\"I can't stay. But I won't tell anyone — let me go.\"", "ambuj_plea")
            .addChoice("\"You can't keep people, Ambuj.\"", "ambuj_confront");

        scene("love_path",
            "Against every rational instinct, you take his hand. It's " +
            "warm, callused, trembling.\n\n" +
            "Over the next few hours, Ambuj transforms before your eyes. " +
            "He leads you through the haveli — not as a prison, but as " +
            "his lonely kingdom.\n\n" +
            "On the terrace, he names constellations, pointing out the " +
            "stars visible only from this remote place. In the garden he " +
            "secretly maintains, jasmine blooms in the moonlight. In the " +
            "kitchen, he makes chai over a small fire, hands precise and " +
            "gentle.\n\n" +
            "\"I've never shown anyone this,\" he admits, firelight dancing " +
            "in his eyes. \"This is the haveli I love. Not the horror " +
            "stories they tell.\"\n\n" +
            "By dawn, something impossible has happened. In this haunted " +
            "place, between fear and fascination, a strange and terrifying " +
            "bond has formed. You see humanity hidden beneath the horror.\n\n" +
            "And somehow... he sees you.")
            .addChoice("Stay with him...", "ending_love");

        scene("ambuj_confront",
            "\"You KILLED people, Ambuj. Seven people. They had families. " +
            "They had lives.\"\n\n" +
            "His expression hardens. The vulnerability snaps shut like a " +
            "trap. His eyes go cold.\n\n" +
            "\"They would have told. They would have taken my home. I " +
            "PROTECTED what's mine.\"\n\n" +
            "He stands. He's between you and the door now.\n\n" +
            "\"You're going to tell, aren't you? The journalist always " +
            "tells.\"")
            .addChoice("\"If you let me go, I won't tell anyone.\"", "ambuj_plea")
            .addChoice("Push past him and fight", "fight_ambuj");

        scene("ambuj_plea",
            "\"Ambuj, listen to me. If you let me go, I won't tell anyone. " +
            "I promise. Everyone deserves a second chance.\"\n\n" +
            "He stares at you for a long, terrible moment. You can see the " +
            "war behind his eyes — the loneliness fighting the paranoia, " +
            "the human battling the monster.\n\n" +
            "Finally:\n\n" +
            "\"Go. Before I change my mind.\"\n\n" +
            "He turns away.\n\n" +
            "\"The garden door. Use the brass key. And run. Don't come " +
            "back.\"\n\n" +
            "\"NOW!\"")
            .addConditionalChoice("Run to the garden — escape!", "garden_escape",
                    "Brass Key", "garden_locked")
            .addChoice("\"Come with me, Ambuj.\"", "ambuj_come_along");

        scene("ambuj_come_along",
            "He shakes his head slowly, a sad smile on his scarred face.\n\n" +
            "\"This haveli is my prison and my home. I was born here. " +
            "I'll die here.\"\n\n" +
            "He turns away, shoulders shaking silently.\n\n" +
            "\"Go.\"\n\n" +
            "You go.")
            .addConditionalChoice("Go to the garden", "garden_escape",
                    "Brass Key", "garden_locked")
            .addConditionalChoice("Go to the cellar", "cellar_entrance",
                    "Rusty Key", "corridor");

        scene("fight_ambuj",
            "A desperate struggle in the dark bedroom. You swing — he " +
            "catches your arm. He's faster, stronger, hardened by years " +
            "of living in these shadows.\n\n" +
            "But you manage to drive your knee into his stomach. He " +
            "doubles over, and you wrench free, knocking the dresser " +
            "over as you flee.\n\n" +
            "\"Wrong choice,\" he coughs behind you, but there's almost " +
            "respect in his voice.")
            .addChoice("Run to the Terrace", "terrace_chase")
            .addChoice("Run downstairs", "corridor")
            .addConditionalChoice("Run to the garden exit", "garden_escape",
                    "Brass Key", "garden_locked");

        // ============================================================
        //  SECTION 8: THE TERRACE
        //  Moonlit scenes. Confrontation option.
        // ============================================================

        scene("terrace",
            "The terrace is open to the vast Rajasthani sky. Stars blaze " +
            "overhead in a thick river of light — no city glare for " +
            "hundreds of kilometers.\n\n" +
            "The haveli's crumbling stone parapet frames a dizzying view: " +
            "dark forest stretching to the horizon in every direction.\n\n" +
            "No village. No road. No lights.\n\n" +
            "You are completely alone.\n\n" +
            "A rusted drainpipe clings to the far wall, leading down to " +
            "the garden below. It looks fragile.")
            .addChoice("Climb down the drainpipe", "climb_pipe")
            .addChoice("Wait here until morning", "wait_terrace")
            .addChoice("Go back inside", "upper_floor");

        scene("terrace_chase",
            "You burst onto the terrace, gasping. Moonlight floods " +
            "everything in silver. Behind you — footsteps. Approaching " +
            "calmly, unhurried.\n\n" +
            "Ambuj steps through the doorway and leans against the frame, " +
            "silhouetted against the dark corridor.\n\n" +
            "\"Beautiful night for a chase,\" he says conversationally.\n\n" +
            "The terrace is open. The drainpipe is to your right. And " +
            "Ambuj is between you and the door back inside.")
            .addChoice("Climb the drainpipe — NOW", "climb_pipe")
            .addChoice("Turn and face him", "final_confrontation");

        scene("climb_pipe",
            "You grab the old iron drainpipe and swing yourself over the " +
            "parapet. The pipe groans. Rust flakes off in your hands.\n\n" +
            "Halfway down, the brackets pull away from the crumbling wall " +
            "with a screech of tearing metal. The pipe bows outward. " +
            "You drop the remaining distance.\n\n" +
            "Pain shoots through your ankle as you land hard in the " +
            "garden below. But you can walk. You HAVE to walk.\n\n" +
            "The garden stretches before you. In the far wall — a door.")
            .addConditionalChoice("Open the garden door and escape", "garden_escape",
                    "Brass Key", "garden_locked");

        scene("wait_terrace",
            "You sit against the parapet, watching the stars and trying " +
            "to stay awake. The night is cold. Time loses meaning.\n\n" +
            "As the sky begins to lighten, footsteps behind you.\n\n" +
            "Ambuj stands in the doorway with two cups of chai. He sets " +
            "one down beside you and sits at the opposite end of the " +
            "terrace.\n\n" +
            "\"The stars are best from here,\" he says quietly.\n\n" +
            "You shouldn't drink the chai. You shouldn't talk to him.\n\n" +
            "But the hours pass, and you talk. About loneliness. About " +
            "what drives a person to madness. About the weight of an " +
            "empty house.\n\n" +
            "As the sun rises over the haveli, painting the sky in shades " +
            "of fire, you realize something terrifying: you understand him.")
            .addChoice("Stay. Perhaps this is where you belong.", "love_path")
            .addChoice("\"Let me go, Ambuj. Please.\"", "ambuj_plea")
            .addChoice("Grab the chai cup and fight", "fight_ambuj");

        scene("final_confrontation",
            "You face Ambuj on the moonlit terrace. The wind is still. " +
            "A dog howls somewhere in the distant forest.\n\n" +
            "\"It ends here, Ambuj.\"\n\n" +
            "He tilts his head, studying you. \"You're brave. Stupid, " +
            "but brave. I respect that.\"\n\n" +
            "He takes a step forward. You hold your ground.")
            .addChoice("\"Surrender. It's over.\"", "demand_surrender")
            .addChoice("Fight him", "fight_ambuj")
            .addConditionalChoice("\"I know the truth about this haveli.\"",
                    "confront_truth_terrace", "Cellar Map", "demand_surrender");

        scene("demand_surrender",
            "\"Nobody else needs to get hurt, Ambuj.\"\n\n" +
            "Something in your voice — its steadiness, maybe — reaches " +
            "through his armor. He sits down heavily on the parapet, " +
            "legs dangling over nothing.\n\n" +
            "\"I'm tired,\" he admits. \"I'm so tired. I've been running " +
            "from myself inside these walls for years.\"\n\n" +
            "His hands cover his face.\n\n" +
            "\"What happens now?\" he asks, his voice breaking.")
            .addChoice("\"I'll help you. Come with me.\"", "ending_confrontation")
            .addChoice("Push him off the edge", "ending_dark")
            .addChoice("\"Just let me leave.\"", "ambuj_plea");

        // ============================================================
        //  SECTION 9: CELLAR & TUNNEL
        //  Underground escape route (requires Rusty Key).
        // ============================================================

        scene("cellar_entrance",
            "The trapdoor opens with a grinding screech. Stone steps " +
            "descend into absolute darkness. Cold, damp air rises to " +
            "meet you, carrying the smell of earth and iron.\n\n" +
            "You take a breath and descend.\n\n" +
            "At the bottom, your eyes adjust to reveal a large underground " +
            "chamber. Old furniture, rusted chains bolted to the walls, and " +
            "scratch marks — tally marks — hundreds of them, carved into " +
            "the stone by desperate fingers.\n\n" +
            "And at the far end of the cellar: a rough tunnel, dug through " +
            "raw earth, propped up with wooden beams. It matches the map.\n\n" +
            "Someone dug an escape route.")
            .addChoice("Enter the tunnel — escape!", "tunnel")
            .addChoice("Examine the cellar more closely", "examine_cellar");

        scene("examine_cellar",
            "Among the debris, you find the remains of a life lived in " +
            "captivity. A thin mattress, a water jug, scratched tally " +
            "marks counting months.\n\n" +
            "In the corner, a rusted locket lies on the ground. Inside: " +
            "a photograph of a woman with kind eyes. On the back, in " +
            "faded ink: \"Ma — I'm sorry.\"\n\n" +
            "Ambuj's mother. Was she his first victim? Or the reason he " +
            "became what he is? The locket is old... she may have been " +
            "held here against HER will, long ago.\n\n" +
            "The truth of this family runs deeper than murder.\n\n" +
            "The tunnel beckons. Time to go.")
            .giveItem("Old Locket")
            .addChoice("Enter the tunnel — escape!", "tunnel");

        scene("tunnel",
            "The tunnel is narrow and crude. You crawl on hands and knees " +
            "through packed earth, wooden beams groaning overhead. Soil " +
            "falls into your hair, your eyes.\n\n" +
            "For terrifying minutes, the tunnel seems endless. Then — a " +
            "shift in the air. A breeze. The smell of grass and cool night.\n\n" +
            "Ahead: a pale circle of moonlight.\n\n" +
            "You scramble forward and burst through a curtain of hanging " +
            "roots into the open air. You're outside the haveli walls, " +
            "in thick forest bushes.\n\n" +
            "Behind you, the haveli stands dark and silent against the " +
            "stars. Watching you go.\n\n" +
            "You don't look back. You run.")
            .addChoice("You're free...", "ending_escape");

        // ============================================================
        //  SECTION 10: SECRET PASSAGE & ANCIENT TRUTH
        //  The hidden ending path (found through the Prayer Room).
        // ============================================================

        scene("secret_passage",
            "You crawl through the narrow passage behind the idol. The " +
            "stone walls are ancient — far older than the haveli itself. " +
            "Carved symbols cover every surface: spirals, eyes, hands " +
            "reaching upward.\n\n" +
            "The passage opens into a hidden underground chamber. The " +
            "air is cold and perfectly still, as if time itself has " +
            "stopped here.\n\n" +
            "In the center: a stone platform covered in centuries of " +
            "offerings — dried flowers, ash, bones. Above it, carved " +
            "into the ceiling, a massive eye stares down.\n\n" +
            "On the platform: an ancient brass box, green with age.\n\n" +
            "Inside the box: yellowed documents. The Verma family records " +
            "dating back four hundred years.\n\n" +
            "And the truth they contain... is horrifying.")
            .addChoice("Read the ancient documents", "read_documents");

        scene("read_documents",
            "The documents reveal the Verma family's secret:\n\n" +
            "For four centuries, they weren't just landowners — they were " +
            "GUARDIANS. The haveli was built on a site of ancient power, " +
            "something the documents call \"जागृत भूमि\" — awakened earth.\n\n" +
            "Every generation, the family performed rituals. Blood rituals. " +
            "Not out of cruelty, but to keep something CONTAINED. Something " +
            "beneath the haveli that must never be released.\n\n" +
            "Ambuj... isn't a random killer. He's the last guardian. " +
            "Continuing a centuries-old duty. The people he \"collected\" " +
            "weren't victims of madness — they were sacrifices to keep " +
            "the thing below from waking.\n\n" +
            "And the most horrifying part? As you read, you feel it — " +
            "a pulse. Deep beneath your feet. Like a heartbeat in the " +
            "earth itself.\n\n" +
            "The haveli IS alive.")
            .setVibration(true)
            .addChoice("Destroy it all — smash the platform", "destroy_platform")
            .addConditionalChoice("Take the documents and escape through garden",
                    "garden_escape", "Brass Key", "garden_locked_secret")
            .addChoice("Find Ambuj and confront him with the truth", "confront_truth");

        scene("destroy_platform",
            "You bring your fist down on the ancient brass box. Again. " +
            "Again. The platform cracks. You kick the offerings aside.\n\n" +
            "The haveli SHAKES.\n\n" +
            "Dust rains from the ceiling. A deep, low groan — not " +
            "structural, but organic, alive — rises from beneath the " +
            "floor.\n\n" +
            "The passage behind you collapses with a thunderous crash. " +
            "But ahead — the wall splits. A crack of moonlight appears.\n\n" +
            "You throw yourself through the widening gap as the chamber " +
            "collapses behind you.")
            .setVibration(true)
            .addChoice("Escape into the night...", "ending_secret");

        scene("confront_truth",
            "You find Ambuj in the corridor, as if he was waiting. You " +
            "hold up the ancient documents.\n\n" +
            "\"I know what you are, Ambuj. I know what this haveli is.\"\n\n" +
            "His face goes white. \"You found the chamber. Nobody was " +
            "supposed to find the chamber.\"\n\n" +
            "\"The sacrifices. The rituals. You think you're protecting " +
            "something?\"\n\n" +
            "He sinks to his knees. \"If I stop... it wakes up. Everything " +
            "my family built, everything they died for... it all falls " +
            "apart.\"\n\n" +
            "\"Maybe it should,\" you say.\n\n" +
            "Tears stream down his face. \"Help me end it. Help me " +
            "destroy the platform.\"")
            .addChoice("\"Let's end this — together.\"", "ending_secret_together")
            .addChoice("\"I'm leaving. What you do is your choice.\"", "ambuj_plea");

        scene("confront_truth_terrace",
            "\"I know about the chamber beneath the haveli, Ambuj. " +
            "The rituals. The real reason you do what you do.\"\n\n" +
            "He stops cold. The confident menace drains from his " +
            "posture.\n\n" +
            "\"How...?\"\n\n" +
            "\"Help me destroy it. End the cycle.\"\n\n" +
            "He stares at the stars for a long moment.\n\n" +
            "\"If we destroy it... I have nothing left.\"\n\n" +
            "\"You'd have freedom.\"")
            .addChoice("\"Let's end this together.\"", "ending_secret_together")
            .addChoice("\"Just let me go.\"", "ambuj_plea");

        // ============================================================
        //  SECTION 11: GARDEN ESCAPE
        //  Final exit (requires Brass Key).
        // ============================================================

        scene("garden_escape",
            "Your trembling hands fumble with the brass key. It slides " +
            "into the garden door's lock. A click. A groan of old wood.\n\n" +
            "The door opens.\n\n" +
            "Cool night air hits your face. Stars shine above the garden " +
            "wall. Freedom.\n\n" +
            "You step through and keep walking. Through the garden, " +
            "through the outer gate, into the forest path.\n\n" +
            "You don't stop until you reach the village road at dawn.")
            .addChoice("It's over...", "ending_escape");

        scene("garden_locked",
            "You reach the garden door. A heavy brass padlock holds it " +
            "shut. You pull, rattle, kick — nothing. You need a brass " +
            "key.\n\n" +
            "Behind you, footsteps echo through the haveli. Getting " +
            "closer.\n\n" +
            "No way out. No way forward. No way back.\n\n" +
            "The footsteps stop right behind you.")
            .setVibration(true)
            .addChoice("Face your fate...", "ending_trapped");

        scene("garden_locked_secret",
            "The garden door is locked. Without the brass key, you're " +
            "trapped. The documents in your hands suddenly feel heavy " +
            "with the weight of centuries.\n\n" +
            "Behind you, you hear Ambuj's voice: \"You know the truth " +
            "now. That makes you part of it.\"\n\n" +
            "The haveli's walls seem to close in around you.")
            .addChoice("Face Ambuj with the truth", "confront_truth");

        // ============================================================
        //  SECTION 12: ENDINGS
        //  Multiple endings based on the player's journey.
        // ============================================================

        // --- ENDING 1: SAFE ESCAPE ---
        scene("ending_escape",
            "You reach the nearest police station at dawn, exhausted, " +
            "filthy, and shaking. You tell them everything.\n\n" +
            "When the police raid the haveli three hours later, they " +
            "find it empty. No Ambuj. No evidence. Nothing but dust and " +
            "decay, as if no one has lived there for decades.\n\n" +
            "They don't believe your story.\n\n" +
            "But you know what you saw. You know what you survived.\n\n" +
            "And sometimes, late at night, when the world is quiet, you " +
            "hear it — that lullaby, faint and far away — and you " +
            "wonder if the haveli is waiting for you to come back.\n\n" +
            "You never will.\n\n" +
            "...will you?")
            .setEnding("ESCAPED — You Survived the Haveli");

        // --- ENDING 2: TRAPPED ---
        scene("ending_trapped",
            "A hand lands on your shoulder. Firm, inescapable.\n\n" +
            "\"You came looking for a story,\" Ambuj's voice says behind " +
            "you. Calm. Almost kind. \"Now you ARE the story.\"\n\n" +
            "He leads you into the darkness of the haveli. You don't " +
            "resist. There's nowhere left to go.\n\n" +
            "In the cellar, he shows you the tally marks on the wall. " +
            "Hundreds of scratches. Days counted by those who came before.\n\n" +
            "\"Welcome home,\" he says, and closes the trapdoor above you.\n\n" +
            "In the darkness, you begin to count.\n\n" +
            "Day 1.\n\n" +
            "|\n\n" +
            "You start to scratch.")
            .setVibration(true)
            .setEnding("TRAPPED — The Haveli Claims Another");

        // --- ENDING 3: LOVE ---
        scene("ending_love",
            "Weeks pass. Months. The outside world fades like a half-" +
            "remembered dream.\n\n" +
            "You restore the haveli together — room by room, stone by " +
            "stone. Ambuj teaches you the building's language: which " +
            "walls sing when the wind blows, which stairs whisper at " +
            "midnight.\n\n" +
            "You plant a garden. He cooks. You write — not journalism, " +
            "but something new. Stories of a haunted house that became " +
            "a home.\n\n" +
            "Is it Stockholm syndrome? Is it genuine? Does the distinction " +
            "matter when, for the first time in both your lives, the " +
            "loneliness is gone?\n\n" +
            "Years later, when a journalist comes investigating the old " +
            "haveli, they find the door open and a warm lamp burning.\n\n" +
            "Two chairs at a table. Two cups of chai, still steaming.\n\n" +
            "A note on the door: \"Welcome. Please stay.\"\n\n" +
            "Some love stories can't be explained.\n" +
            "Some don't need to be.")
            .setEnding("AN UNEXPECTED LOVE — Two Broken Souls, One Haunted Home");

        // --- ENDING 4: CONFRONTATION ---
        scene("ending_confrontation",
            "You walk out of the haveli with Ambuj beside you, hands " +
            "raised in surrender. The morning sun hits his face and he " +
            "flinches — he hasn't been in daylight for years.\n\n" +
            "At the village, you make the call. Police arrive within " +
            "the hour.\n\n" +
            "As they lead him away, Ambuj looks back at the haveli. " +
            "Not with regret, but with relief.\n\n" +
            "\"It's over,\" he mouths.\n\n" +
            "\"Thank you.\"\n\n" +
            "The trial, months later, reveals the full truth. Seven " +
            "victims. A lifetime of isolation. A mind shattered by " +
            "loneliness.\n\n" +
            "You publish the story. It wins awards. But every night, you " +
            "stare at the ceiling and wonder: did you save him, or " +
            "condemn him?\n\n" +
            "Some questions have no answer.\n\n" +
            "Some prisons have no walls.")
            .setEnding("CONFRONTATION — Justice and Mercy");

        // --- ENDING 5: THE SECRET TRUTH ---
        scene("ending_secret",
            "You emerge into the forest as the haveli groans and " +
            "shudders behind you. Parts of the roof collapse inward. " +
            "Dust mushrooms into the sky.\n\n" +
            "But it doesn't fall. The haveli steadies itself, like a " +
            "wounded animal. And then — silence.\n\n" +
            "You carry the truth with you: the thing beneath the haveli " +
            "was real. The rituals were real. Whatever the Verma family " +
            "guarded for four centuries... you may have just set it free.\n\n" +
            "Or maybe you freed the haveli from its curse.\n\n" +
            "You never find out. You never go back.\n\n" +
            "But sometimes, in the news, you see reports from that " +
            "region — strange disappearances, lights in the forest, " +
            "farmers finding symbols carved into their fields overnight.\n\n" +
            "And you wonder what sleeps beneath the awakened earth.\n\n" +
            "THE TRUTH BENEATH\n" +
            "Some secrets are buried for a reason.")
            .setEnding("THE TRUTH BENEATH — Some Secrets Should Stay Buried");

        // --- ENDING 5b: SECRET TOGETHER ---
        scene("ending_secret_together",
            "Together, you and Ambuj descend to the hidden chamber. " +
            "He stares at the ancient platform — his family's legacy, " +
            "four hundred years of horror — and smashes it with his " +
            "bare hands.\n\n" +
            "Blood streams from his knuckles. He doesn't stop.\n\n" +
            "The haveli SHAKES. Cracks race through the ceiling. Dust " +
            "and rubble rain down.\n\n" +
            "\"RUN!\" you both shout.\n\n" +
            "You sprint through collapsing corridors, stone falling " +
            "around you. Ambuj grabs your hand and pulls you through " +
            "a gap in the crumbling wall.\n\n" +
            "Outside, dawn breaks over the ruins of the haveli as it " +
            "folds inward like a dying star.\n\n" +
            "Ambuj stands beside you, bleeding, weeping, free.\n\n" +
            "The cycle is broken.\n\n" +
            "Whatever slept beneath — if it was ever real — sleeps " +
            "no more. And neither do the ghosts of the Verma family.\n\n" +
            "You both walk away into the sunrise.\n\n" +
            "Neither of you looks back.")
            .setVibration(true)
            .setEnding("THE TRUTH BENEATH — The Cycle Is Broken \uD83C\uDF1F");

        // --- ENDING 6: THE DARK CHOICE ---
        scene("ending_dark",
            "You push.\n\n" +
            "He doesn't scream. He falls in silence, eyes wide, almost... " +
            "grateful.\n\n" +
            "You don't look down.\n\n" +
            "You find the garden door. Your hands, steady now, turn the " +
            "brass key. The night swallows you.\n\n" +
            "You never speak of this night. The disappearances stop. " +
            "The haveli is demolished years later. The world moves on.\n\n" +
            "But you don't.\n\n" +
            "You sit in your city apartment, staring at walls, replaying " +
            "that moment. The push. The silence. The relief on his face.\n\n" +
            "And sometimes — always at 3 AM — you hear it. That " +
            "lullaby. His lullaby. Coming from inside your own walls.\n\n" +
            "You tell yourself it's the wind.\n\n" +
            "You know it isn't.\n\n" +
            "Monsters aren't born in havelis.\n" +
            "They're made in moments of choice.")
            .setEnding("THE DARK CHOICE — You Became What You Feared");
    }
}

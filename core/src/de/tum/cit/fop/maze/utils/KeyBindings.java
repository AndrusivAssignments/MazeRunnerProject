package de.tum.cit.fop.maze.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.ObjectMap;

public class KeyBindings {

    public enum Action {
        UP, DOWN, LEFT, RIGHT, SPRINT, ATTACK, INVINCIBILITY, INTERACT
    }

    private ObjectMap<Action, Integer> keymap;
    private static final String PREFS_FILE = "keybindings.json";

    public KeyBindings() {
        load();
    }

    public void load() {
        if (Gdx.files.local(PREFS_FILE).exists()) {
            Json json = new Json();
            try {
                keymap = json.fromJson(ObjectMap.class, Gdx.files.local(PREFS_FILE));
            } catch (Exception e) {
                Gdx.app.error("KeyBindings", "Error loading local keybindings, trying defaults", e);
            }
        }

        if (keymap == null && Gdx.files.internal("keybindings.json").exists()) {
            Json json = new Json();
            try {
                keymap = json.fromJson(ObjectMap.class, Gdx.files.internal("keybindings.json"));
                Gdx.app.log("KeyBindings", "Loaded default keybindings from assets.");
            } catch (Exception e) {
                Gdx.app.error("KeyBindings", "Error loading default keybindings from assets", e);
            }
        }

        if (keymap == null) {
            keymap = new ObjectMap<>();
        }

        // Ensure all keys are present
        validateAndFillDefaults();
        save(); // Save back any corrections or defaults
    }

    private void validateAndFillDefaults() {
        if (keymap == null)
            keymap = new ObjectMap<>();

        if (!keymap.containsKey(Action.UP))
            keymap.put(Action.UP, Input.Keys.UP);
        if (!keymap.containsKey(Action.DOWN))
            keymap.put(Action.DOWN, Input.Keys.DOWN);
        if (!keymap.containsKey(Action.LEFT))
            keymap.put(Action.LEFT, Input.Keys.LEFT);
        if (!keymap.containsKey(Action.RIGHT))
            keymap.put(Action.RIGHT, Input.Keys.RIGHT);
        if (!keymap.containsKey(Action.SPRINT))
            keymap.put(Action.SPRINT, Input.Keys.SHIFT_LEFT);
        if (!keymap.containsKey(Action.ATTACK))
            keymap.put(Action.ATTACK, Input.Keys.SPACE);
        if (!keymap.containsKey(Action.INVINCIBILITY))
            keymap.put(Action.INVINCIBILITY, Input.Keys.Y);
        if (!keymap.containsKey(Action.INTERACT))
            keymap.put(Action.INTERACT, Input.Keys.J);
    }

    public void save() {
        Json json = new Json();
        Gdx.files.local(PREFS_FILE).writeString(json.prettyPrint(keymap), false);
    }

    public void setDefaults() {
        keymap.put(Action.UP, Input.Keys.UP);
        keymap.put(Action.DOWN, Input.Keys.DOWN);
        keymap.put(Action.LEFT, Input.Keys.LEFT);
        keymap.put(Action.RIGHT, Input.Keys.RIGHT);
        keymap.put(Action.SPRINT, Input.Keys.SHIFT_LEFT);
        keymap.put(Action.ATTACK, Input.Keys.SPACE);
        keymap.put(Action.INVINCIBILITY, Input.Keys.Y);
        keymap.put(Action.INTERACT, Input.Keys.J);
    }

    public int get(Action action) {
        return keymap.get(action, 0);
    }

    public void set(Action action, int keycode) {
        keymap.put(action, keycode);
    }

    public ObjectMap<Action, Integer> getKeymap() {
        return keymap;
    }
}

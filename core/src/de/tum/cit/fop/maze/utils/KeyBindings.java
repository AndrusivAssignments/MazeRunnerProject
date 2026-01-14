package de.tum.cit.fop.maze.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.ObjectMap;

public class KeyBindings {

    public enum Action {
        UP, DOWN, LEFT, RIGHT, SPRINT, ATTACK
    }

    private ObjectMap<Action, Integer> keymap;
    private static final String PREFS_FILE = "keybindings.json";

    public KeyBindings() {
        load();
    }

    public void load() {
        if (Gdx.files.local(PREFS_FILE).exists()) {
            Json json = new Json();
            keymap = json.fromJson(ObjectMap.class, Gdx.files.local(PREFS_FILE));
        } else {
            keymap = new ObjectMap<>();
            setDefaults();
            save();
        }
    }

    public void save() {
        Json json = new Json();
        Gdx.files.local(PREFS_FILE).writeString(json.prettyPrint(keymap), false);
    }

    public void setDefaults() {
        keymap.put(Action.UP, Input.Keys.W);
        keymap.put(Action.DOWN, Input.Keys.S);
        keymap.put(Action.LEFT, Input.Keys.A);
        keymap.put(Action.RIGHT, Input.Keys.D);
        keymap.put(Action.SPRINT, Input.Keys.SHIFT_LEFT);
        keymap.put(Action.ATTACK, Input.Keys.SPACE);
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

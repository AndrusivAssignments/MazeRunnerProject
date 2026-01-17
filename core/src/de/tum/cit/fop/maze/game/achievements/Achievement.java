package de.tum.cit.fop.maze.game.achievements;

public class Achievement {
    private String id;
    private String title;
    private String description;
    private String category;
    private int targetValue;
    
    private int currentValue;
    private boolean unlocked;
    
    // Graph / Tree visualization data
    private String parentId;
    private float x;
    private float y;

    public Achievement() {
    }

    public Achievement(String id, String title, String description, String category, int targetValue) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.targetValue = targetValue;
        this.currentValue = 0;
        this.unlocked = false;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public int getTargetValue() { return targetValue; }
    
    public int getCurrentValue() { return currentValue; }
    public void setCurrentValue(int currentValue) { this.currentValue = currentValue; }
    
    public boolean isUnlocked() { return unlocked; }
    public void setUnlocked(boolean unlocked) { this.unlocked = unlocked; }
    
    public String getParentId() { return parentId; }
    public float getX() { return x; }
    public float getY() { return y; }
}

    public Achievement(String id, String title, String description, String category, int targetValue) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.targetValue = targetValue;
        this.currentValue = 0;
        this.unlocked = false;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public int getTargetValue() { return targetValue; }
    
    public int getCurrentValue() { return currentValue; }
    public void setCurrentValue(int currentValue) { this.currentValue = currentValue; }
    
    public boolean isUnlocked() { return unlocked; }
    public void setUnlocked(boolean unlocked) { this.unlocked = unlocked; }
}

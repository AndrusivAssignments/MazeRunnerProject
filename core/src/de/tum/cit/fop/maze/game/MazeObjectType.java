package de.tum.cit.fop.maze.game;

public enum MazeObjectType {
    WALL(0),
    ENTRY(1),
    EXIT(2),
    TRAP(3),
    ENEMY(4),
    KEY(5),
    HEARTS(6),
    TOY(7),
    SPIKE(8);

    private final int id;

    MazeObjectType(int id) {
        this.id = id;
    }

    // Helper function to get the Enum from the raw number in the file
    public static MazeObjectType fromId(int id) {
        for (MazeObjectType type : values()) {
            if (type.id == id) return type;
        }
        return WALL; // Default case
    }
}

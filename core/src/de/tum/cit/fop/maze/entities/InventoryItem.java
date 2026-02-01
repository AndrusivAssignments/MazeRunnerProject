package de.tum.cit.fop.maze.entities;

public class InventoryItem {
    private Collectible.Type type;
    private int quantity;

    public InventoryItem(Collectible.Type type, int quantity) {
        this.type = type;
        this.quantity = quantity;
    }

    public Collectible.Type getType() {
        return type;
    }

    public int getQuantity() {
        return quantity;
    }

    public void addQuantity(int amount) {
        this.quantity += amount;
    }

    public void removeQuantity(int amount) {
        this.quantity -= amount;
    }
}

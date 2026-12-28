package fr.jeu.aventure.model;

public class Player {
    private final String name;
    private final Inventory inventory = new Inventory();
    private final Journal journal = new Journal();

    Player(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public Journal getJournal() {
        return journal;
    }
}

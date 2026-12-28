package fr.jeu.aventure.model;

import java.util.List;

public class Monster {
    private final String name;
    private final int hitPoints;
    private final List<Item> rewards;
    private boolean defeated;

    Monster(String name, int hitPoints, List<Item> rewards) {
        this.name = name;
        this.hitPoints = hitPoints;
        this.rewards = List.copyOf(rewards);
    }

    public String getName() {
        return name;
    }

    public int getHitPoints() {
        return hitPoints;
    }

    public boolean isDefeated() {
        return defeated;
    }

    List<Item> defeat() {
        defeated = true;
        return rewards;
    }
}

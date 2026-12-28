package fr.jeu.aventure.model;

import java.time.Duration;

/** Réglages d'une partie. Ajouter un niveau ne demande qu'une ligne ici. */
public enum Difficulty {
    FACILE(20, 0, 2, 2),
    NORMAL(15, 1, 1, 1),
    DIFFICILE(10, 2, 0, 0);

    private final Duration timeLimit;
    private final int monsterBonus;
    private final int startingLives;
    private final int spareAmmunition;

    Difficulty(int minutes, int monsterBonus, int startingLives, int spareAmmunition) {
        this.timeLimit = Duration.ofMinutes(minutes);
        this.monsterBonus = monsterBonus;
        this.startingLives = startingLives;
        this.spareAmmunition = spareAmmunition;
    }

    public Duration timeLimit() {
        return timeLimit;
    }

    int monsterBonus() {
        return monsterBonus;
    }

    int startingLives() {
        return startingLives;
    }

    int spareAmmunition() {
        return spareAmmunition;
    }
}

package fr.jeu.aventure.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Room {
    private final String name;
    private final String description;
    private final String environment;
    private final List<Item> items = new ArrayList<>();
    private final List<Npc> npcs = new ArrayList<>();
    private Monster monster;
    private Puzzle puzzle;
    private Key requiredKey;
    private boolean locked;
    private boolean observed;

    Room(String name, String description, String environment) {
        this.name = name;
        this.description = description;
        this.environment = environment;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getEnvironment() {
        return environment;
    }

    public List<Item> getItems() {
        return List.copyOf(items);
    }

    public List<Npc> getNpcs() {
        return List.copyOf(npcs);
    }

    /** Monstre encore vivant qui garde la sortie vers la salle suivante. */
    public Optional<Monster> getMonster() {
        return Optional.ofNullable(monster).filter(m -> !m.isDefeated());
    }

    /** Monstre déjà vaincu dans cette salle, pour qu'une vue puisse en garder la trace. */
    public Optional<Monster> getDefeatedMonster() {
        return Optional.ofNullable(monster).filter(Monster::isDefeated);
    }

    public Puzzle getPuzzle() {
        return puzzle;
    }

    /** Vrai si le joueur a observé la salle : son contenu lui est alors connu. */
    public boolean isObserved() {
        return observed;
    }

    void markObserved() {
        observed = true;
    }

    /** Vrai si la porte d'entrée de cette salle est verrouillée. */
    public boolean isLocked() {
        return locked;
    }

    void addItem(Item item) {
        items.add(item);
    }

    void removeItem(Item item) {
        items.remove(item);
    }

    void addNpc(Npc npc) {
        npcs.add(npc);
    }

    void setMonster(Monster monster) {
        this.monster = monster;
    }

    void setPuzzle(Puzzle puzzle) {
        this.puzzle = puzzle;
    }

    void lockWith(Key key) {
        requiredKey = key;
        locked = true;
    }

    boolean unlockWith(Key key) {
        if (!locked || requiredKey != key) {
            return false;
        }
        locked = false;
        return true;
    }
}

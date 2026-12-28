package fr.jeu.aventure.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Sac du personnage. */
public class Inventory {
    private final List<Item> items = new ArrayList<>();
    private int ammunition;

    public List<Item> getItems() {
        return List.copyOf(items);
    }

    public int getAmmunition() {
        return ammunition;
    }

    public int getExtraLives() {
        return (int) items.stream().filter(ExtraLife.class::isInstance).count();
    }

    public boolean hasWeapon() {
        return items.stream().anyMatch(Weapon.class::isInstance);
    }

    public Optional<Item> find(String name) {
        return items.stream().filter(i -> Text.same(i.getName(), name)).findFirst();
    }

    void add(Item item) {
        items.add(item);
    }

    void remove(Item item) {
        items.remove(item);
    }

    void addAmmunition(int amount) {
        ammunition += amount;
    }

    void spendAmmunition(int amount) {
        ammunition -= amount;
    }

    /** @return vrai si une vie était disponible et a été consommée */
    boolean consumeLife() {
        Optional<Item> life = items.stream().filter(ExtraLife.class::isInstance).findFirst();
        life.ifPresent(items::remove);
        return life.isPresent();
    }
}

package fr.jeu.aventure.model;

public class Key extends Item {
    Key(String name) {
        super(name, "Une clé gravée.", "Ouvre une porte verrouillée.");
    }

    @Override
    void use(Game game) {
        game.unlockDoor(this);
    }
}

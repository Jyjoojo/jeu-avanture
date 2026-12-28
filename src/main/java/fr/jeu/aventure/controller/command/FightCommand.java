package fr.jeu.aventure.controller.command;

import fr.jeu.aventure.controller.GameController;

/** Combat le monstre présent. */
public class FightCommand implements Command {
    private final GameController controller;

    public FightCommand(GameController controller) {
        this.controller = controller;
    }

    @Override
    public boolean execute(String argument) {
        controller.fight();
        return true;
    }
}

package fr.jeu.aventure.controller.command;

import fr.jeu.aventure.controller.GameController;

/** Décrit le lieu. */
public class ObserveCommand implements Command {
    private final GameController controller;

    public ObserveCommand(GameController controller) {
        this.controller = controller;
    }

    @Override
    public boolean execute(String argument) {
        controller.observe();
        return true;
    }
}

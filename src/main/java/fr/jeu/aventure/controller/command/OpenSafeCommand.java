package fr.jeu.aventure.controller.command;

import fr.jeu.aventure.controller.GameController;

/** Tente une phrase sur le coffre. */
public class OpenSafeCommand implements Command {
    private final GameController controller;

    public OpenSafeCommand(GameController controller) {
        this.controller = controller;
    }

    @Override
    public boolean execute(String argument) {
        controller.openSafe(argument);
        return true;
    }
}

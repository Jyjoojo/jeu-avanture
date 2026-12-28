package fr.jeu.aventure.controller.command;

import fr.jeu.aventure.controller.GameController;

/** Avance vers la suite du parcours. */
public class MoveForwardCommand implements Command {
    private final GameController controller;

    public MoveForwardCommand(GameController controller) {
        this.controller = controller;
    }

    @Override
    public boolean execute(String argument) {
        controller.moveForward();
        return true;
    }
}

package fr.jeu.aventure.controller.command;

import fr.jeu.aventure.controller.GameController;

/** Revient sur ses pas. */
public class MoveBackCommand implements Command {
    private final GameController controller;

    public MoveBackCommand(GameController controller) {
        this.controller = controller;
    }

    @Override
    public boolean execute(String argument) {
        controller.moveBack();
        return true;
    }
}

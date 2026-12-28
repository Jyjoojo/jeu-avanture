package fr.jeu.aventure.controller.command;

import fr.jeu.aventure.controller.GameController;

/** Ramasse un objet. */
public class TakeCommand implements Command {
    private final GameController controller;

    public TakeCommand(GameController controller) {
        this.controller = controller;
    }

    @Override
    public boolean execute(String argument) {
        controller.take(argument);
        return true;
    }
}

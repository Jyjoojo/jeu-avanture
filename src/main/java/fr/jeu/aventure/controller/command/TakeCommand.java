package fr.jeu.aventure.controller.command;

import fr.jeu.aventure.controller.GameController;

/** Ramasse un objet, ou tous avec « ramasser tout ». */
public class TakeCommand implements Command {
    private final GameController controller;

    public TakeCommand(GameController controller) {
        this.controller = controller;
    }

    @Override
    public boolean execute(String argument) {
        if (argument.strip().equalsIgnoreCase("tout")) {
            controller.takeAll();
        } else {
            controller.take(argument);
        }
        return true;
    }
}

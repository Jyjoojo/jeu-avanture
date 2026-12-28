package fr.jeu.aventure.controller.command;

import fr.jeu.aventure.controller.GameController;

/** Utilise un objet du sac. */
public class UseCommand implements Command {
    private final GameController controller;

    public UseCommand(GameController controller) {
        this.controller = controller;
    }

    @Override
    public boolean execute(String argument) {
        controller.use(argument);
        return true;
    }
}

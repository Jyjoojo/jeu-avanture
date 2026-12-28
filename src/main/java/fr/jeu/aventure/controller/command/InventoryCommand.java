package fr.jeu.aventure.controller.command;

import fr.jeu.aventure.controller.GameController;

/** Affiche le sac. */
public class InventoryCommand implements Command {
    private final GameController controller;

    public InventoryCommand(GameController controller) {
        this.controller = controller;
    }

    @Override
    public boolean execute(String argument) {
        controller.showInventory();
        return true;
    }
}

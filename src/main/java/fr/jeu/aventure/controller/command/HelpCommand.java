package fr.jeu.aventure.controller.command;

import fr.jeu.aventure.view.GameView;

/** Affiche la liste des commandes. */
public class HelpCommand implements Command {
    private final GameView view;

    public HelpCommand(GameView view) {
        this.view = view;
    }

    @Override
    public boolean execute(String argument) {
        view.showHelp();
        return true;
    }
}

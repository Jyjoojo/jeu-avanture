package fr.jeu.aventure.controller.command;

import fr.jeu.aventure.controller.GameController;

/** Affiche le journal. */
public class JournalCommand implements Command {
    private final GameController controller;

    public JournalCommand(GameController controller) {
        this.controller = controller;
    }

    @Override
    public boolean execute(String argument) {
        controller.showJournal();
        return true;
    }
}

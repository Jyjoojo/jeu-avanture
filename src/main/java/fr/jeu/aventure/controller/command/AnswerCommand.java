package fr.jeu.aventure.controller.command;

import fr.jeu.aventure.controller.GameController;

/** Répond à l'énigme. */
public class AnswerCommand implements Command {
    private final GameController controller;

    public AnswerCommand(GameController controller) {
        this.controller = controller;
    }

    @Override
    public boolean execute(String argument) {
        controller.answer(argument);
        return true;
    }
}

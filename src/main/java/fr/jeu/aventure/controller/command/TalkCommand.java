package fr.jeu.aventure.controller.command;

import fr.jeu.aventure.controller.GameController;

/** Parle à un PNJ. */
public class TalkCommand implements Command {
    private final GameController controller;

    public TalkCommand(GameController controller) {
        this.controller = controller;
    }

    @Override
    public boolean execute(String argument) {
        controller.talkTo(argument);
        return true;
    }
}

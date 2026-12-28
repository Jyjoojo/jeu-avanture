package fr.jeu.aventure.controller.command;

/** Met fin au programme. */
public class QuitCommand implements Command {
    @Override
    public boolean execute(String argument) {
        return false;
    }
}

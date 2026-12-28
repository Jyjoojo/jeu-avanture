package fr.jeu.aventure.controller.command;

import fr.jeu.aventure.controller.GameController;
import fr.jeu.aventure.model.Difficulty;
import fr.jeu.aventure.model.Text;
import fr.jeu.aventure.view.GameView;

import java.util.Arrays;

/** Recommence depuis le début, avec le même niveau ou celui demandé. */
public class NewGameCommand implements Command {
    private final GameController controller;
    private final GameView view;

    public NewGameCommand(GameController controller, GameView view) {
        this.controller = controller;
        this.view = view;
    }

    @Override
    public boolean execute(String argument) {
        if (argument.isEmpty()) {
            controller.restart();
        } else {
            Arrays.stream(Difficulty.values())
                    .filter(level -> Text.same(level.name(), argument))
                    .findFirst()
                    .ifPresentOrElse(controller::newGame, () -> view.showUnknownCommand("niveau " + argument));
        }
        return true;
    }
}

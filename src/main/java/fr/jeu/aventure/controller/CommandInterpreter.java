package fr.jeu.aventure.controller;

import fr.jeu.aventure.model.Difficulty;
import fr.jeu.aventure.model.Text;
import fr.jeu.aventure.view.GameView;

import java.util.Arrays;

/** Contrôleur de saisie textuelle : traduit une ligne en appel du GameController. */
public class CommandInterpreter {
    private final GameController controller;
    private final GameView view;

    public CommandInterpreter(GameController controller, GameView view) {
        this.controller = controller;
        this.view = view;
    }

    /** @return faux quand le joueur demande à quitter */
    public boolean execute(String line) {
        String[] parts = line.trim().split("\\s+", 2);
        String verb = Text.normalize(parts[0]);
        String argument = parts.length > 1 ? parts[1].trim() : "";

        switch (verb) {
            case "" -> {
            }
            case "observer" -> controller.observe();
            case "avancer" -> controller.moveForward();
            case "reculer" -> controller.moveBack();
            case "ramasser" -> controller.take(argument);
            case "utiliser" -> controller.use(argument);
            case "parler" -> controller.talkTo(argument);
            case "repondre" -> controller.answer(argument);
            case "combattre" -> controller.fight();
            case "ouvrir" -> controller.openSafe(argument);
            case "inventaire" -> controller.showInventory();
            case "journal" -> controller.showJournal();
            case "aide" -> view.showHelp();
            case "nouvelle" -> startNewGame(argument);
            case "quitter" -> {
                return false;
            }
            default -> view.showUnknownCommand(parts[0]);
        }
        return true;
    }

    private void startNewGame(String level) {
        if (level.isEmpty()) {
            controller.restart();
            return;
        }
        Arrays.stream(Difficulty.values())
                .filter(d -> Text.same(d.name(), level))
                .findFirst()
                .ifPresentOrElse(controller::newGame, () -> view.showUnknownCommand("niveau " + level));
    }
}

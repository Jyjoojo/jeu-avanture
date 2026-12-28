package fr.jeu.aventure.controller;

import fr.jeu.aventure.controller.command.AnswerCommand;
import fr.jeu.aventure.controller.command.Command;
import fr.jeu.aventure.controller.command.FightCommand;
import fr.jeu.aventure.controller.command.HelpCommand;
import fr.jeu.aventure.controller.command.InventoryCommand;
import fr.jeu.aventure.controller.command.JournalCommand;
import fr.jeu.aventure.controller.command.MoveBackCommand;
import fr.jeu.aventure.controller.command.MoveForwardCommand;
import fr.jeu.aventure.controller.command.NewGameCommand;
import fr.jeu.aventure.controller.command.ObserveCommand;
import fr.jeu.aventure.controller.command.OpenSafeCommand;
import fr.jeu.aventure.controller.command.QuitCommand;
import fr.jeu.aventure.controller.command.TakeCommand;
import fr.jeu.aventure.controller.command.TalkCommand;
import fr.jeu.aventure.controller.command.UseCommand;
import fr.jeu.aventure.model.Text;
import fr.jeu.aventure.view.GameView;

import java.util.HashMap;
import java.util.Map;

/** Contrôleur de saisie textuelle : associe le premier mot d'une ligne à une {@link Command}. */
public class CommandInterpreter {
    private final Map<String, Command> commands = new HashMap<>();
    private final GameView view;

    public CommandInterpreter(GameController controller, GameView view) {
        this.view = view;
        commands.put("observer", new ObserveCommand(controller));
        commands.put("avancer", new MoveForwardCommand(controller));
        commands.put("reculer", new MoveBackCommand(controller));
        commands.put("ramasser", new TakeCommand(controller));
        commands.put("utiliser", new UseCommand(controller));
        commands.put("parler", new TalkCommand(controller));
        commands.put("repondre", new AnswerCommand(controller));
        commands.put("combattre", new FightCommand(controller));
        commands.put("ouvrir", new OpenSafeCommand(controller));
        commands.put("inventaire", new InventoryCommand(controller));
        commands.put("journal", new JournalCommand(controller));
        commands.put("aide", new HelpCommand(view));
        commands.put("nouvelle", new NewGameCommand(controller, view));
        commands.put("quitter", new QuitCommand());
    }

    /** @return faux quand le joueur demande à quitter */
    public boolean execute(String line) {
        String[] parts = line.trim().split("\\s+", 2);
        String verb = Text.normalize(parts[0]);
        if (verb.isEmpty()) {
            return true;
        }
        Command command = commands.get(verb);
        if (command == null) {
            view.showUnknownCommand(parts[0]);
            return true;
        }
        return command.execute(parts.length > 1 ? parts[1].trim() : "");
    }
}

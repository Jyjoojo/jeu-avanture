package fr.jeu.aventure;

import fr.jeu.aventure.controller.CommandInterpreter;
import fr.jeu.aventure.controller.Countdown;
import fr.jeu.aventure.controller.GameController;
import fr.jeu.aventure.model.Difficulty;
import fr.jeu.aventure.model.GameFactory;
import fr.jeu.aventure.model.RoomCatalog;
import fr.jeu.aventure.view.ConsoleView;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Scanner;

/** Point d'entrée : assemble le modèle, la vue console et les contrôleurs. */
public class App {
    /** @param args facultatif : chemin d'un fichier de salles remplaçant celui du jeu */
    public static void main(String[] args) {
        RoomCatalog catalog = loadCatalog(args);
        Charset charset = Charset.forName(
                System.getProperty("stdin.encoding", Charset.defaultCharset().name()));
        Scanner input = new Scanner(System.in, charset);

        // La partie n'est créée qu'ensuite : le temps de lecture n'est pas décompté.
        ConsoleView view = new ConsoleView(System.out);
        view.showIntroduction();
        System.out.print("Appuyez sur Entrée pour continuer...");
        if (input.hasNextLine()) {
            input.nextLine();
        }

        System.out.print("Nom de votre aventurier : ");
        String name = input.hasNextLine() ? input.nextLine().trim() : "";

        GameController controller = new GameController(new GameFactory(catalog), view, name.isEmpty() ? "Aventurier" : name);
        CommandInterpreter interpreter = new CommandInterpreter(controller, view);

        view.showHelp();
        controller.newGame(Difficulty.NORMAL);

        try (Countdown countdown = new Countdown(controller, Duration.ofMillis(500))) {
            boolean running = true;
            while (running) {
                view.showStatus(controller.getGame());
                System.out.print("> ");
                running = input.hasNextLine() && interpreter.execute(input.nextLine());
            }
        }
    }

    /** Charge le fichier de salles indiqué, ou celui du jeu ; arrête le programme s'il est invalide. */
    static RoomCatalog loadCatalog(String[] args) {
        try {
            return args.length > 0 ? RoomCatalog.from(Path.of(args[0])) : RoomCatalog.standard();
        } catch (IOException e) {
            System.err.println("Impossible de lire le fichier des salles : " + args[0]);
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
        }
        System.exit(1);
        throw new AssertionError("inaccessible");
    }
}

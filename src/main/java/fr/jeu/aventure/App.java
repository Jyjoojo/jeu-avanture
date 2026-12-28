package fr.jeu.aventure;

import fr.jeu.aventure.controller.CommandInterpreter;
import fr.jeu.aventure.controller.GameController;
import fr.jeu.aventure.model.Difficulty;
import fr.jeu.aventure.model.GameFactory;
import fr.jeu.aventure.view.ConsoleView;
import fr.jeu.aventure.view.GameView;

import java.nio.charset.Charset;
import java.util.Scanner;

/** Point d'entrée : assemble le modèle, la vue console et les contrôleurs. */
public class App {
    public static void main(String[] args) {
        Charset charset = Charset.forName(
                System.getProperty("stdin.encoding", Charset.defaultCharset().name()));
        Scanner input = new Scanner(System.in, charset);

        System.out.print("Nom de votre aventurier : ");
        String name = input.hasNextLine() ? input.nextLine().trim() : "";

        GameView view = new ConsoleView(System.out);
        GameController controller = new GameController(new GameFactory(), view, name.isEmpty() ? "Aventurier" : name);
        CommandInterpreter interpreter = new CommandInterpreter(controller, view);

        view.showHelp();
        controller.newGame(Difficulty.NORMAL);

        boolean running = true;
        while (running) {
            view.showStatus(controller.getGame());
            System.out.print("> ");
            running = input.hasNextLine() && interpreter.execute(input.nextLine());
        }
    }
}

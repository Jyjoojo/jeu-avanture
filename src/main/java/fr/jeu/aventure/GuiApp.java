package fr.jeu.aventure;

import fr.jeu.aventure.controller.Countdown;
import fr.jeu.aventure.controller.GameController;
import fr.jeu.aventure.model.GameFactory;
import fr.jeu.aventure.model.RoomCatalog;
import fr.jeu.aventure.view.SwingView;
import fr.jeu.aventure.view.WelcomePanel;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.time.Duration;

/** Point d'entrée graphique : même modèle et même contrôleur que la console. */
public class GuiApp {
    /** @param args facultatif : chemin d'un fichier de salles remplaçant celui du jeu */
    public static void main(String[] args) {
        RoomCatalog catalog = App.loadCatalog(args);
        SwingUtilities.invokeLater(() -> open(catalog));
    }

    private static void open(RoomCatalog catalog) {
        // L'accueil précède la création de la partie : le temps de lecture n'est pas décompté.
        WelcomePanel welcome = new WelcomePanel();
        Object[] options = {"Commencer l'aventure", "Quitter"};
        int choice = JOptionPane.showOptionDialog(null, welcome, "Jeu d'aventures",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        if (choice != 0) {
            return;
        }
        String name = welcome.playerName();

        SwingView view = new SwingView();
        GameController controller = new GameController(new GameFactory(catalog), view, name);
        view.bind(controller);
        view.selectDifficulty(welcome.difficulty());

        JFrame frame = new JFrame("Jeu d'aventures");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(view.getContent());
        frame.pack();
        frame.setLocationRelativeTo(null);
        // Sur un petit écran, la fenêtre maximisée évite que le bas soit coupé.
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);

        view.showHelp();
        controller.newGame(welcome.difficulty());
        new Countdown(controller, Duration.ofMillis(500));
        new Timer(1000, e -> view.refreshTime()).start();
        frame.setVisible(true);
    }
}

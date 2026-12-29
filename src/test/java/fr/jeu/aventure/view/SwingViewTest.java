package fr.jeu.aventure.view;

import fr.jeu.aventure.controller.GameController;
import fr.jeu.aventure.model.Difficulty;
import fr.jeu.aventure.model.GameFactory;
import fr.jeu.aventure.model.RoomCatalog;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.imageio.ImageIO;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Clique sur les boutons sans ouvrir de fenêtre. */
class SwingViewTest {

    private static <T> List<T> find(Container root, Class<T> type) {
        List<T> found = new ArrayList<>();
        for (Component child : root.getComponents()) {
            if (type.isInstance(child)) {
                found.add(type.cast(child));
            }
            if (child instanceof Container container) {
                found.addAll(find(container, type));
            }
        }
        return found;
    }

    private static void click(Container root, String label) {
        find(root, JButton.class).stream()
                .filter(button -> label.equals(button.getText()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("bouton absent : " + label))
                .doClick(0);
    }

    private static void layOut(Component component) {
        if (component instanceof Container container) {
            container.doLayout();
            for (Component child : container.getComponents()) {
                layOut(child);
            }
        }
    }

    @Test
    void buttonsDriveTheGame() throws Exception {
        List<String> popups = new ArrayList<>();
        SwingUtilities.invokeAndWait(() -> {
            SwingView view = new SwingView();
            view.setPopup((title, message, type) -> popups.add(message));
            GameController controller = new GameController(
                    new GameFactory(RoomCatalog.standard(), new Random(1), Clock.systemUTC()), view, "Test");
            view.bind(controller);
            controller.newGame(Difficulty.NORMAL);
            Container root = view.getContent();

            click(root, "Observer");
            click(root, "Pistolet");
            click(root, "Cartouches");
            click(root, "Cartouches de réserve");
            click(root, "Clé de fer");
            click(root, "Majordome");
            click(root, "Combattre");
            click(root, "Avancer ▶");

            assertTrue(controller.getGame().getPlayer().getInventory().hasWeapon());

            var game = controller.getGame();
            var weapon = game.getPlayer().getInventory().find("Pistolet").orElseThrow();
            assertTrue(SwingView.describe(game, weapon, true).contains("Utilité"));
            assertTrue(game.isVisited(0));
            assertFalse(game.isVisited(1));

            WelcomePanel welcome = new WelcomePanel();
            assertTrue(welcome.playerName().equals("Aventurier"));

            String capture = System.getProperty("capture");
            if (capture != null) {
                root.setSize(root.getPreferredSize());
                layOut(root);
                layOut(root);
                BufferedImage image = new BufferedImage(
                        root.getWidth(), root.getHeight(), BufferedImage.TYPE_INT_RGB);
                root.printAll(image.createGraphics());
                try {
                    ImageIO.write(image, "png", new File(capture));
                } catch (java.io.IOException e) {
                    throw new java.io.UncheckedIOException(e);
                }
            }
        });
        // Les annonces sont différées : ce second passage attend qu'elles soient parties.
        SwingUtilities.invokeAndWait(() -> {
            String text = String.join("\n", popups);
            assertTrue(text.contains("Rat géant est vaincu."));
            assertTrue(text.contains("La porte est verrouillée."));
        });
    }
}

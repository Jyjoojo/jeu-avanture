package fr.jeu.aventure.controller;

import fr.jeu.aventure.model.GameFactory;
import fr.jeu.aventure.view.ConsoleView;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandInterpreterTest {

    @Test
    void translatesCommandsAndNeverRevealsWhoLies() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ConsoleView view = new ConsoleView(new PrintStream(bytes, true, StandardCharsets.UTF_8));
        GameController controller = new GameController(new GameFactory(), view, "Test");
        controller.newGame(fr.jeu.aventure.model.Difficulty.NORMAL);
        CommandInterpreter interpreter = new CommandInterpreter(controller, view);

        assertTrue(interpreter.execute("observer"));
        assertTrue(interpreter.execute("RAMASSER pistolet"));
        assertTrue(interpreter.execute("parler majordome"));
        assertTrue(interpreter.execute("danser"));
        assertTrue(interpreter.execute("nouvelle facile"));
        assertFalse(interpreter.execute("quitter"));

        String output = bytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Ramassé : Pistolet"));
        assertTrue(output.contains("Commande inconnue : danser"));
        assertFalse(output.toLowerCase().contains("fausse"));
    }
}

package fr.jeu.aventure.controller;

import fr.jeu.aventure.model.Difficulty;
import fr.jeu.aventure.model.Game;
import fr.jeu.aventure.model.GameFactory;
import fr.jeu.aventure.view.GameView;

/**
 * Reçoit les intentions du joueur et les transmet au modèle. Indépendant du mode de saisie :
 * la console passe par CommandInterpreter, une interface graphique appellerait ces méthodes
 * depuis ses boutons.
 */
public class GameController {
    private final GameFactory factory;
    private final GameView view;
    private final String playerName;
    private Difficulty difficulty;
    private volatile Game game;

    public GameController(GameFactory factory, GameView view, String playerName) {
        this.factory = factory;
        this.view = view;
        this.playerName = playerName;
    }

    /** Démarre une partie neuve depuis le début. */
    public void newGame(Difficulty chosen) {
        difficulty = chosen;
        Game created = factory.create(playerName, chosen);
        created.addListener(view);
        game = created;
        game.start();
    }

    public void restart() {
        newGame(difficulty);
    }

    /** Appelée périodiquement par {@link Countdown}. */
    public void checkTime() {
        Game current = game;
        if (current != null) {
            current.checkTime();
        }
    }

    public void pause() {
        game.pause();
    }

    public void resume() {
        game.resume();
    }

    public Game getGame() {
        return game;
    }

    public void observe() {
        game.observe();
    }

    public void moveForward() {
        game.moveForward();
    }

    public void moveBack() {
        game.moveBack();
    }

    public void take(String item) {
        game.take(item);
    }

    public void takeAll() {
        game.takeAll();
    }

    public void use(String item) {
        game.use(item);
    }

    public void talkTo(String npc) {
        game.talkTo(npc);
    }

    public void answer(String answer) {
        game.answer(answer);
    }

    public void fight() {
        game.fight();
    }

    public void openSafe(String phrase) {
        game.openSafe(phrase);
    }

    public void showInventory() {
        view.showInventory(game);
    }

    public void showJournal() {
        view.showJournal(game);
    }
}

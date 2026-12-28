package fr.jeu.aventure.view;

import fr.jeu.aventure.model.Game;
import fr.jeu.aventure.model.GameListener;

/**
 * Contrat d'une vue. Une interface graphique implémente cette interface et appelle le
 * GameController : ni le modèle ni le contrôleur ne changent.
 */
public interface GameView extends GameListener {
    void showHelp();

    void showStatus(Game game);

    void showInventory(Game game);

    void showJournal(Game game);

    void showUnknownCommand(String command);
}

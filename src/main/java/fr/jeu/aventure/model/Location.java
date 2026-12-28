package fr.jeu.aventure.model;

import java.util.Optional;

/**
 * Patron État : ce que fait une action dépend de l'endroit où se trouve le personnage.
 * Deux états : {@link InRoom} et {@link AtSafe}.
 */
interface Location {
    /** Index de la salle occupée ou, au coffre, de la dernière salle quittée. */
    int roomIndex();

    default boolean isSafe() {
        return false;
    }

    Optional<Monster> monster(Game game);

    void moveForward(Game game);

    void moveBack(Game game);

    void take(Game game, String itemName);

    void talkTo(Game game, String npcName);

    void answer(Game game, String answer);

    void openSafe(Game game, String phrase);

    void unlockDoor(Game game, Key key);
}

package fr.jeu.aventure.model;

import java.util.List;

/**
 * Observateur du modèle. Toute interface (console, graphique...) implémente ce contrat :
 * le modèle ne connaît rien d'autre de l'affichage.
 */
public interface GameListener {
    default void roomEntered(Game game) {
    }

    default void roomObserved(Game game) {
    }

    default void itemTaken(Item item) {
    }

    default void npcSpoke(Npc npc) {
    }

    default void doorUnlocked(Room destination) {
    }

    default void itemExamined(Game game, Item item) {
    }

    default void puzzleSolved(Puzzle puzzle) {
    }

    default void wrongAnswer() {
    }

    default void monsterDefeated(Monster monster, List<Item> rewards) {
    }

    default void combatLost(Monster monster, int livesLeft) {
    }

    default void actionRefused(Refusal reason) {
    }

    default void gameEnded(GameStatus status) {
    }
}

package fr.jeu.aventure.model;

import java.util.Optional;

/**
 * Calcule la réponse attendue au moment où le joueur répond, à partir de ce qu'il a vécu.
 * Vide tant que le joueur n'a pas vécu l'événement nécessaire.
 */
@FunctionalInterface
interface AnswerRule {
    Optional<String> expectedAnswer(Journal journal);
}

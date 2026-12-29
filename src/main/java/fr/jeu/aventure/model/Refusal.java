package fr.jeu.aventure.model;

/** Raison pour laquelle une action est refusée. La vue choisit le texte à afficher. */
public enum Refusal {
    GAME_OVER,
    NOT_FOUND,
    NO_EXIT,
    MONSTER_BLOCKS,
    DOOR_LOCKED,
    USELESS_HERE,
    ALREADY_SOLVED,
    NO_PUZZLE_HERE,
    NOTHING_TO_FIGHT,
    NOT_AT_SAFE,
    GUARDIAN_BLOCKS,
    WRONG_PHRASE,
    NOT_OBSERVED
}

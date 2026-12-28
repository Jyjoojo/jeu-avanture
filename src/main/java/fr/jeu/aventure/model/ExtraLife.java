package fr.jeu.aventure.model;

/** Consommée automatiquement lors d'un combat perdu. */
public class ExtraLife extends Item {
    ExtraLife(String name) {
        super(name, "Une fiole chaude au toucher.", "Vie supplémentaire, consommée après un combat perdu.");
    }
}

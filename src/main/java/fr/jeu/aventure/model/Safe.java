package fr.jeu.aventure.model;

import java.util.List;
import java.util.Optional;

/** Coffre-fort, situé hors des cinq salles, à l'adresse donnée par l'énigme finale. */
public class Safe {
    private final Monster guardian;
    private final List<String> phrase;

    Safe(Monster guardian, List<String> phrase) {
        this.guardian = guardian;
        this.phrase = List.copyOf(phrase);
    }

    public Optional<Monster> getGuardian() {
        return Optional.of(guardian).filter(m -> !m.isDefeated());
    }

    boolean opensWith(String attempt) {
        return Text.same(String.join(" ", phrase), attempt);
    }
}

package fr.jeu.aventure.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Ce que le personnage a appris. Les mots, indices, propos et l'adresse sont consultables.
 * Le premier monstre et le dernier PNJ ne sont pas affichés : le joueur doit s'en souvenir.
 */
public class Journal {
    private final Map<String, String> magicWords = new LinkedHashMap<>();
    private final List<String> clues = new ArrayList<>();
    private final List<String> testimonies = new ArrayList<>();
    private Integer firstMonsterHitPoints;
    private String lastPassword;
    private String safeAddress;

    /** Mots obtenus, dans l'ordre de découverte : mot -> salle d'origine. */
    public Map<String, String> getMagicWords() {
        return new LinkedHashMap<>(magicWords);
    }

    public List<String> getClues() {
        return List.copyOf(clues);
    }

    public List<String> getTestimonies() {
        return List.copyOf(testimonies);
    }

    public Optional<String> getSafeAddress() {
        return Optional.ofNullable(safeAddress);
    }

    Optional<String> firstMonsterHitPoints() {
        return Optional.ofNullable(firstMonsterHitPoints).map(String::valueOf);
    }

    Optional<String> lastPassword() {
        return Optional.ofNullable(lastPassword);
    }

    void addMagicWord(String word, String roomName) {
        magicWords.put(word, roomName);
    }

    void addClue(String clue) {
        clues.add(clue);
    }

    void recordConversation(Npc npc) {
        String line = npc.getName() + " : " + npc.getStatement();
        if (!testimonies.contains(line)) {
            testimonies.add(line);
        }
        lastPassword = npc.getPassword();
    }

    void recordMonster(Monster monster) {
        if (firstMonsterHitPoints == null) {
            firstMonsterHitPoints = monster.getHitPoints();
        }
    }

    void setSafeAddress(String address) {
        safeAddress = address;
    }
}

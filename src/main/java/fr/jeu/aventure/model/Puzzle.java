package fr.jeu.aventure.model;

import java.util.Optional;

/** Une énigme récompense soit un mot magique, soit l'adresse du coffre (énigme finale). */
public class Puzzle {
    private final int level;
    private final String question;
    private final AnswerRule rule;
    private final String magicWord;
    private final String safeAddress;
    private boolean solved;

    Puzzle(int level, String question, AnswerRule rule, String magicWord, String safeAddress) {
        this.level = level;
        this.question = question;
        this.rule = rule;
        this.magicWord = magicWord;
        this.safeAddress = safeAddress;
    }

    public int getLevel() {
        return level;
    }

    public String getQuestion() {
        return question;
    }

    public boolean isSolved() {
        return solved;
    }

    public Optional<String> getMagicWord() {
        return solved ? Optional.ofNullable(magicWord) : Optional.empty();
    }

    public Optional<String> getSafeAddress() {
        return solved ? Optional.ofNullable(safeAddress) : Optional.empty();
    }

    boolean attempt(String answer, Journal journal) {
        solved = rule.expectedAnswer(journal).map(expected -> Text.same(expected, answer)).orElse(false);
        return solved;
    }
}

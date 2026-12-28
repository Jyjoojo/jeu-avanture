package fr.jeu.aventure.model;

/** Indice écrit : son contenu est aussi recopié dans le journal. */
public class Clue extends Item {
    private final String text;

    Clue(String name, String text) {
        super(name, "Un feuillet annoté.", "Indice pour la quête finale.");
        this.text = text;
    }

    public String getText() {
        return text;
    }

    @Override
    void onPickUp(Player player) {
        super.onPickUp(player);
        player.getJournal().addClue(text);
    }
}

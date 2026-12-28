package fr.jeu.aventure.model;

/**
 * Personnage non joueur. Il peut mentir : la fiabilité n'est volontairement pas exposée,
 * aucune vue ne peut donc la révéler.
 */
public class Npc {
    private final String name;
    private final String password;
    private String statement = "";

    Npc(String name, String password) {
        this.name = name;
        this.password = password;
    }

    public String getName() {
        return name;
    }

    /** Mot personnel que le PNJ confie au joueur (utile à une énigme de mémoire). */
    public String getPassword() {
        return password;
    }

    public String getStatement() {
        return statement;
    }

    void setStatement(String statement) {
        this.statement = statement;
    }
}

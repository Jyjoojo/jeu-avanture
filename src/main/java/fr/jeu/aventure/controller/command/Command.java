package fr.jeu.aventure.controller.command;

/** Patron Commande : une action que le joueur peut demander par son nom. */
public interface Command {
    /**
     * @param argument le texte saisi après le nom de la commande, éventuellement vide
     * @return faux pour mettre fin au programme
     */
    boolean execute(String argument);
}

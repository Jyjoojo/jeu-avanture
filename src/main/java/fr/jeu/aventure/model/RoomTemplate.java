package fr.jeu.aventure.model;

/**
 * Données d'une salle disponible. Le symbole figure dans le décor ; la question porte sur un
 * détail observable ; monsterName est nul pour une salle sans monstre.
 */
record RoomTemplate(
        String name,
        String description,
        String environment,
        String symbol,
        String detailQuestion,
        String detailAnswer,
        String npcName,
        String npcPassword,
        String monsterName,
        int monsterHitPoints) {
}

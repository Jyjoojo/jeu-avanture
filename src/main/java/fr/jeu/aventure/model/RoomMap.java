package fr.jeu.aventure.model;

/** La carte révèle les noms des salles du parcours tiré au sort. */
public class RoomMap extends Item {
    RoomMap(String name) {
        super(name, "Un plan du domaine.", "Montre les salles du parcours.");
    }
}

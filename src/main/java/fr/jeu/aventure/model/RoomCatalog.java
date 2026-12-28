package fr.jeu.aventure.model;

import java.util.List;

/** Catalogue du contenu. Ajouter une salle intermédiaire = ajouter une entrée à MIDDLE. */
final class RoomCatalog {
    static final RoomTemplate FIRST = new RoomTemplate(
            "Hall d'entrée",
            "Le vestibule poussiéreux du domaine.",
            "Six statues de chevaliers entourent la pièce. Un blason représentant un lion domine la porte.",
            "lion", "Combien de statues entourent la pièce ?", "6",
            "Majordome", "aubade", "Rat géant", 2);

    static final List<RoomTemplate> MIDDLE = List.of(
            new RoomTemplate(
                    "Galerie des ombres",
                    "Un long couloir aux miroirs fissurés.",
                    "Un soleil est gravé sur le mur, au-dessus de sept miroirs.",
                    "soleil", "Combien y a-t-il de miroirs ?", "7",
                    "Portraitiste", "carmin", "Spectre", 3),
            new RoomTemplate(
                    "Atelier mécanique",
                    "Des engrenages tournent sans fin.",
                    "Une lune est peinte sur le mur. Cinq automates éteints sont alignés.",
                    "lune", "Combien d'automates sont alignés ?", "5",
                    "Horloger", "pendule", "Automate fou", 3),
            new RoomTemplate(
                    "Jardin intérieur",
                    "Un jardin couvert, à l'abandon.",
                    "Un serpent est sculpté sur le mur. Trois colonnes entourent une fontaine sèche.",
                    "serpent", "Combien de colonnes entourent la fontaine ?", "3",
                    "Jardinière", "lierre", null, 0),
            new RoomTemplate(
                    "Crypte des échos",
                    "Une voûte basse où tout murmure se répète.",
                    "Un corbeau est tracé à la craie sur le mur. Neuf bougies brûlent encore.",
                    "corbeau", "Combien de bougies brûlent ?", "9",
                    "Fossoyeur", "requiem", "Garde maudit", 4),
            new RoomTemplate(
                    "Observatoire",
                    "Une coupole ouverte sur les étoiles.",
                    "Une étoile est incrustée dans le mur. Un télescope pointe vers le nord.",
                    "etoile", "Dans quelle direction pointe le télescope ?", "nord",
                    "Astronome", "comete", null, 0));

    static final RoomTemplate LAST = new RoomTemplate(
            "Bibliothèque interdite",
            "La dernière salle, couverte de grimoires jusqu'au plafond.",
            "Une chouette empaillée veille sur les rayonnages.",
            "chouette", "", "",
            "Archiviste", "vélin", null, 0);

    private RoomCatalog() {
    }
}

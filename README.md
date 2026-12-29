# Jeu d'aventures

Vous avez un temps limité pour traverser cinq salles, trouver le coffre-fort et reconstituer
la phrase magique qui l'ouvre.

## Compiler et lancer

Prérequis : JDK 17+ et Maven 3.8+.

```bash
mvn clean package
java -jar target/jeu-avanture-1.0-SNAPSHOT.jar
```

Interface graphique (même jeu, mêmes règles) :

```bash
java -cp target/jeu-avanture-1.0-SNAPSHOT.jar fr.jeu.aventure.GuiApp
```

Les deux versions commencent par un accueil (histoire, but, règles) ; le temps ne démarre qu'ensuite.

La fenêtre affiche un plan du domaine (`PlanPanel`) : le pion du joueur, les portes fermées ou
ouvertes, les éléments rencontrés et le trésor à la victoire. On se déplace en cliquant sur une
salle voisine. Il faut « Observer » une salle pour en découvrir le contenu. Chaque événement s'affiche dans une fenêtre centrée (relisible par « Historique »).
Chaque combat est d'abord animé (un clic passe la scène), plus longuement contre le gardien du coffre.
Le bouton « Menu (pause) » arrête le temps et propose : reprendre, nouvelle partie (avec choix de la
difficulté), histoire et règles, historique, quitter.
Chaque objet a une fiche : bouton « ? » ou clic droit dans la salle, « Voir la
fiche » ou double-clic dans le sac.

## Commandes

| Commande | Action |
| --- | --- |
| `observer` | Décrire le lieu et afficher l'énigme |
| `avancer` / `reculer` | Changer de salle |
| `ramasser <objet>` | Mettre un objet dans le sac |
| `ramasser tout` | Ramasser tous les objets de la salle |
| `utiliser <objet>` | Ouvrir une porte avec une clé, lire la carte ou un indice |
| `parler <pnj>` | Interroger un personnage (il peut mentir) |
| `repondre <réponse>` | Répondre à l'énigme de la salle |
| `combattre` | Affronter le monstre ou le gardien |
| `ouvrir <phrase>` | Ouvrir le coffre-fort |
| `inventaire` / `journal` | Contenu du sac / ce que vous avez appris |
| `nouvelle [facile\|normal\|difficile]` | Recommencer depuis le début |
| `aide` / `quitter` | Aide / fin |

La casse et les accents sont ignorés.

## Règles précisées par rapport au cahier des charges

- Le temps est réel : 20, 15 ou 10 minutes selon la difficulté (normal par défaut). Son
  expiration est signalée aussitôt, même si le joueur ne tape rien.
- Un combat est gagné avec une arme et des munitions au moins égales aux points de vie du
  monstre ; ces munitions sont alors dépensées. Un combat perdu ne coûte qu'une vie.
- Chaque parcours tiré au sort contient les clés et les munitions nécessaires.
- L'énigme finale demande les symboles des trois salles intermédiaires, dans l'ordre.

## Architecture MVC

```text
src/main/java/fr/jeu/aventure/
├── model/        Règles et état. Aucun affichage, aucune saisie.
├── view/         GameView (contrat), ConsoleView (texte) et SwingView (graphique).
├── controller/   GameController (actions) et CommandInterpreter (saisie texte).
│   └── command/  Une classe par commande textuelle.
└── App.java, GuiApp.java   Assemblage console et graphique.
```

- La vue ou un test s'abonne au modèle par `GameListener` ; le modèle fonctionne aussi sans abonné.
- Le modèle signale des événements et des codes de refus : les messages sont écrits par la vue.
  Les descriptions, questions et propos des personnages font partie du contenu, donc du modèle.
- **Deux interfaces** : `SwingView` et `ConsoleView` implémentent `GameView` ; les boutons et les
  commandes texte aboutissent au même `GameController`.
- **Ajouter une salle** : un bloc dans `src/main/resources/salles.properties` et son identifiant
  dans `intermediaires`. **Un niveau** : une ligne dans
  `Difficulty`. **Un objet** : une sous-classe de `Item`.

## Patrons de conception

| Patron | Classes |
| --- | --- |
| Observateur | `GameListener`, `Game.addListener` |
| Façade | `Game` |
| État | `Location`, `InRoom`, `AtSafe` |
| Commande | `Command` et ses implémentations, `CommandInterpreter` |
| Stratégie | `AnswerRule` |
| Fabrique simple | `GameFactory` |

**Ajouter une commande** : une classe qui implémente `Command`, puis son enregistrement dans
`CommandInterpreter`.

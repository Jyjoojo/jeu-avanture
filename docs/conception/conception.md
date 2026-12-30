# Jeu d'aventures : dossier de conception

## Sommaire

1. Mise en œuvre de l'architecture MVC
2. Choix de conception
3. Diagrammes de classes logicielles
4. Diagrammes de séquence
5. Diagrammes d'états-transitions
6. Cohérence, limites et évolutions

## 1. Mise en œuvre de l'architecture MVC

L'application est écrite en Java. Elle se joue de deux façons, en console ou dans une fenêtre Swing, avec le même modèle et le même contrôleur.

![Figure 1. Paquetages et dépendances](img/01-paquetages.png)

*Figure 1. Paquetages et dépendances.*

### 1.1 Les classes du modèle

Le modèle (`fr.jeu.aventure.model`) contient les données et les règles du jeu. Il n'importe aucune classe de la vue ni du contrôleur.

| Rôle | Classes |
|---|---|
| Partie en cours | `Game`, `GameStatus`, `Refusal` |
| Lieu où se trouve le joueur | `Location`, `InRoom`, `AtSafe` |
| Joueur | `Player`, `Inventory`, `Journal` |
| Monde | `Room`, `Npc`, `Monster`, `Safe`, `Puzzle`, `AnswerRule` |
| Objets | `Item`, `Weapon`, `Ammunition`, `ExtraLife`, `Key`, `Clue`, `RoomMap` |
| Création d'une partie | `GameFactory`, `RoomCatalog`, `RoomTemplate`, `TestimonyWriter`, `Difficulty` |
| Communication vers l'extérieur | `GameListener` |
| Outil de comparaison de textes | `Text` |

### 1.2 Les vues

Les vues (`fr.jeu.aventure.view`) présentent l'état du jeu au joueur. Elles n'appliquent aucune règle.

| Classe | Rôle |
|---|---|
| `GameView` | contrat commun à toutes les vues |
| `ConsoleView` | vue textuelle |
| `SwingView` | fenêtre principale de l'interface graphique |
| `PlanPanel` | plan des salles et déplacement du joueur |
| `CombatScene` | animation d'un combat |
| `WelcomePanel` | écran d'accueil : histoire, nom, difficulté |
| `Introduction` | textes de présentation communs aux deux interfaces |

### 1.3 Les contrôleurs

Les contrôleurs (`fr.jeu.aventure.controller`) reçoivent les actions et les transmettent au modèle.

| Classe | Rôle |
|---|---|
| `GameController` | contrôleur principal : une méthode par action du joueur |
| `CommandInterpreter` | découpe une ligne saisie et choisit la commande (console) |
| `Command` et 14 classes `...Command` | une classe par mot de commande |
| `Countdown` | vérifie régulièrement le temps restant |

Deux classes, hors de ces trois paquetages, assemblent l'application : `App` (console) et `GuiApp` (fenêtre).

### 1.4 La communication entre les éléments

![Figure 2. Communication entre les trois parties](img/00-communication-mvc.png)

*Figure 2. Communication entre les trois parties.*

| De | Vers | Moyen |
|---|---|---|
| Vue graphique | Contrôleur | les boutons appellent les méthodes de `GameController` |
| Console | Contrôleur | `App` lit la ligne et la donne à `CommandInterpreter` |
| Contrôleur | Modèle | appel des méthodes publiques de `Game` |
| Modèle | Vue | événements de l'interface `GameListener` |
| Vue | Modèle | lecture de l'état (salle, inventaire, temps) |
| Contrôleur | Vue | demandes d'affichage de `GameView` (inventaire, journal, aide) |

Le modèle déclare lui-même l'interface `GameListener`. Il prévient ses abonnés sans connaître leur classe : on peut ajouter une vue sans le modifier.

Les vues lisent le modèle mais ne le modifient pas directement : toute action passe par le contrôleur. La vue et le contrôleur, eux, se connaissent mutuellement.

## 2. Choix de conception

### 2.1 Patrons de conception

| Patron | Classes | Problème résolu |
|---|---|---|
| Observateur | `Game`, `GameListener`, les vues | informer la vue sans que le modèle en dépende |
| État | `Location`, `InRoom`, `AtSafe` | une même action n'a pas le même effet dans une salle et au coffre |
| Commande | `Command` et ses réalisations | ajouter une commande sans modifier l'interpréteur au-delà d'une ligne |
| Stratégie | `AnswerRule` | chaque énigme calcule sa réponse à sa façon |
| Façade | `Game` | offrir un point d'entrée unique pour agir sur le modèle |
| Fabrique simple | `GameFactory` | construire une partie complète et toujours faisable |

### 2.2 Affectation des responsabilités

- **Expert** : la classe qui détient l'information fait le travail. `Inventory` compte les vies et les munitions, `Safe` vérifie la phrase, `Puzzle` juge une réponse.
- **Créateur** : `GameFactory` crée les salles, leur contenu et la partie ; `Room` contient ce qu'elle a reçu.
- **Contrôleur** : les événements venant du joueur sont traités par des classes dédiées, et non par les fenêtres.
- **Faible couplage** : le modèle ne dépend d'aucun autre paquetage.

### 2.3 Temps et accès concurrents

Le temps est vérifié par un fil d'exécution séparé. Les méthodes publiques de `Game` sont donc synchronisées.

## 3. Diagrammes de classes logicielles

Le diagramme est découpé par thème pour rester lisible. Les accesseurs et certains attributs sont omis. Visibilité : `+` public, `~` paquetage, `-` privé.

### 3.1 La partie et ses lieux

![Figure 3. La partie](img/02a-classes-partie.png)

*Figure 3. La partie.*

`Game` détient le parcours de cinq salles, le joueur, le coffre et le lieu courant. Elle délègue à `Location` les actions dont l'effet dépend du lieu.

### 3.2 Le joueur

![Figure 4. Le joueur](img/02b-classes-joueur.png)

*Figure 4. Le joueur.*

Le `Journal` retient ce que le joueur a vu et entendu. Certaines énigmes s'appuient sur ces souvenirs.

### 3.3 Les salles et le coffre

![Figure 5. Les salles et le coffre](img/02c-classes-salles.png)

*Figure 5. Les salles et le coffre.*

Un objet passe d'une salle, ou des récompenses d'un monstre, à l'inventaire. Ces liens sont donc des agrégations et non des compositions.

### 3.4 Les objets

![Figure 6. Les objets](img/03a-classes-objets.png)

*Figure 6. La hiérarchie des objets.*

Chaque sorte d'objet spécialise `Item` et redéfinit au besoin son effet au ramassage (`onPickUp`) ou à l'usage (`use`).

### 3.5 La création d'une partie

![Figure 7. Création d'une partie](img/03b-classes-creation.png)

*Figure 7. La création d'une partie.*

`RoomCatalog` lit le fichier `salles.properties` et le vérifie avant toute partie.

### 3.6 Le contrôleur

![Figure 8. Le contrôleur](img/04a-classes-controleur.png)

*Figure 8. Le contrôleur.*

`CommandInterpreter` ne sert qu'à la console. La fenêtre appelle directement `GameController`.

### 3.7 Les vues

![Figure 9. Les vues](img/04b-classes-vue.png)

*Figure 9. Les vues.*

`SwingView` réutilise les textes produits par `ConsoleView` : les deux interfaces annoncent les événements avec les mêmes mots.

## 4. Diagrammes de séquence

### 4.1 Démarrer une partie

![Figure 10. Démarrer une partie](img/05-seq-nouvelle-partie.png)

*Figure 10. Démarrer une partie.*

La partie est d'abord construite, puis la vue s'y abonne, puis elle démarre. La première salle est ainsi annoncée.

### 4.2 Une action à travers l'architecture MVC : ramasser un objet

![Figure 11. Ramasser un objet](img/06-seq-ramasser.png)

*Figure 11. L'action « ramasser Carte » en console.*

1. Le joueur saisit la commande ; `App` la lit.
2. Le **contrôleur** l'interprète (`CommandInterpreter`, `TakeCommand`, `GameController`).
3. Le **modèle** vérifie que l'action est permise, puis déplace l'objet de la salle vers l'inventaire.
4. Le modèle émet un événement et la **vue** l'affiche.

Le contrôleur n'affiche rien et la vue ne décide rien.

### 4.3 Combattre dans l'interface graphique

![Figure 12. Combattre](img/07-seq-combattre.png)

*Figure 12. Combattre un monstre.*

La fenêtre n'annonce le résultat qu'après l'action. Elle joue d'abord l'animation, pendant laquelle le temps est suspendu.

### 4.4 Répondre à une énigme

![Figure 13. Répondre à une énigme](img/08-seq-repondre.png)

*Figure 13. Répondre à une énigme.*

`Puzzle` demande la réponse attendue à sa règle (`AnswerRule`). Une réponse juste donne un mot magique ou, pour la dernière énigme, l'adresse du coffre.

### 4.5 Expiration du temps

![Figure 14. Expiration du temps](img/09-seq-temps.png)

*Figure 14. Expiration du temps.*

`Countdown` est un objet actif. La défaite est ainsi signalée sans attendre une action du joueur.

## 5. Diagrammes d'états-transitions

Deux classes ont un comportement qui dépend de leur état : la partie et la salle.

### 5.1 La partie

![Figure 15. États d'une partie](img/10-etats-partie.png)

*Figure 15. États d'une partie.*

L'indicateur d'historique `H` montre qu'une partie suspendue reprend là où elle était. Les actions refusées ne changent pas l'état et ne sont pas représentées. Recommencer crée un nouvel objet `Game`.

### 5.2 Une salle

![Figure 16. États d'une salle](img/11-etats-salle.png)

*Figure 16. États d'une salle.*

Une salle évolue selon quatre aspects indépendants, représentés par quatre automates en parallèle. Aucun ne revient en arrière.

## 6. Cohérence, limites et évolutions

### 6.1 Cohérence

Les diagrammes décrivent le code tel qu'il est : les classes et les opérations y portent les mêmes noms. Les opérations qui apparaissent dans les diagrammes de séquence figurent aussi dans les diagrammes de classes, et les événements des diagrammes d'états-transitions correspondent à des opérations de `Game`.

### 6.2 Limites

La pause n'existe que dans l'interface graphique : le modèle arrête le temps, mais c'est la fenêtre du menu qui empêche le joueur d'agir. Par ailleurs, les énigmes et la répartition des objets sont définies dans `GameFactory`, et non dans le fichier des salles. Enfin, un parcours compte toujours cinq salles.

### 6.3 Évolutions possibles

L'architecture permet plusieurs évolutions avec des modifications limitées. Une nouvelle salle s'ajoute dans le fichier `salles.properties`, sans toucher au code. Une nouvelle sorte d'objet demande une sous-classe d'`Item` et une modification de `GameFactory`. Pour une nouvelle commande, il suffit d'écrire une réalisation de `Command` et de l'enregistrer dans `CommandInterpreter`. Une autre interface peut être ajoutée en réalisant `GameView`, et un nouveau niveau de difficulté en complétant l'énumération `Difficulty`.

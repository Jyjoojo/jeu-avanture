# Bilan du projet

## Outils de modélisation

Nos diagrammes suivent la notation UML vue en cours. Ils sont écrits avec **PlantUML** : chaque diagramme est un petit fichier texte à partir duquel l'image est générée. Ce choix nous permet de corriger un diagramme rapidement quand le code change, sans tout redessiner.

## Difficultés rencontrées et solutions

**Partir de zéro.** La première difficulté a été de partir d'une page blanche : imaginer un jeu, rédiger un cahier des charges, puis le traduire en code. Nous avons avancé par étapes, en construisant d'abord un jeu jouable en mode texte avant de l'enrichir. Cette liberté a aussi été la partie la plus intéressante du projet, puisque nous pouvions décider nous-mêmes du fonctionnement de notre jeu.

**Penser l'interface.** Imaginer l'interface d'un jeu s'est révélé plus compliqué que prévu, d'autant que nous avons choisi Java Swing. Il fallait montrer le plan, le sac, les personnages et les événements sans noyer le joueur. Nous avons procédé par essais successifs : par exemple, les messages affichés sur le côté passaient inaperçus, nous les avons donc présentés dans des fenêtres au centre de l'écran.

**Séparer le jeu de son affichage.** Nous voulions un jeu qui fonctionne sans interface graphique et auquel on puisse l'ajouter ensuite. L'architecture MVC et le patron Observateur ont répondu à ce besoin : le modèle signale ce qui se passe, et chaque vue l'affiche à sa façon.

**Passer du cahier des charges au code.** Certaines phrases claires sur le papier l'étaient moins au moment de programmer, notamment l'ordre entre la phrase magique et l'adresse du coffre. Nous avons dû trancher et fixer une seule règle.

**Garder chaque partie gagnable.** Les salles intermédiaires étant tirées au hasard, il fallait que les clés, les munitions et les indices soient toujours accessibles. La création d'une partie a été confiée à une seule classe, qui place ces éléments selon des règles fixes, et des tests vérifient le résultat.

**Produire les diagrammes.** Le projet demandait un bon nombre de diagrammes, et leur réalisation nous a pris beaucoup de temps. Il fallait choisir ceux qui apportaient une information utile, puis les garder lisibles sur une page. Nous avons découpé les plus chargés par thème.

**Garder les diagrammes fidèles au code.** Le code a évolué au fil des essais. Nous avons donc établi les diagrammes à partir de la version actuelle, puis vérifié que les noms des classes et des opérations correspondaient.

## Ce que nous retenons

Ce projet nous a montré qu'une bonne séparation des responsabilités facilite vraiment les évolutions : l'interface graphique a pu être ajoutée sans réécrire les règles du jeu. Il nous a aussi appris qu'un cahier des charges précis fait gagner beaucoup de temps au moment de coder.

JEU D'AVENTURES - Projet de Génie Logiciel

PRÉREQUIS
  - JDK 17 ou supérieur
  - Apache Maven 3.8 ou supérieur
  - Une connexion Internet à la première compilation (téléchargement des dépendances Maven)
  Aucune base de données, aucun identifiant ni mot de passe.

COMPILER (les tests sont exécutés au passage)
  mvn clean package

LANCER
  java -jar target/jeu-avanture-1.0-SNAPSHOT.jar

LANCER L'INTERFACE GRAPHIQUE (après la compilation)
  java -cp target/jeu-avanture-1.0-SNAPSHOT.jar fr.jeu.aventure.GuiApp
  Se déplacer : cliquer sur une salle voisine du plan, ou Avancer / Reculer.
  Fiche d'un objet : bouton « ? » dans la salle, « Voir la fiche » dans le sac.

Au lancement, un accueil présente l'histoire et les règles (console : Entrée pour continuer).

TESTS SEULS
  mvn test

SI LES ACCENTS S'AFFICHENT MAL SOUS WINDOWS
  chcp 65001
  java -Dstdin.encoding=UTF-8 -Dstdout.encoding=UTF-8 -jar target/jeu-avanture-1.0-SNAPSHOT.jar

UTILISER SES PROPRES SALLES (facultatif)
  Copier src/main/resources/salles.properties, le modifier (UTF-8), puis :
  java -jar target/jeu-avanture-1.0-SNAPSHOT.jar mes-salles.properties

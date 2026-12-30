# Guide d'utilisation

## L'histoire en deux mots

Le vieil Aldemar a disparu en laissant sa fortune dans un coffre-fort dont personne ne connaît l'adresse. Il a éparpillé son secret dans les salles de son manoir, gardées par des monstres et habitées par d'anciens serviteurs. À vous de le reconstituer avant que le domaine ne se referme.

Pour gagner, il faut traverser cinq salles, réunir les quatre mots d'une phrase magique, trouver l'adresse du coffre, vous y rendre et l'ouvrir. Le tout avant la fin du temps.

## Lancer le jeu

Il vous faut Java 17 (ou plus récent) et Maven. Depuis le dossier du projet, compilez une première fois :

    mvn clean package

Puis choisissez votre façon de jouer. Avec la fenêtre graphique :

    java -cp target/jeu-avanture-1.0-SNAPSHOT.jar fr.jeu.aventure.GuiApp

Ou en mode texte, dans le terminal :

    java -jar target/jeu-avanture-1.0-SNAPSHOT.jar

Au démarrage, le jeu vous raconte l'histoire, puis vous demande votre nom. Dans la fenêtre, vous choisissez aussi la difficulté : vous aurez 20 minutes en facile, 15 en normal et 10 en difficile. En mode difficile, les monstres sont aussi plus coriaces et vous partez avec moins de ressources. En mode texte, la partie commence en normal.

## Comment se déroule une partie

**Commencez toujours par observer.** Tant que vous ne l'avez pas fait, vous ne voyez ni les objets, ni les personnages, ni l'énigme de la salle.

Ramassez ensuite ce que vous trouvez : une arme, des munitions, des clés, des fioles de vie, une carte, des notes. La carte vous donne le nom des salles que vous n'avez pas encore visitées, et les notes vous disent à quelle place va chaque mot magique.

Parlez aux personnages. Ils savent beaucoup de choses, mais méfiez-vous : ils ne disent pas tous la vérité.

Chaque salle a son énigme, de plus en plus difficile. Les quatre premières vous donnent chacune un mot, la dernière vous donne l'adresse du coffre. Certaines font appel à votre mémoire, alors soyez attentif aux détails que vous croisez.

Quand un monstre bloque la sortie, il vous faut une arme et au moins autant de munitions qu'il a de points de vie. Si vous ratez votre combat, vous perdez une vie. Sans vie en réserve, la partie est finie.

Certaines portes sont verrouillées. Placez-vous dans la salle qui précède, puis utilisez la bonne clé.

Arrivé au coffre, il reste un gardien à vaincre. Il ne vous restera plus qu'à prononcer la phrase magique, avec les mots dans le bon ordre.

## Jouer dans la fenêtre

Presque tout se fait à la souris :

| Pour... | Faites ceci |
|---|---|
| changer de salle | cliquez sur une salle voisine du plan, ou sur « Avancer » et « Reculer » |
| découvrir la salle | cliquez sur « Observer » |
| ramasser | cliquez sur l'objet, ou sur « Tout ramasser » |
| savoir à quoi sert un objet | cliquez sur « ? » dans la salle, ou « Voir la fiche » dans le sac |
| ouvrir une porte | sélectionnez la clé dans le sac, puis « Utiliser » |
| parler ou combattre | cliquez sur le personnage, ou sur « Combattre » |
| répondre à une énigme | écrivez votre réponse, puis « Répondre » |

Le journal, sur le côté, garde pour vous les mots obtenus, les indices et les témoignages. Inutile de prendre des notes.

Besoin d'une pause ? Le bouton « Menu » arrête le chronomètre. Vous pouvez alors reprendre, lancer une nouvelle partie, relire les règles, revoir l'historique ou quitter.

## Jouer en mode texte

Tapez une commande, puis appuyez sur Entrée.

| Commande | Effet |
|---|---|
| `observer` | découvrir la salle et son énigme |
| `avancer`, `reculer` | changer de salle |
| `ramasser <objet>`, `ramasser tout` | prendre un objet, ou tous |
| `utiliser <objet>` | utiliser une clé, ou lire la fiche d'un objet |
| `parler <personnage>` | écouter ce qu'il a à dire |
| `repondre <réponse>` | répondre à l'énigme |
| `combattre` | affronter le monstre |
| `ouvrir <phrase>` | prononcer la phrase magique devant le coffre |
| `inventaire`, `journal` | voir votre sac, relire vos notes |
| `nouvelle facile`, `nouvelle difficile` | recommencer avec un autre niveau |
| `aide` | revoir la liste des commandes |
| `quitter` | sortir du jeu |

Voici à quoi ressemblent les premiers instants :

    observer
    ramasser tout
    parler <nom du personnage>

Il n'y a pas de pause dans ce mode : le temps continue de tourner.

## Quelques conseils

- Observez, ramassez, parlez : faites-le dans chaque salle avant d'avancer.
- Recoupez les témoignages avec ce que vous voyez.
- Ne gaspillez pas de temps : le chronomètre ne vous attendra pas.

## En cas de souci

**Les accents s'affichent mal sous Windows.** Lancez ces deux commandes :

    chcp 65001

    java -Dstdin.encoding=UTF-8 -Dstdout.encoding=UTF-8 -jar target/jeu-avanture-1.0-SNAPSHOT.jar

**Le jeu refuse une action.** Lisez son message : la salle n'a peut-être pas été observée, un monstre barre le passage ou la porte est fermée.

**La partie est perdue ?** Recommencez : le parcours change d'une partie à l'autre.

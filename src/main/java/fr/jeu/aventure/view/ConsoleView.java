package fr.jeu.aventure.view;

import fr.jeu.aventure.model.Clue;
import fr.jeu.aventure.model.Game;
import fr.jeu.aventure.model.GameStatus;
import fr.jeu.aventure.model.Item;
import fr.jeu.aventure.model.Journal;
import fr.jeu.aventure.model.Monster;
import fr.jeu.aventure.model.Npc;
import fr.jeu.aventure.model.Puzzle;
import fr.jeu.aventure.model.Refusal;
import fr.jeu.aventure.model.Room;
import fr.jeu.aventure.model.RoomMap;

import java.io.PrintStream;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

/** Vue textuelle : traduit les événements du modèle en phrases. */
public class ConsoleView implements GameView {
    private final PrintStream out;

    public ConsoleView(PrintStream out) {
        this.out = out;
    }

    /** Histoire, but et règles, affichés au lancement. */
    public void showIntroduction() {
        out.println("=== LE TRÉSOR D'ALDEMAR ===\n");
        out.println(Introduction.STORY);
        out.println("\nVOTRE MISSION\n" + Introduction.GOAL);
        out.println("\nCOMMENT JOUER\n" + Introduction.RULES);
        out.println("\nTapez les commandes au clavier ; « aide » les rappelle à tout moment.");
        out.println("Durée selon la difficulté : " + Introduction.levels() + "\n");
    }

    @Override
    public void showHelp() {
        out.println("""
                Commandes :
                  observer              découvrir la salle et son énigme
                  avancer / reculer     changer de salle
                  ramasser <objet>      utiliser <objet>
                  ramasser tout
                  parler <pnj>          repondre <réponse>
                  combattre             ouvrir <phrase magique>
                  inventaire            journal
                  nouvelle [facile|normal|difficile]
                  aide                  quitter""");
    }

    @Override
    public void showStatus(Game game) {
        Duration left = game.getRemainingTime();
        out.printf("%n[%s | %s | temps restant %d:%02d]%n",
                game.getPlayer().getName(),
                game.isAtSafe() ? "Coffre-fort" : game.getCurrentRoom().getName(),
                left.toMinutes(), left.toSecondsPart());
    }

    @Override
    public void showInventory(Game game) {
        var bag = game.getPlayer().getInventory();
        out.println("Sac : " + (bag.getItems().isEmpty() ? "vide" : names(bag.getItems())));
        out.println("Munitions : " + bag.getAmmunition() + " | Vies supplémentaires : " + bag.getExtraLives());
    }

    @Override
    public void showJournal(Game game) {
        Journal journal = game.getPlayer().getJournal();
        out.println("Mots obtenus :");
        journal.getMagicWords().forEach((word, room) -> out.println("  " + word + " (" + room + ")"));
        out.println("Indices :");
        journal.getClues().forEach(clue -> out.println("  " + clue));
        out.println("Témoignages :");
        journal.getTestimonies().forEach(line -> out.println("  " + line));
        journal.getSafeAddress().ifPresent(a -> out.println("Adresse du coffre : " + a));
    }

    @Override
    public void showUnknownCommand(String command) {
        out.println("Commande inconnue : " + command + " (tapez « aide »).");
    }

    @Override
    public void roomEntered(Game game) {
        if (game.isAtSafe()) {
            out.println("Vous arrivez au " + game.getPlayer().getJournal().getSafeAddress().orElse("coffre")
                    + ". Le coffre-fort est là.");
            game.getSafe().getGuardian().ifPresent(this::printMonster);
        } else {
            out.println("Vous entrez dans : " + game.getCurrentRoom().getName() + ".");
            game.getCurrentRoom().getMonster().ifPresent(m -> out.println("Un monstre garde la sortie !"));
            if (!game.getCurrentRoom().isObserved()) {
                out.println("Observez la salle pour découvrir ce qu'elle contient.");
            }
        }
    }

    @Override
    public void roomObserved(Game game) {
        if (game.isAtSafe()) {
            out.println("Un coffre-fort scellé par une phrase magique.");
            game.getSafe().getGuardian().ifPresent(this::printMonster);
            return;
        }
        Room room = game.getCurrentRoom();
        out.println(room.getDescription());
        out.println(room.getEnvironment());
        out.println("Objets : " + (room.getItems().isEmpty() ? "aucun" : names(room.getItems())));
        out.println("Personnages : " + room.getNpcs().stream().map(Npc::getName).collect(Collectors.joining(", ")));
        out.println("Sorties : " + exits(game));
        room.getMonster().ifPresent(this::printMonster);
        Puzzle puzzle = room.getPuzzle();
        out.println(puzzle.isSolved()
                ? "Énigme résolue."
                : "Énigme (niveau " + puzzle.getLevel() + ") : " + puzzle.getQuestion());
    }

    @Override
    public void itemTaken(Item item) {
        out.println("Ramassé : " + item.getName() + " — " + item.getDescription());
        showClueText(item);
    }

    @Override
    public void npcSpoke(Npc npc) {
        out.println(npc.getName() + " : « " + npc.getStatement() + " »");
    }

    @Override
    public void doorUnlocked(Room destination) {
        out.println("La porte vers la salle suivante est ouverte.");
    }

    @Override
    public void itemExamined(Game game, Item item) {
        out.println(item.getName() + " : " + item.getUtility());
        if (item instanceof RoomMap) {
            out.println("Parcours : " + game.getRoute().stream().map(Room::getName).collect(Collectors.joining(" -> ")));
        }
        showClueText(item);
    }

    @Override
    public void puzzleSolved(Puzzle puzzle) {
        out.println("Bonne réponse !");
        puzzle.getMagicWord().ifPresent(w -> out.println("Vous obtenez le mot : " + w));
        puzzle.getSafeAddress().ifPresent(a ->
                out.println("Le coffre-fort se trouve au " + a + ". Avancez pour vous y rendre."));
    }

    @Override
    public void wrongAnswer() {
        out.println("Mauvaise réponse.");
    }

    @Override
    public void monsterDefeated(Monster monster, List<Item> rewards) {
        out.println(monster.getName() + " est vaincu.");
        if (!rewards.isEmpty()) {
            out.println("Récompense : " + names(rewards));
            rewards.forEach(this::showClueText);
        }
    }

    @Override
    public void combatLost(Monster monster, int livesLeft) {
        out.println(monster.getName() + " vous terrasse. Il vous faut une arme et au moins "
                + monster.getHitPoints() + " munitions.");
        out.println("Vies restantes : " + livesLeft);
    }

    @Override
    public void actionRefused(Refusal reason) {
        out.println(switch (reason) {
            case GAME_OVER -> "La partie est terminée. Tapez « nouvelle » pour recommencer.";
            case NOT_FOUND -> "Rien de tel ici.";
            case NO_EXIT -> "Aucun passage de ce côté.";
            case MONSTER_BLOCKS -> "Un monstre bloque le passage.";
            case DOOR_LOCKED -> "La porte est verrouillée. Il faut utiliser la bonne clé.";
            case USELESS_HERE -> "Cela ne sert à rien ici.";
            case ALREADY_SOLVED -> "Cette énigme est déjà résolue.";
            case NO_PUZZLE_HERE -> "Il n'y a pas d'énigme ici.";
            case NOTHING_TO_FIGHT -> "Il n'y a rien à combattre.";
            case NOT_AT_SAFE -> "Vous n'êtes pas devant le coffre-fort.";
            case GUARDIAN_BLOCKS -> "Le gardien vous barre l'accès au coffre.";
            case WRONG_PHRASE -> "Phrase incorrecte. Le coffre reste fermé.";
            case NOT_OBSERVED -> "Observez d'abord la salle.";
        });
    }

    @Override
    public void gameEnded(GameStatus status) {
        out.println();
        out.println(switch (status) {
            case WON -> "Le coffre s'ouvre : vous avez découvert le trésor. Victoire !";
            case LOST -> "Plus aucune vie : la partie est perdue.";
            case TIME_EXPIRED -> "Le temps est écoulé : la partie est perdue.";
            case IN_PROGRESS -> "";
        });
        out.println("Tapez « nouvelle » pour rejouer ou « quitter ».");
    }

    private void showClueText(Item item) {
        if (item instanceof Clue clue) {
            out.println(clue.getText());
        }
    }

    private void printMonster(Monster monster) {
        out.println("Monstre : " + monster.getName() + " (" + monster.getHitPoints() + " points de vie)");
    }

    private static String exits(Game game) {
        List<Room> route = game.getRoute();
        int index = route.indexOf(game.getCurrentRoom());
        String back = index > 0 ? "reculer (" + route.get(index - 1).getName() + ")  " : "";
        if (index < route.size() - 1) {
            Room next = route.get(index + 1);
            String name = game.isNameKnown(index + 1) ? next.getName() : "salle inconnue";
            return back + "avancer (" + name + (next.isLocked() ? ", verrouillée)" : ")");
        }
        return back + game.getPlayer().getJournal().getSafeAddress().map(a -> "avancer (" + a + ")").orElse("");
    }

    private static String names(List<Item> items) {
        return items.stream().map(Item::getName).collect(Collectors.joining(", "));
    }
}

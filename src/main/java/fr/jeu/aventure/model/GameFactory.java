package fr.jeu.aventure.model;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * Construit une partie : tire trois salles intermédiaires et garantit qu'elle reste gagnable
 * (clé placée avant sa porte, assez de munitions avant chaque monstre).
 */
public class GameFactory {
    private final Random random;
    private final Clock clock;

    private final RoomCatalog catalog;

    public GameFactory() {
        this(RoomCatalog.standard());
    }

    public GameFactory(RoomCatalog catalog) {
        this(catalog, new Random(), Clock.systemUTC());
    }

    public GameFactory(RoomCatalog catalog, Random random, Clock clock) {
        this.catalog = catalog;
        this.random = random;
        this.clock = clock;
    }

    public Game create(String playerName, Difficulty difficulty) {
        List<RoomTemplate> pool = new ArrayList<>(catalog.middle());
        Collections.shuffle(pool, random);
        List<RoomTemplate> templates = new ArrayList<>();
        templates.add(catalog.first());
        templates.addAll(pool.subList(0, 3));
        templates.add(catalog.last());

        List<Room> route = templates.stream().map(GameFactory::buildRoom).toList();

        List<String> phrase = catalog.phrases().get(random.nextInt(catalog.phrases().size()));
        List<String> wordOrder = new ArrayList<>(phrase);
        Collections.shuffle(wordOrder, random);

        addPuzzles(route, templates, wordOrder);
        addEquipment(route, templates, difficulty);
        addPositionClues(route, phrase, wordOrder);
        new TestimonyWriter(random).write(route, phrase, wordOrder);

        int guardianHitPoints = 3 + difficulty.monsterBonus();
        route.get(4).addItem(new Ammunition("Cartouches d'argent", guardianHitPoints));
        Safe safe = new Safe(new Monster("Golem du coffre", guardianHitPoints, List.of()), phrase);

        return new Game(new Player(playerName), route, safe, difficulty, clock);
    }

    private static Room buildRoom(RoomTemplate template) {
        Room room = new Room(template.name(), template.description(), template.environment());
        room.addNpc(new Npc(template.npcName(), template.npcPassword()));
        return room;
    }

    /** La difficulté croît avec la position : observation, puis mémoire de plus en plus lointaine. */
    private void addPuzzles(List<Room> route, List<RoomTemplate> templates, List<String> words) {
        RoomTemplate first = templates.get(0);
        route.get(0).setPuzzle(new Puzzle(1, first.detailQuestion(),
                fixed(first.detailAnswer()), words.get(0), null));
        route.get(1).setPuzzle(new Puzzle(2, "Quel symbole était sur le mur ou la porte de la salle précédente ?",
                fixed(first.symbol()), words.get(1), null));
        route.get(2).setPuzzle(new Puzzle(3, "Combien de points de vie possédait le premier monstre rencontré ?",
                Journal::firstMonsterHitPoints, words.get(2), null));
        route.get(3).setPuzzle(new Puzzle(4, "Quel mot personnel vous a confié le dernier PNJ à qui vous avez parlé ?",
                Journal::lastPassword, words.get(3), null));
        String symbols = templates.subList(1, 4).stream()
                .map(RoomTemplate::symbol).collect(Collectors.joining(" "));
        route.get(4).setPuzzle(new Puzzle(5,
                "Citez, dans l'ordre de votre passage, les symboles des trois salles intermédiaires.",
                fixed(symbols), null, catalog.addresses().get(random.nextInt(catalog.addresses().size()))));
    }

    private void addEquipment(List<Room> route, List<RoomTemplate> templates, Difficulty difficulty) {
        Room start = route.get(0);
        start.addItem(new Weapon("Pistolet", "Un vieux pistolet encore en état."));
        start.addItem(new RoomMap("Carte"));
        for (int i = 0; i < difficulty.startingLives(); i++) {
            start.addItem(new ExtraLife(i == 0 ? "Fiole de vie" : "Seconde fiole de vie"));
        }
        if (difficulty.spareAmmunition() > 0) {
            start.addItem(new Ammunition("Cartouches de réserve", difficulty.spareAmmunition()));
        }

        Key ironKey = new Key("Clé de fer");
        start.addItem(ironKey);
        route.get(1).lockWith(ironKey);
        Key goldKey = new Key("Clé dorée");
        route.get(3).lockWith(goldKey);

        for (int i = 0; i < 4; i++) {
            Room room = route.get(i);
            RoomTemplate template = templates.get(i);
            if (template.monsterName() == null) {
                if (i == 2) {
                    room.addItem(goldKey);
                }
                continue;
            }
            int hitPoints = template.monsterHitPoints() + difficulty.monsterBonus();
            room.addItem(new Ammunition("Cartouches", hitPoints));
            room.setMonster(new Monster(template.monsterName(), hitPoints, List.of(reward(i, goldKey, difficulty))));
        }
    }

    /** Chaque monstre vaincu récompense le joueur ; celui de la 3e salle détient la clé dorée. */
    private Item reward(int roomIndex, Key goldKey, Difficulty difficulty) {
        return switch (roomIndex) {
            case 0 -> new ExtraLife("Elixir du rat");
            case 1 -> new Clue("Carnet du chasseur",
                    "Le gardien du coffre a " + (3 + difficulty.monsterBonus()) + " points de vie.");
            case 2 -> goldKey;
            default -> new Ammunition("Cartouche perdue", 1);
        };
    }

    /** Trois positions fiables suffisent, la quatrième se déduit. Aucun mot n'est révélé. */
    private void addPositionClues(List<Room> route, List<String> phrase, List<String> words) {
        for (int i = 0; i < 3; i++) {
            String text = "Le mot gagné grâce à l'énigme de « " + route.get(i).getName()
                    + " » se place en position " + (phrase.indexOf(words.get(i)) + 1) + ".";
            route.get(i + 1).addItem(new Clue("Note " + (i + 1), text));
        }
    }

    private static AnswerRule fixed(String answer) {
        return journal -> java.util.Optional.of(answer);
    }
}

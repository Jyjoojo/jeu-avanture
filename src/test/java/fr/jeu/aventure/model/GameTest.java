package fr.jeu.aventure.model;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Le modèle est testé seul : aucune vue ni contrôleur. */
class GameTest {

    private static final class MutableClock extends Clock {
        private Instant now = Instant.parse("2026-01-01T00:00:00Z");

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }

    private static final class Recorder implements GameListener {
        private final List<Refusal> refusals = new ArrayList<>();

        @Override
        public void actionRefused(Refusal reason) {
            refusals.add(reason);
        }
    }

    private static final RoomCatalog CATALOG = RoomCatalog.standard();

    private final MutableClock clock = new MutableClock();

    private Game newGame(long seed, Difficulty difficulty) {
        return new GameFactory(CATALOG, new Random(seed), clock).create("Test", difficulty);
    }

    private static void takeAll(Game game) {
        game.getCurrentRoom().getItems().forEach(item -> game.take(item.getName()));
    }

    private static void useKeys(Game game) {
        game.getPlayer().getInventory().getItems().stream()
                .filter(Key.class::isInstance)
                .forEach(key -> game.use(key.getName()));
    }

    /** Joue une partie en n'utilisant que ce qu'un joueur peut voir ou a mémorisé. */
    private static void playUntilSafe(Game game) {
        String firstHitPoints = String.valueOf(game.getCurrentRoom().getMonster().orElseThrow().getHitPoints());
        String password = "";
        List<String> symbols = new ArrayList<>();
        List<RoomTemplate> templates = new ArrayList<>(CATALOG.middle());
        templates.add(CATALOG.first());

        for (int i = 0; i < 5; i++) {
            game.observe();
            takeAll(game);
            for (Npc npc : game.getCurrentRoom().getNpcs()) {
                game.talkTo(npc.getName());
                password = npc.getPassword();
            }
            if (game.getCurrentRoom().getMonster().isPresent()) {
                game.fight();
                takeAll(game);
            }
            String name = game.getCurrentRoom().getName();
            RoomTemplate template = templates.stream().filter(t -> t.name().equals(name)).findFirst().orElse(null);
            String answer = switch (i) {
                case 0 -> template.detailAnswer();
                case 1 -> CATALOG.first().symbol();
                case 2 -> firstHitPoints;
                case 3 -> password;
                default -> String.join(" ", symbols);
            };
            if (i >= 1 && i <= 3) {
                symbols.add(template.symbol());
            }
            game.answer(answer);
            assertTrue(game.getCurrentRoom().getPuzzle().isSolved(), "énigme " + (i + 1));
            useKeys(game);
            game.moveForward();
        }
        assertTrue(game.isAtSafe());
    }

    private static String rebuildPhrase(Game game) {
        List<String> words = new ArrayList<>(game.getPlayer().getJournal().getMagicWords().keySet());
        List<String> rooms = new ArrayList<>(game.getPlayer().getJournal().getMagicWords().values());
        String[] phrase = new String[4];
        for (String clue : game.getPlayer().getJournal().getClues()) {
            for (int i = 0; i < rooms.size(); i++) {
                if (clue.contains("« " + rooms.get(i) + " »")) {
                    int position = Integer.parseInt(clue.replaceAll(".*position (\\d).*", "$1"));
                    phrase[position - 1] = words.get(i);
                }
            }
        }
        for (String word : words) {
            if (!java.util.Arrays.asList(phrase).contains(word)) {
                for (int i = 0; i < 4; i++) {
                    if (phrase[i] == null) {
                        phrase[i] = word;
                    }
                }
            }
        }
        return String.join(" ", phrase);
    }

    @Test
    void everyGeneratedRouteCanBeWonAtEveryDifficulty() {
        for (Difficulty difficulty : Difficulty.values()) {
            for (int seed = 0; seed < 300; seed++) {
                Game game = newGame(seed, difficulty);
                playUntilSafe(game);
                game.fight();
                game.openSafe(rebuildPhrase(game));
                assertEquals(GameStatus.WON, game.getStatus(), difficulty + " graine " + seed);
            }
        }
    }

    @Test
    void routeHasFiveDistinctRoomsWithFixedEnds() {
        Game game = newGame(1, Difficulty.NORMAL);

        assertEquals(5, game.getRoute().stream().map(Room::getName).distinct().count());
        assertEquals(CATALOG.first().name(), game.getRoute().get(0).getName());
        assertEquals(CATALOG.last().name(), game.getRoute().get(4).getName());
    }

    @Test
    void lockedDoorNeedsItsKey() {
        Game game = newGame(1, Difficulty.NORMAL);
        Recorder recorder = new Recorder();
        game.addListener(recorder);
        game.observe();
        takeAll(game);
        game.fight();

        game.moveForward();
        assertEquals(List.of(Refusal.DOOR_LOCKED), recorder.refusals);

        game.use("cle de fer");
        game.moveForward();
        assertEquals(game.getRoute().get(1), game.getCurrentRoom());
    }

    @Test
    void lostFightCostsALifeAndKeepsTheRestThenEndsTheGame() {
        Game game = newGame(2, Difficulty.NORMAL);
        game.observe();
        game.take("Fiole de vie");
        game.take("Cartouches de réserve");

        game.fight();
        assertEquals(GameStatus.IN_PROGRESS, game.getStatus());
        assertEquals(0, game.getPlayer().getInventory().getExtraLives());
        assertEquals(1, game.getPlayer().getInventory().getAmmunition());
        assertTrue(game.getCurrentRoom().getMonster().isPresent());

        game.fight();
        assertEquals(GameStatus.LOST, game.getStatus());
    }

    @Test
    void gameIsLostWhenTimeRunsOut() {
        Game game = newGame(3, Difficulty.NORMAL);
        clock.now = clock.now.plus(Duration.ofMinutes(15));

        game.take("Pistolet");

        assertEquals(GameStatus.TIME_EXPIRED, game.getStatus());
        assertTrue(game.getPlayer().getInventory().getItems().isEmpty());
    }

    @Test
    void timeSpentInPauseIsNotCounted() {
        Game game = newGame(3, Difficulty.NORMAL);
        game.pause();
        clock.now = clock.now.plus(Duration.ofHours(1));
        assertEquals(GameStatus.IN_PROGRESS, game.getStatus());

        game.resume();
        assertEquals(Duration.ofMinutes(15), game.getRemainingTime());
    }

    @Test
    void wrongPhraseKeepsTheSafeClosed() {
        Game game = newGame(4, Difficulty.NORMAL);
        playUntilSafe(game);
        game.fight();

        game.openSafe("au hasard");

        assertEquals(GameStatus.IN_PROGRESS, game.getStatus());
        assertFalse(game.getSafe().getGuardian().isPresent());
    }

    @Test
    void actionsDependOnWhereThePlayerIs() {
        Game game = newGame(4, Difficulty.NORMAL);
        Recorder recorder = new Recorder();
        game.addListener(recorder);

        game.openSafe("peu importe");
        playUntilSafe(game);
        game.answer("lion");
        game.moveForward();
        game.moveBack();

        assertEquals(Refusal.NOT_AT_SAFE, recorder.refusals.get(0));
        assertTrue(recorder.refusals.contains(Refusal.NO_PUZZLE_HERE));
        assertTrue(recorder.refusals.contains(Refusal.NO_EXIT));
        assertFalse(game.isAtSafe());
        assertEquals(game.getRoute().get(4), game.getCurrentRoom());
    }

    @Test
    void roomMustBeObservedBeforeItsContentIsUsable() {
        Game game = newGame(1, Difficulty.NORMAL);
        Recorder recorder = new Recorder();
        game.addListener(recorder);

        game.take("Pistolet");
        game.talkTo("Majordome");
        game.answer("6");
        assertEquals(List.of(Refusal.NOT_OBSERVED, Refusal.NOT_OBSERVED, Refusal.NOT_OBSERVED), recorder.refusals);
        assertFalse(game.getCurrentRoom().getPuzzle().isSolved());

        game.observe();
        game.takeAll();
        assertTrue(game.getPlayer().getInventory().hasWeapon());
        assertTrue(game.getCurrentRoom().getItems().isEmpty());
    }

    @Test
    void charactersTalkAboutDifferentSubjects() {
        for (int seed = 0; seed < 100; seed++) {
            Game game = newGame(seed, Difficulty.NORMAL);
            String all = game.getRoute().stream()
                    .flatMap(room -> room.getNpcs().stream())
                    .map(Npc::getStatement)
                    .collect(java.util.stream.Collectors.joining(" "));

            for (String subject : List.of(CATALOG.last().name(), "clé dorée", "points de vie", "dernière énigme", "position")) {
                assertTrue(all.contains(subject), subject + " absent, graine " + seed);
            }
        }
    }

    @Test
    void charactersNameTheLastRoomOfTheRoomFile() throws java.io.IOException {
        String file;
        try (var in = GameTest.class.getResourceAsStream("/salles.properties")) {
            file = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8)
                    .replace("Bibliothèque interdite", "Tour du guet");
        }
        RoomCatalog custom = RoomCatalog.read(new java.io.StringReader(file));
        String all = new GameFactory(custom, new Random(1), clock).create("Test", Difficulty.NORMAL)
                .getRoute().stream()
                .flatMap(room -> room.getNpcs().stream())
                .map(Npc::getStatement)
                .collect(java.util.stream.Collectors.joining(" "));

        assertTrue(all.contains("Juste avant « Tour du guet »"));
        assertFalse(all.toLowerCase().contains("bibliothèque"));
    }

    @Test
    void roomNamesStayUnknownUntilVisitedOrMapped() {
        Game game = newGame(1, Difficulty.NORMAL);
        assertTrue(game.isNameKnown(0));
        assertFalse(game.isNameKnown(1));

        game.observe();
        game.take("Carte");

        assertTrue(game.isNameKnown(4));
    }

    @Test
    void invalidRoomFileIsRejectedWithItsReason() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> RoomCatalog.read(new java.io.StringReader("depart=hall")));

        assertTrue(error.getMessage().contains("hall.nom"));
    }
}

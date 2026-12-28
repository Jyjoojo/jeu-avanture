package fr.jeu.aventure.controller;

import fr.jeu.aventure.model.Difficulty;
import fr.jeu.aventure.model.GameFactory;
import fr.jeu.aventure.model.RoomCatalog;
import fr.jeu.aventure.view.ConsoleView;
import org.junit.jupiter.api.Test;

import java.io.PrintStream;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertTrue;

class CountdownTest {

    @Test
    void signalsExpiryWithoutAnyCommand() throws InterruptedException {
        Instant[] now = {Instant.parse("2026-01-01T00:00:00Z")};
        Clock clock = new Clock() {
            @Override
            public Instant instant() {
                synchronized (now) {
                    return now[0];
                }
            }

            @Override
            public ZoneId getZone() {
                return ZoneOffset.UTC;
            }

            @Override
            public Clock withZone(ZoneId zone) {
                return this;
            }
        };
        CountDownLatch ended = new CountDownLatch(1);
        ConsoleView view = new ConsoleView(new PrintStream(PrintStream.nullOutputStream())) {
            @Override
            public void gameEnded(fr.jeu.aventure.model.GameStatus status) {
                ended.countDown();
            }
        };
        GameController controller = new GameController(
                new GameFactory(RoomCatalog.standard(), new Random(1), clock), view, "Test");
        controller.newGame(Difficulty.NORMAL);

        try (Countdown countdown = new Countdown(controller, Duration.ofMillis(10))) {
            synchronized (now) {
                now[0] = now[0].plus(Duration.ofHours(1));
            }
            assertTrue(ended.await(5, TimeUnit.SECONDS));
        }
    }
}

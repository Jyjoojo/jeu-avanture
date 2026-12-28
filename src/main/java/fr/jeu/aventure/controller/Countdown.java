package fr.jeu.aventure.controller;

import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Surveille le temps de la partie pendant que le joueur réfléchit, pour que la défaite soit
 * signalée sans attendre sa prochaine commande. Réutilisable par une interface graphique.
 */
public class Countdown implements AutoCloseable {
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(task -> {
        Thread thread = new Thread(task, "compte-a-rebours");
        thread.setDaemon(true);
        return thread;
    });

    public Countdown(GameController controller, Duration period) {
        long millis = period.toMillis();
        scheduler.scheduleWithFixedDelay(controller::checkTime, millis, millis, TimeUnit.MILLISECONDS);
    }

    @Override
    public void close() {
        scheduler.shutdownNow();
    }
}

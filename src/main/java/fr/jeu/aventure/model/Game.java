package fr.jeu.aventure.model;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Façade du modèle : une partie et toutes les actions possibles. Elle fonctionne sans aucune
 * interface ; les vues éventuelles s'abonnent avec {@link #addListener}. Ses méthodes publiques
 * sont synchronisées : la minuterie peut vérifier le temps pendant que le joueur agit.
 */
public class Game {
    private final Player player;
    private final List<Room> route;
    private final Safe safe;
    private final Clock clock;
    private Instant deadline;
    private Instant pausedAt;
    private final List<GameListener> listeners = new ArrayList<>();
    private Location location = new InRoom(0);
    private GameStatus status = GameStatus.IN_PROGRESS;
    private int furthestRoom;
    private boolean safeReached;

    Game(Player player, List<Room> route, Safe safe, Difficulty difficulty, Clock clock) {
        this.player = player;
        this.route = List.copyOf(route);
        this.safe = safe;
        this.clock = clock;
        this.deadline = clock.instant().plus(difficulty.timeLimit());
    }

    public synchronized void addListener(GameListener listener) {
        listeners.add(listener);
    }

    public synchronized Player getPlayer() {
        return player;
    }

    public synchronized List<Room> getRoute() {
        return route;
    }

    /** Salle actuelle ; au coffre-fort, c'est la dernière salle quittée. */
    public synchronized Room getCurrentRoom() {
        return route.get(location.roomIndex());
    }

    public synchronized boolean isAtSafe() {
        return location.isSafe();
    }

    /** Vrai si le joueur est déjà entré dans la salle de ce rang du parcours (0 = la première). */
    public synchronized boolean isVisited(int roomIndex) {
        return roomIndex <= furthestRoom;
    }

    /**
     * Vrai si le joueur connaît le nom de la salle : il y est entré ou il porte la carte.
     * Toutes les vues appliquent ainsi la même règle.
     */
    public synchronized boolean isNameKnown(int roomIndex) {
        return isVisited(roomIndex)
                || player.getInventory().getItems().stream().anyMatch(RoomMap.class::isInstance);
    }

    public synchronized boolean isSafeReached() {
        return safeReached;
    }

    public synchronized Safe getSafe() {
        return safe;
    }

    public synchronized GameStatus getStatus() {
        checkTime();
        return status;
    }

    public synchronized Duration getRemainingTime() {
        Instant now = pausedAt != null ? pausedAt : clock.instant();
        Duration left = Duration.between(now, deadline);
        return left.isNegative() ? Duration.ZERO : left;
    }

    /** Arrête le décompte du temps jusqu'à {@link #resume}. */
    public synchronized void pause() {
        checkTime();
        if (status == GameStatus.IN_PROGRESS && pausedAt == null) {
            pausedAt = clock.instant();
        }
    }

    /** Repousse l'échéance de la durée passée en pause. */
    public synchronized void resume() {
        if (pausedAt != null) {
            deadline = deadline.plus(Duration.between(pausedAt, clock.instant()));
            pausedAt = null;
        }
    }

    /** Annonce le lieu de départ aux vues abonnées, sans rien en révéler. */
    public synchronized void start() {
        notifyListeners(l -> l.roomEntered(this));
    }

    /** Découvre le contenu de la salle : nécessaire pour ramasser, parler ou répondre. */
    public synchronized void observe() {
        if (canAct()) {
            if (!location.isSafe()) {
                getCurrentRoom().markObserved();
            }
            location.monster(this).ifPresent(player.getJournal()::recordMonster);
            notifyListeners(l -> l.roomObserved(this));
        }
    }

    public synchronized void moveForward() {
        if (canAct()) {
            location.moveForward(this);
        }
    }

    public synchronized void moveBack() {
        if (canAct()) {
            location.moveBack(this);
        }
    }

    public synchronized void take(String itemName) {
        if (canAct()) {
            location.take(this, itemName);
        }
    }

    /** Ramasse d'un coup tous les objets de la salle observée. */
    public synchronized void takeAll() {
        if (!canAct()) {
            return;
        }
        Room room = getCurrentRoom();
        if (!location.isSafe() && !room.isObserved()) {
            refuse(Refusal.NOT_OBSERVED);
        } else if (location.isSafe() || room.getItems().isEmpty()) {
            refuse(Refusal.NOT_FOUND);
        } else {
            room.getItems().forEach(item -> location.take(this, item.getName()));
        }
    }

    public synchronized void use(String itemName) {
        if (canAct()) {
            player.getInventory().find(itemName)
                    .ifPresentOrElse(item -> item.use(this), () -> refuse(Refusal.NOT_FOUND));
        }
    }

    public synchronized void talkTo(String npcName) {
        if (canAct()) {
            location.talkTo(this, npcName);
        }
    }

    public synchronized void answer(String answer) {
        if (canAct()) {
            location.answer(this, answer);
        }
    }

    /**
     * Combat : il faut une arme et au moins autant de munitions que de points de vie.
     * En cas d'échec, une vie est consommée et rien d'autre ne change ; sans vie, la partie est perdue.
     */
    public synchronized void fight() {
        if (!canAct()) {
            return;
        }
        Optional<Monster> target = location.monster(this);
        if (target.isEmpty()) {
            refuse(Refusal.NOTHING_TO_FIGHT);
            return;
        }
        Monster monster = target.get();
        player.getJournal().recordMonster(monster);
        Inventory bag = player.getInventory();
        if (bag.hasWeapon() && bag.getAmmunition() >= monster.getHitPoints()) {
            bag.spendAmmunition(monster.getHitPoints());
            List<Item> rewards = monster.defeat();
            rewards.forEach(item -> item.onPickUp(player));
            notifyListeners(l -> l.monsterDefeated(monster, rewards));
        } else if (bag.consumeLife()) {
            notifyListeners(l -> l.combatLost(monster, bag.getExtraLives()));
        } else {
            notifyListeners(l -> l.combatLost(monster, 0));
            end(GameStatus.LOST);
        }
    }

    public synchronized void openSafe(String phrase) {
        if (canAct()) {
            location.openSafe(this, phrase);
        }
    }

    /** Termine la partie si le temps est écoulé ; une interface à minuterie peut l'appeler. */
    public synchronized void checkTime() {
        if (status == GameStatus.IN_PROGRESS && getRemainingTime().isZero()) {
            end(GameStatus.TIME_EXPIRED);
        }
    }

    void unlockDoor(Key key) {
        location.unlockDoor(this, key);
    }

    void enter(Location destination) {
        location = destination;
        furthestRoom = Math.max(furthestRoom, destination.roomIndex());
        safeReached |= destination.isSafe();
        notifyListeners(l -> l.roomEntered(this));
    }

    void notifyListeners(Consumer<GameListener> event) {
        listeners.forEach(event);
    }

    private boolean canAct() {
        checkTime();
        if (status != GameStatus.IN_PROGRESS) {
            refuse(Refusal.GAME_OVER);
            return false;
        }
        return true;
    }

    void refuse(Refusal reason) {
        notifyListeners(l -> l.actionRefused(reason));
    }

    void end(GameStatus result) {
        status = result;
        notifyListeners(l -> l.gameEnded(result));
    }
}

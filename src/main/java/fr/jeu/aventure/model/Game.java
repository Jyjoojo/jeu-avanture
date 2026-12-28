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
 * interface ; les vues éventuelles s'abonnent avec {@link #addListener}.
 */
public class Game {
    private final Player player;
    private final List<Room> route;
    private final Safe safe;
    private final Clock clock;
    private final Instant deadline;
    private final List<GameListener> listeners = new ArrayList<>();
    private int position;
    private boolean atSafe;
    private GameStatus status = GameStatus.IN_PROGRESS;

    Game(Player player, List<Room> route, Safe safe, Difficulty difficulty, Clock clock) {
        this.player = player;
        this.route = List.copyOf(route);
        this.safe = safe;
        this.clock = clock;
        this.deadline = clock.instant().plus(difficulty.timeLimit());
    }

    public void addListener(GameListener listener) {
        listeners.add(listener);
    }

    public Player getPlayer() {
        return player;
    }

    public List<Room> getRoute() {
        return route;
    }

    /** Salle actuelle ; au coffre-fort, c'est la dernière salle quittée. */
    public Room getCurrentRoom() {
        return route.get(position);
    }

    public boolean isAtSafe() {
        return atSafe;
    }

    public Safe getSafe() {
        return safe;
    }

    public GameStatus getStatus() {
        checkTime();
        return status;
    }

    public Duration getRemainingTime() {
        Duration left = Duration.between(clock.instant(), deadline);
        return left.isNegative() ? Duration.ZERO : left;
    }

    public void observe() {
        if (canAct()) {
            monsterInSight().ifPresent(player.getJournal()::recordMonster);
            notifyListeners(l -> l.roomObserved(this));
        }
    }

    public void moveForward() {
        if (!canAct()) {
            return;
        }
        if (atSafe) {
            refuse(Refusal.NO_EXIT);
            return;
        }
        Room room = getCurrentRoom();
        if (room.getMonster().isPresent()) {
            player.getJournal().recordMonster(room.getMonster().get());
            refuse(Refusal.MONSTER_BLOCKS);
        } else if (position < route.size() - 1) {
            if (route.get(position + 1).isLocked()) {
                refuse(Refusal.DOOR_LOCKED);
                return;
            }
            position++;
            notifyListeners(l -> l.roomEntered(this));
        } else if (player.getJournal().getSafeAddress().isPresent()) {
            atSafe = true;
            notifyListeners(l -> l.roomEntered(this));
        } else {
            refuse(Refusal.NO_EXIT);
        }
    }

    public void moveBack() {
        if (!canAct()) {
            return;
        }
        if (atSafe) {
            atSafe = false;
        } else if (position > 0) {
            position--;
        } else {
            refuse(Refusal.NO_EXIT);
            return;
        }
        notifyListeners(l -> l.roomEntered(this));
    }

    public void take(String itemName) {
        if (!canAct()) {
            return;
        }
        Room room = getCurrentRoom();
        Optional<Item> found = atSafe ? Optional.empty()
                : room.getItems().stream().filter(i -> Text.same(i.getName(), itemName)).findFirst();
        if (found.isEmpty()) {
            refuse(Refusal.NOT_FOUND);
            return;
        }
        Item item = found.get();
        room.removeItem(item);
        item.onPickUp(player);
        notifyListeners(l -> l.itemTaken(item));
    }

    public void use(String itemName) {
        if (canAct()) {
            player.getInventory().find(itemName)
                    .ifPresentOrElse(item -> item.use(this), () -> refuse(Refusal.NOT_FOUND));
        }
    }

    public void talkTo(String npcName) {
        if (!canAct()) {
            return;
        }
        Optional<Npc> found = atSafe ? Optional.empty()
                : getCurrentRoom().getNpcs().stream().filter(n -> Text.same(n.getName(), npcName)).findFirst();
        if (found.isEmpty()) {
            refuse(Refusal.NOT_FOUND);
            return;
        }
        player.getJournal().recordConversation(found.get());
        notifyListeners(l -> l.npcSpoke(found.get()));
    }

    public void answer(String answer) {
        if (!canAct()) {
            return;
        }
        if (atSafe) {
            refuse(Refusal.NO_PUZZLE_HERE);
            return;
        }
        Room room = getCurrentRoom();
        Puzzle puzzle = room.getPuzzle();
        if (puzzle.isSolved()) {
            refuse(Refusal.ALREADY_SOLVED);
        } else if (!puzzle.attempt(answer, player.getJournal())) {
            notifyListeners(GameListener::wrongAnswer);
        } else {
            puzzle.getMagicWord().ifPresent(w -> player.getJournal().addMagicWord(w, room.getName()));
            puzzle.getSafeAddress().ifPresent(player.getJournal()::setSafeAddress);
            notifyListeners(l -> l.puzzleSolved(puzzle));
        }
    }

    /**
     * Combat : il faut une arme et au moins autant de munitions que de points de vie.
     * En cas d'échec, une vie est consommée et rien d'autre ne change ; sans vie, la partie est perdue.
     */
    public void fight() {
        if (!canAct()) {
            return;
        }
        Optional<Monster> target = monsterInSight();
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

    public void openSafe(String phrase) {
        if (!canAct()) {
            return;
        }
        if (!atSafe) {
            refuse(Refusal.NOT_AT_SAFE);
        } else if (safe.getGuardian().isPresent()) {
            refuse(Refusal.GUARDIAN_BLOCKS);
        } else if (!safe.opensWith(phrase)) {
            refuse(Refusal.WRONG_PHRASE);
        } else {
            end(GameStatus.WON);
        }
    }

    /** Termine la partie si le temps est écoulé ; une interface à minuterie peut l'appeler. */
    public void checkTime() {
        if (status == GameStatus.IN_PROGRESS && getRemainingTime().isZero()) {
            end(GameStatus.TIME_EXPIRED);
        }
    }

    void unlockDoor(Key key) {
        Optional<Room> destination = adjacentRooms().stream().filter(r -> r.unlockWith(key)).findFirst();
        if (destination.isEmpty()) {
            refuse(Refusal.USELESS_HERE);
            return;
        }
        player.getInventory().remove(key);
        notifyListeners(l -> l.doorUnlocked(destination.get()));
    }

    void notifyListeners(Consumer<GameListener> event) {
        listeners.forEach(event);
    }

    private List<Room> adjacentRooms() {
        if (atSafe || position == route.size() - 1) {
            return List.of();
        }
        return List.of(route.get(position + 1));
    }

    private Optional<Monster> monsterInSight() {
        return atSafe ? safe.getGuardian() : getCurrentRoom().getMonster();
    }

    private boolean canAct() {
        checkTime();
        if (status != GameStatus.IN_PROGRESS) {
            refuse(Refusal.GAME_OVER);
            return false;
        }
        return true;
    }

    private void refuse(Refusal reason) {
        notifyListeners(l -> l.actionRefused(reason));
    }

    private void end(GameStatus result) {
        status = result;
        notifyListeners(l -> l.gameEnded(result));
    }
}

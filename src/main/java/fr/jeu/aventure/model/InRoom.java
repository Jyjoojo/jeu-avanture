package fr.jeu.aventure.model;

import java.util.Optional;

/** État « dans une salle ». */
record InRoom(int roomIndex) implements Location {

    private Room room(Game game) {
        return game.getRoute().get(roomIndex);
    }

    private Optional<Room> nextRoom(Game game) {
        return roomIndex < game.getRoute().size() - 1
                ? Optional.of(game.getRoute().get(roomIndex + 1))
                : Optional.empty();
    }

    @Override
    public Optional<Monster> monster(Game game) {
        return room(game).getMonster();
    }

    @Override
    public void moveForward(Game game) {
        Optional<Monster> guard = monster(game);
        Optional<Room> next = nextRoom(game);
        if (guard.isPresent()) {
            game.getPlayer().getJournal().recordMonster(guard.get());
            game.refuse(Refusal.MONSTER_BLOCKS);
        } else if (next.isPresent()) {
            if (next.get().isLocked()) {
                game.refuse(Refusal.DOOR_LOCKED);
            } else {
                game.enter(new InRoom(roomIndex + 1));
            }
        } else if (game.getPlayer().getJournal().getSafeAddress().isPresent()) {
            game.enter(new AtSafe(roomIndex));
        } else {
            game.refuse(Refusal.NO_EXIT);
        }
    }

    @Override
    public void moveBack(Game game) {
        if (roomIndex == 0) {
            game.refuse(Refusal.NO_EXIT);
        } else {
            game.enter(new InRoom(roomIndex - 1));
        }
    }

    @Override
    public void take(Game game, String itemName) {
        Room room = room(game);
        if (!room.isObserved()) {
            game.refuse(Refusal.NOT_OBSERVED);
            return;
        }
        room.getItems().stream()
                .filter(item -> Text.same(item.getName(), itemName))
                .findFirst()
                .ifPresentOrElse(item -> {
                    room.removeItem(item);
                    item.onPickUp(game.getPlayer());
                    game.notifyListeners(l -> l.itemTaken(item));
                }, () -> game.refuse(Refusal.NOT_FOUND));
    }

    @Override
    public void talkTo(Game game, String npcName) {
        if (!room(game).isObserved()) {
            game.refuse(Refusal.NOT_OBSERVED);
            return;
        }
        room(game).getNpcs().stream()
                .filter(npc -> Text.same(npc.getName(), npcName))
                .findFirst()
                .ifPresentOrElse(npc -> {
                    game.getPlayer().getJournal().recordConversation(npc);
                    game.notifyListeners(l -> l.npcSpoke(npc));
                }, () -> game.refuse(Refusal.NOT_FOUND));
    }

    @Override
    public void answer(Game game, String answer) {
        Room room = room(game);
        Puzzle puzzle = room.getPuzzle();
        Journal journal = game.getPlayer().getJournal();
        if (!room.isObserved()) {
            game.refuse(Refusal.NOT_OBSERVED);
        } else if (puzzle.isSolved()) {
            game.refuse(Refusal.ALREADY_SOLVED);
        } else if (!puzzle.attempt(answer, journal)) {
            game.notifyListeners(GameListener::wrongAnswer);
        } else {
            puzzle.getMagicWord().ifPresent(word -> journal.addMagicWord(word, room.getName()));
            puzzle.getSafeAddress().ifPresent(journal::setSafeAddress);
            game.notifyListeners(l -> l.puzzleSolved(puzzle));
        }
    }

    @Override
    public void openSafe(Game game, String phrase) {
        game.refuse(Refusal.NOT_AT_SAFE);
    }

    @Override
    public void unlockDoor(Game game, Key key) {
        nextRoom(game)
                .filter(next -> next.unlockWith(key))
                .ifPresentOrElse(next -> {
                    game.getPlayer().getInventory().remove(key);
                    game.notifyListeners(l -> l.doorUnlocked(next));
                }, () -> game.refuse(Refusal.USELESS_HERE));
    }
}

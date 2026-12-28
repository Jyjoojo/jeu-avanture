package fr.jeu.aventure.model;

import java.util.Optional;

/** État « devant le coffre-fort », hors des salles. */
record AtSafe(int roomIndex) implements Location {

    @Override
    public boolean isSafe() {
        return true;
    }

    @Override
    public Optional<Monster> monster(Game game) {
        return game.getSafe().getGuardian();
    }

    @Override
    public void moveForward(Game game) {
        game.refuse(Refusal.NO_EXIT);
    }

    @Override
    public void moveBack(Game game) {
        game.enter(new InRoom(roomIndex));
    }

    @Override
    public void take(Game game, String itemName) {
        game.refuse(Refusal.NOT_FOUND);
    }

    @Override
    public void talkTo(Game game, String npcName) {
        game.refuse(Refusal.NOT_FOUND);
    }

    @Override
    public void answer(Game game, String answer) {
        game.refuse(Refusal.NO_PUZZLE_HERE);
    }

    @Override
    public void openSafe(Game game, String phrase) {
        if (game.getSafe().getGuardian().isPresent()) {
            game.refuse(Refusal.GUARDIAN_BLOCKS);
        } else if (!game.getSafe().opensWith(phrase)) {
            game.refuse(Refusal.WRONG_PHRASE);
        } else {
            game.end(GameStatus.WON);
        }
    }

    @Override
    public void unlockDoor(Game game, Key key) {
        game.refuse(Refusal.USELESS_HERE);
    }
}

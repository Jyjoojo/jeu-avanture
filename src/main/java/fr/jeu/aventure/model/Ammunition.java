package fr.jeu.aventure.model;

/** Les munitions s'ajoutent à la réserve du sac au lieu d'occuper une case. */
public class Ammunition extends Item {
    private final int quantity;

    Ammunition(String name, int quantity) {
        super(name, quantity + " munition(s).", "Alimente l'arme.");
        this.quantity = quantity;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    void onPickUp(Player player) {
        player.getInventory().addAmmunition(quantity);
    }
}

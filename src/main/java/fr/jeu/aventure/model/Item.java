package fr.jeu.aventure.model;

/** Tout objet a un nom, une description et une utilité. */
public abstract class Item {
    private final String name;
    private final String description;
    private final String utility;

    protected Item(String name, String description, String utility) {
        this.name = name;
        this.description = description;
        this.utility = utility;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getUtility() {
        return utility;
    }

    /** Effet immédiat du ramassage ; par défaut l'objet rejoint simplement le sac. */
    void onPickUp(Player player) {
        player.getInventory().add(this);
    }

    /** Utilisation volontaire. Un nouveau type d'objet redéfinit seulement cette méthode. */
    void use(Game game) {
        game.notifyListeners(l -> l.itemExamined(game, this));
    }
}

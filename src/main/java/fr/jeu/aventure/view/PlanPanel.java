package fr.jeu.aventure.view;

import fr.jeu.aventure.model.Ammunition;
import fr.jeu.aventure.model.Clue;
import fr.jeu.aventure.model.ExtraLife;
import fr.jeu.aventure.model.Game;
import fr.jeu.aventure.model.GameStatus;
import fr.jeu.aventure.model.Item;
import fr.jeu.aventure.model.Key;
import fr.jeu.aventure.model.Monster;
import fr.jeu.aventure.model.Npc;
import fr.jeu.aventure.model.Room;
import fr.jeu.aventure.model.RoomMap;
import fr.jeu.aventure.model.Weapon;

import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.ToolTipManager;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.stream.Collectors;

/**
 * Plan du domaine : les cinq salles du parcours et le coffre-fort, disposés en serpentin.
 * Il ne montre que ce que le joueur a déjà rencontré (les noms de toutes les salles s'il porte
 * la carte) et ne rappelle ni symboles ni points de vie, qui servent aux énigmes de mémoire.
 */
public class PlanPanel extends JPanel {
    private static final int SAFE = 5;
    private static final Color PAPER = new Color(0x2B2620);
    private static final Color ROOM = new Color(0xEFE3C2);
    private static final Color CURRENT = new Color(0xFFF4CC);
    private static final Color UNKNOWN = new Color(0x4A433A);
    private static final Color INK = new Color(0x2E2418);
    private static final Color GOLD = new Color(0xE0A91B);
    private static final Color RED = new Color(0xB3362B);
    private static final Color GREEN = new Color(0x3D8B4A);
    private static final Color BLUE = new Color(0x2F6DB5);

    private final IntConsumer roomClicked;
    private final Timer animation = new Timer(15, e -> step());
    private Game game;
    private int target;
    private double position;
    private boolean overlayDismissed;

    /** @param roomClicked reçoit le rang cliqué : 0 à 4 pour les salles, 5 pour le coffre */
    public PlanPanel(IntConsumer roomClicked) {
        this.roomClicked = roomClicked;
        setPreferredSize(new Dimension(820, 290));
        setMinimumSize(new Dimension(600, 270));
        ToolTipManager.sharedInstance().registerComponent(this);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                click(event.getPoint());
            }
        });
    }

    /** Relit le modèle ; le pion glisse jusqu'à la nouvelle salle. */
    public void update(Game current) {
        int room = current.isAtSafe() ? SAFE : current.getRoute().indexOf(current.getCurrentRoom());
        if (current != game) {
            game = current;
            position = room;
            overlayDismissed = false;
        }
        target = room;
        if (isShowing()) {
            animation.start();
        } else {
            position = target;
        }
        repaint();
    }

    private void step() {
        double gap = target - position;
        position = Math.abs(gap) < 0.04 ? target : position + Math.signum(gap) * 0.04;
        if (position == target) {
            animation.stop();
        }
        repaint();
    }

    private void click(Point point) {
        if (game == null) {
            return;
        }
        if (game.getStatus() != GameStatus.IN_PROGRESS && !overlayDismissed) {
            overlayDismissed = true;
            repaint();
            return;
        }
        for (int i = 0; i <= SAFE; i++) {
            if (bounds(i).contains(point)) {
                roomClicked.accept(i);
                return;
            }
        }
    }

    /** Détail de la salle survolée, limité à ce qui a déjà été découvert. */
    @Override
    public String getToolTipText(MouseEvent event) {
        for (int i = 0; game != null && i < SAFE; i++) {
            if (bounds(i).contains(event.getPoint()) && game.isVisited(i)) {
                Room room = game.getRoute().get(i);
                if (!room.isObserved()) {
                    return "<html><b>" + room.getName() + "</b><br>Salle à observer.</html>";
                }
                String objects = room.getItems().stream().map(Item::getName).collect(Collectors.joining(", "));
                String people = room.getNpcs().stream().map(Npc::getName).collect(Collectors.joining(", "));
                return "<html><b>" + room.getName() + "</b><br>" + room.getDescription()
                        + "<br>Objets restants : " + (objects.isEmpty() ? "aucun" : objects)
                        + "<br>Personnage : " + (people.isEmpty() ? "personne" : people)
                        + "<br>Énigme : " + (room.getPuzzle().isSolved() ? "résolue" : "à résoudre") + "</html>";
            }
        }
        return null;
    }

    private Rectangle bounds(int index) {
        int width = Math.max(getWidth(), 600);
        int height = Math.max(getHeight(), 270);
        int gap = 46;
        int boxWidth = (width - 4 * gap) / 3;
        int boxHeight = (height - 30 - gap - 20) / 2;
        int column = index < 3 ? index : SAFE - index;
        int line = index < 3 ? 0 : 1;
        return new Rectangle(gap + column * (boxWidth + gap), 14 + line * (boxHeight + gap), boxWidth, boxHeight);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(PAPER);
        g.fillRect(0, 0, getWidth(), getHeight());
        if (game != null) {
            for (int i = 0; i < SAFE; i++) {
                paintPassage(g, i);
            }
            for (int i = 0; i < SAFE; i++) {
                paintRoom(g, i);
            }
            paintSafe(g);
            paintPlayer(g);
            paintLegend(g);
            if (game.getStatus() != GameStatus.IN_PROGRESS && !overlayDismissed && position == target) {
                paintEnding(g);
            }
        }
        g.dispose();
    }

    /** Couloir entre la salle {@code from} et la suivante, avec sa porte. */
    private void paintPassage(Graphics2D g, int from) {
        Point a = center(from);
        Point b = center(from + 1);
        boolean toSafe = from + 1 == SAFE;
        boolean hidden = toSafe && game.getPlayer().getJournal().getSafeAddress().isEmpty();
        g.setColor(new Color(0x8C7B5E));
        g.setStroke(hidden
                ? new BasicStroke(4, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]{6, 8}, 0)
                : new BasicStroke(14));
        g.drawLine(a.x, a.y, b.x, b.y);
        g.setStroke(new BasicStroke(1));
        if (!toSafe) {
            Rectangle first = bounds(from);
            Rectangle second = bounds(from + 1);
            boolean vertical = first.x == second.x;
            int x = vertical ? a.x : (Math.min(first.x, second.x) + first.width + Math.max(first.x, second.x)) / 2;
            int y = vertical ? (first.y + first.height + second.y) / 2 : a.y;
            paintDoor(g, x, y, game.getRoute().get(from + 1).isLocked());
        }
    }

    private void paintDoor(Graphics2D g, int x, int y, boolean locked) {
        g.setColor(locked ? RED : GREEN);
        g.fillRoundRect(x - 13, y - 13, 26, 26, 8, 8);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2.5f));
        // L'anse du cadenas est fermée, ou relevée sur le côté quand la porte est ouverte.
        g.drawArc(locked ? x - 5 : x + 1, y - 9, 10, 11, 0, 180);
        g.fillRect(x - 7, y - 3, 14, 11);
        g.setStroke(new BasicStroke(1));
    }

    private void paintRoom(Graphics2D g, int index) {
        Rectangle box = bounds(index);
        Room room = game.getRoute().get(index);
        boolean visited = game.isVisited(index);
        boolean here = !game.isAtSafe() && room == game.getCurrentRoom();
        g.setColor(!visited ? UNKNOWN : here ? CURRENT : ROOM);
        g.fillRoundRect(box.x, box.y, box.width, box.height, 14, 14);
        g.setColor(here ? GOLD : INK);
        g.setStroke(new BasicStroke(here ? 4 : 2));
        g.drawRoundRect(box.x, box.y, box.width, box.height, 14, 14);
        g.setStroke(new BasicStroke(1));

        boolean mapped = game.getPlayer().getInventory().getItems().stream().anyMatch(RoomMap.class::isInstance);
        g.setColor(visited ? INK : ROOM);
        g.setFont(getFont().deriveFont(Font.BOLD, 13f));
        String title = visited || mapped ? room.getName() : "Salle inconnue";
        g.drawString(fit(g, title, box.width - 16), box.x + 8, box.y + 18);

        if (!visited) {
            g.setFont(getFont().deriveFont(Font.BOLD, 34f));
            g.drawString(room.isLocked() ? "fermée" : "?",
                    box.x + box.width / 2 - (room.isLocked() ? 55 : 9), box.y + box.height / 2 + 22);
            return;
        }

        if (room.isObserved()) {
            int x = box.x + 8;
            for (Item item : room.getItems()) {
                paintItem(g, item, x, box.y + 26);
                x += 24;
            }
            paintPuzzle(g, room, box.x + box.width - 28, box.y + 26);
        } else {
            g.setColor(INK);
            g.setFont(getFont().deriveFont(Font.ITALIC, 12f));
            g.drawString("à observer", box.x + 8, box.y + 40);
        }

        g.setFont(getFont().deriveFont(Font.PLAIN, 12f));
        int line = box.y + 62;
        for (Npc npc : room.isObserved() ? room.getNpcs() : List.<Npc>of()) {
            paintPerson(g, box.x + 8, line - 11);
            g.setColor(INK);
            g.drawString(fit(g, npc.getName(), box.width - 40), box.x + 28, line);
            line += 18;
        }
        Monster alive = room.getMonster().orElse(null);
        Monster monster = alive != null ? alive : room.getDefeatedMonster().orElse(null);
        if (monster != null) {
            paintMonster(g, box.x + 8, line - 12, alive != null);
            g.setColor(alive != null ? RED : Color.GRAY);
            String text = fit(g, monster.getName() + (alive != null ? "" : " (vaincu)"), box.width - 40);
            g.drawString(text, box.x + 28, line);
            if (alive == null) {
                g.drawLine(box.x + 28, line - 4, box.x + 28 + g.getFontMetrics().stringWidth(text), line - 4);
            }
        }
    }

    private void paintSafe(Graphics2D g) {
        Rectangle box = bounds(SAFE);
        boolean known = game.getPlayer().getJournal().getSafeAddress().isPresent();
        boolean open = game.getStatus() == GameStatus.WON;
        g.setColor(!known ? UNKNOWN : game.isAtSafe() ? CURRENT : ROOM);
        g.fillRoundRect(box.x, box.y, box.width, box.height, 14, 14);
        g.setColor(game.isAtSafe() ? GOLD : INK);
        g.setStroke(new BasicStroke(game.isAtSafe() ? 4 : 2));
        g.drawRoundRect(box.x, box.y, box.width, box.height, 14, 14);
        g.setStroke(new BasicStroke(1));

        g.setColor(known ? INK : ROOM);
        g.setFont(getFont().deriveFont(Font.BOLD, 13f));
        g.drawString("Coffre-fort", box.x + 8, box.y + 18);
        g.setFont(getFont().deriveFont(Font.PLAIN, 12f));
        String address = game.getPlayer().getJournal().getSafeAddress().orElse("adresse inconnue");
        g.drawString(fit(g, address, box.width - 16), box.x + 8, box.y + 34);
        paintChest(g, box.x + box.width - 62, box.y + box.height - 46, 52, open);

        if (game.isSafeReached()) {
            Monster guardian = game.getSafe().getGuardian().orElse(null);
            paintMonster(g, box.x + 8, box.y + 46, guardian != null);
            g.setColor(guardian != null ? RED : Color.GRAY);
            g.drawString(guardian != null ? "Gardien présent" : "Gardien vaincu", box.x + 28, box.y + 58);
        }
    }

    private void paintItem(Graphics2D g, Item item, int x, int y) {
        g.setColor(Color.WHITE);
        g.fillOval(x, y, 21, 21);
        g.setColor(INK);
        g.drawOval(x, y, 21, 21);
        g.setStroke(new BasicStroke(2.5f));
        if (item instanceof Key) {
            g.setColor(GOLD);
            g.drawOval(x + 3, y + 7, 7, 7);
            g.drawLine(x + 10, y + 11, x + 18, y + 11);
            g.drawLine(x + 17, y + 11, x + 17, y + 15);
        } else if (item instanceof Weapon) {
            g.fillRect(x + 4, y + 7, 14, 4);
            g.fillRect(x + 5, y + 10, 4, 7);
        } else if (item instanceof ExtraLife) {
            g.setColor(RED);
            g.fillOval(x + 4, y + 6, 7, 7);
            g.fillOval(x + 10, y + 6, 7, 7);
            g.fillPolygon(new int[]{x + 4, x + 17, x + 11}, new int[]{y + 11, y + 11, y + 18}, 3);
        } else if (item instanceof Ammunition) {
            g.setColor(new Color(0x8A5A2B));
            for (int i = 0; i < 3; i++) {
                g.fillRoundRect(x + 4 + i * 5, y + 5, 3, 12, 3, 3);
            }
        } else if (item instanceof Clue) {
            g.setColor(BLUE);
            g.drawRect(x + 6, y + 4, 9, 13);
            g.drawLine(x + 8, y + 8, x + 13, y + 8);
            g.drawLine(x + 8, y + 12, x + 13, y + 12);
        } else if (item instanceof RoomMap) {
            g.setColor(GREEN);
            g.drawPolyline(new int[]{x + 4, x + 8, x + 13, x + 17},
                    new int[]{y + 6, y + 9, y + 6, y + 9}, 4);
            g.drawPolyline(new int[]{x + 4, x + 8, x + 13, x + 17},
                    new int[]{y + 13, y + 16, y + 13, y + 16}, 4);
        }
        g.setStroke(new BasicStroke(1));
    }

    private void paintPuzzle(Graphics2D g, Room room, int x, int y) {
        boolean solved = room.getPuzzle().isSolved();
        g.setColor(solved ? GREEN : BLUE);
        g.fillOval(x, y, 21, 21);
        g.setColor(Color.WHITE);
        if (solved) {
            g.setStroke(new BasicStroke(3));
            g.drawPolyline(new int[]{x + 5, x + 9, x + 16}, new int[]{y + 11, y + 15, y + 7}, 3);
            g.setStroke(new BasicStroke(1));
        } else {
            g.setFont(getFont().deriveFont(Font.BOLD, 14f));
            g.drawString("?", x + 7, y + 16);
        }
    }

    private static void paintPerson(Graphics2D g, int x, int y) {
        g.setColor(BLUE);
        g.fillOval(x + 4, y, 7, 7);
        g.fillArc(x, y + 7, 15, 14, 0, 180);
    }

    private static void paintMonster(Graphics2D g, int x, int y, boolean alive) {
        g.setColor(alive ? RED : Color.GRAY);
        g.fillPolygon(new int[]{x, x + 2, x + 6}, new int[]{y - 1, y + 7, y + 4}, 3);
        g.fillPolygon(new int[]{x + 15, x + 13, x + 9}, new int[]{y - 1, y + 7, y + 4}, 3);
        g.fillOval(x + 1, y + 2, 13, 13);
        g.setColor(Color.WHITE);
        g.fillOval(x + 4, y + 6, 3, 3);
        g.fillOval(x + 9, y + 6, 3, 3);
    }

    private static void paintChest(Graphics2D g, int x, int y, int size, boolean open) {
        int body = size * 2 / 5;
        Color wood = new Color(0x7A4A22);
        if (open) {
            g.setColor(GOLD);
            for (int i = 0; i < 6; i++) {
                g.fillOval(x + size / 10 + i * size / 8, y + body - size / 8 - (i % 2) * size / 10,
                        size / 5, size / 5);
            }
            g.setColor(wood);
            g.fillArc(x, y - body * 3 / 4, size, body, 0, 180);
        } else {
            g.setColor(wood);
            g.fillArc(x, y + 2, size, body * 2 - 4, 0, 180);
        }
        g.setColor(wood);
        g.fillRect(x, y + body, size, body);
        g.setColor(GOLD);
        g.fillRect(x, y + body, size, Math.max(2, size / 20));
        g.fillRect(x + size / 2 - size / 14, y + body, size / 7, size / 5);
    }

    private void paintPlayer(Graphics2D g) {
        int from = (int) Math.floor(position);
        int to = (int) Math.ceil(position);
        double part = position - from;
        Point a = token(from);
        Point b = token(to);
        int x = (int) Math.round(a.x + (b.x - a.x) * part);
        int y = (int) Math.round(a.y + (b.y - a.y) * part);
        String name = game.getPlayer().getName();

        g.setColor(GOLD);
        g.fillOval(x - 13, y - 13, 26, 26);
        g.setColor(INK);
        g.setStroke(new BasicStroke(2));
        g.drawOval(x - 13, y - 13, 26, 26);
        g.setStroke(new BasicStroke(1));
        g.setFont(getFont().deriveFont(Font.BOLD, 13f));
        String initial = name.substring(0, 1).toUpperCase();
        g.drawString(initial, x - g.getFontMetrics().stringWidth(initial) / 2, y + 5);

        g.setFont(getFont().deriveFont(Font.BOLD, 11f));
        String label = fit(g, name, 90);
        int width = g.getFontMetrics().stringWidth(label);
        g.setColor(INK);
        g.fillRoundRect(x - width / 2 - 5, y + 15, width + 10, 15, 8, 8);
        g.setColor(Color.WHITE);
        g.drawString(label, x - width / 2, y + 26);
    }

    /** Emplacement du pion : en bas à droite de la salle, pour ne pas cacher son contenu. */
    private Point token(int index) {
        Rectangle box = bounds(index);
        int fromRight = index == SAFE ? 88 : 26;
        return new Point(box.x + box.width - fromRight, box.y + box.height - 32);
    }

    private Point center(int index) {
        Rectangle box = bounds(index);
        return new Point((int) box.getCenterX(), (int) box.getCenterY());
    }

    private void paintLegend(Graphics2D g) {
        g.setFont(getFont().deriveFont(Font.PLAIN, 11f));
        int y = getHeight() - 8;
        int x = 46;
        List<String> labels = List.of(
                "Cadenas rouge : fermée à clé", "Cadenas vert : ouverte", "Cliquez sur une salle voisine pour y aller");
        for (String label : labels) {
            g.setColor(label.startsWith("Cadenas rouge") ? RED : label.startsWith("Cadenas vert") ? GREEN : GOLD);
            g.fillRect(x, y - 8, 8, 8);
            g.setColor(ROOM);
            g.drawString(label, x + 13, y);
            x += 13 + g.getFontMetrics().stringWidth(label) + 20;
        }
    }

    private void paintEnding(Graphics2D g) {
        boolean won = game.getStatus() == GameStatus.WON;
        g.setColor(new Color(0, 0, 0, 200));
        g.fillRect(0, 0, getWidth(), getHeight());
        int middle = getWidth() / 2;
        if (won) {
            paintChest(g, middle - 65, getHeight() / 2 - 15, 130, true);
        }
        String title = won ? "TRÉSOR DÉCOUVERT !"
                : game.getStatus() == GameStatus.TIME_EXPIRED ? "TEMPS ÉCOULÉ" : "PARTIE PERDUE";
        g.setColor(won ? GOLD : RED);
        g.setFont(getFont().deriveFont(Font.BOLD, 32f));
        g.drawString(title, middle - g.getFontMetrics().stringWidth(title) / 2, 55);
        String note = (won ? "Bravo " + game.getPlayer().getName() + " ! " : "") + "Cliquez pour revoir le plan.";
        g.setColor(Color.WHITE);
        g.setFont(getFont().deriveFont(Font.PLAIN, 14f));
        g.drawString(note, middle - g.getFontMetrics().stringWidth(note) / 2, getHeight() - 24);
    }

    private static String fit(Graphics2D g, String text, int width) {
        FontMetrics metrics = g.getFontMetrics();
        if (metrics.stringWidth(text) <= width) {
            return text;
        }
        String cut = text;
        while (!cut.isEmpty() && metrics.stringWidth(cut + "…") > width) {
            cut = cut.substring(0, cut.length() - 1);
        }
        return cut + "…";
    }
}

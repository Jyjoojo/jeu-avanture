package fr.jeu.aventure.view;

import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Courte animation d'un combat déjà tranché par le modèle. L'image ne dépend que de
 * l'avancement, de 0 à 1 : entrée des adversaires, attaque, puis dénouement.
 */
class CombatScene extends JPanel {
    private static final int WIDTH = 620;
    private static final int HEIGHT = 320;
    private static final Color GOLD = new Color(0xE0A91B);
    private static final Color RED = new Color(0xB3362B);
    private static final Color STONE = new Color(0x7D7F86);

    private final String hero;
    private final String monster;
    private final boolean won;
    private final boolean guardian;
    private double progress;

    CombatScene(String hero, String monster, boolean won, boolean guardian) {
        this.hero = hero;
        this.monster = monster;
        this.won = won;
        this.guardian = guardian;
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
    }

    /** Le gardien du coffre a droit à une scène plus longue. */
    int durationMillis() {
        return guardian ? 6000 : 3000;
    }

    void setProgress(double value) {
        progress = Math.max(0, Math.min(1, value));
        repaint();
    }

    /** Joue la scène dans une fenêtre centrée qui se ferme seule ; un clic la passe. */
    void play(Component parent) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(parent),
                guardian ? "Combat final" : "Combat", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setContentPane(this);
        dialog.setResizable(false);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        long start = System.nanoTime();
        Timer timer = new Timer(20, e -> {
            setProgress((System.nanoTime() - start) / (durationMillis() * 1_000_000.0));
            if (progress >= 1) {
                dialog.dispose();
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                dialog.dispose();
            }
        });
        timer.start();
        dialog.setVisible(true);
        timer.stop();
    }

    /** Position dans une phase : 0 avant {@code from}, 1 après {@code to}. */
    private double phase(double from, double to) {
        return Math.max(0, Math.min(1, (progress - from) / (to - from)));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0, 0, guardian ? new Color(0x2A0E2E) : new Color(0x1E2430),
                0, HEIGHT, new Color(0x0B0A0C)));
        g.fillRect(0, 0, WIDTH, HEIGHT);
        g.setColor(new Color(0x3A322A));
        g.fillRect(0, 250, WIDTH, HEIGHT - 250);

        double entry = phase(0, 0.2);
        double attack = phase(0.25, 0.7);
        double ending = phase(0.7, 0.92);
        // Le sol tremble à l'arrivée du gardien, puis quand il frappe ou s'effondre.
        if (guardian && (progress < 0.2 || ending > 0 && ending < 1)) {
            g.translate(Math.sin(progress * 400) * 4, Math.cos(progress * 330) * 3);
        }

        if (guardian) {
            paintTreasure(g, won ? ending : 0);
        }
        int heroX = (int) (-60 + 180 * entry);
        int monsterX = (int) (WIDTH + 60 - 200 * entry);
        if (!won) {
            monsterX -= (int) (250 * Math.sin(Math.PI * ending));
        }
        boolean heroHit = !won && ending > 0.35 && ending < 0.75;
        paintHero(g, heroX, heroHit, !won && ending >= 0.55);
        paintMonster(g, monsterX, attack, ending);
        if (won) {
            paintShots(g, heroX, monsterX, attack);
        } else if (attack > 0 && ending == 0) {
            caption(g, "Clic... pas de quoi l'abattre !", 120, 18, Color.LIGHT_GRAY);
        }
        paintHealth(g, attack);

        if (progress < 0.25) {
            caption(g, guardian ? "LE GARDIEN DU COFFRE" : monster + " !", 60, guardian ? 34 : 28, RED);
        } else if (progress >= 0.85) {
            caption(g, won ? (guardian ? "LE COFFRE EST LIBRE !" : "VICTOIRE !") : "VOUS ÊTES TERRASSÉ",
                    60, guardian ? 34 : 30, won ? GOLD : RED);
        }
        g.dispose();
    }

    private void paintHero(Graphics2D g, int x, boolean hit, boolean down) {
        Graphics2D body = (Graphics2D) g.create();
        body.translate(x, 250);
        if (down) {
            body.rotate(-Math.PI / 2);
        }
        body.setColor(hit ? RED : GOLD);
        body.fillOval(-14, -100, 28, 28);
        body.fillRoundRect(-18, -72, 36, 45, 12, 12);
        body.fillRect(-14, -28, 10, 28);
        body.fillRect(4, -28, 10, 28);
        body.setColor(new Color(0x555A64));
        body.fillRect(14, -62, 32, 9);
        body.fillRect(16, -55, 9, 14);
        body.dispose();
        g.setFont(getFont().deriveFont(Font.BOLD, 14f));
        g.setColor(Color.WHITE);
        g.drawString(hero, x - g.getFontMetrics().stringWidth(hero) / 2, 272);
    }

    private void paintMonster(Graphics2D g, int x, double attack, double ending) {
        // Touché, il recule par à-coups ; vaincu, il s'effondre ou vole en éclats.
        int recoil = won && attack > 0 && attack < 1 ? (int) (Math.abs(Math.sin(attack * 25)) * 10) : 0;
        boolean flash = won && recoil > 7;
        int size = guardian ? 150 : 100;
        double collapse = won ? ending : 0;
        g.setColor(flash ? Color.WHITE : guardian ? STONE : RED);
        if (collapse > 0) {
            for (int i = 0; i < 14; i++) {
                int dx = (int) ((i % 7 - 3) * (size / 7.0) * (1 + collapse * 1.6));
                int top = 250 - size + (i / 7) * size / 2;
                int y = (int) (top + (232 - top) * collapse);
                int piece = size / 6;
                g.fillRect(x + recoil + dx - piece / 2, y, piece, piece);
            }
        } else if (guardian) {
            int left = x + recoil - size / 2;
            g.fillRoundRect(left + 25, 120, 100, 90, 14, 14);
            g.fillRect(left + 50, 82, 50, 42);
            g.fillRect(left, 128, 28, 80);
            g.fillRect(left + 122, 128, 28, 80);
            g.fillRect(left + 38, 208, 28, 42);
            g.fillRect(left + 84, 208, 28, 42);
            g.setColor(progress % 0.1 < 0.05 ? GOLD : new Color(0xFF6B35));
            g.fillOval(left + 58, 94, 11, 9);
            g.fillOval(left + 81, 94, 11, 9);
        } else {
            int left = x + recoil - size / 2;
            g.fillOval(left, 150, size, size);
            g.fillPolygon(new int[]{left + 5, left + 14, left + 42}, new int[]{130, 180, 160}, 3);
            g.fillPolygon(new int[]{left + 95, left + 86, left + 58}, new int[]{130, 180, 160}, 3);
            g.setColor(Color.WHITE);
            g.fillOval(left + 25, 178, 18, 18);
            g.fillOval(left + 57, 178, 18, 18);
            g.setColor(Color.BLACK);
            g.fillOval(left + 30, 184, 8, 8);
            g.fillOval(left + 62, 184, 8, 8);
            g.fillArc(left + 28, 208, 44, 24, 180, 180);
        }
    }

    private void paintShots(Graphics2D g, int heroX, int monsterX, double attack) {
        if (attack <= 0 || attack >= 1) {
            return;
        }
        int shots = guardian ? 8 : 4;
        double flight = attack * shots % 1;
        int from = heroX + 48;
        int to = monsterX - 30;
        int x = (int) (from + (to - from) * flight);
        g.setColor(GOLD);
        g.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(x - 18, 192, x, 192);
        if (flight < 0.15) {
            g.fillOval(from - 6, 180, 24, 24);
        }
        if (flight > 0.85) {
            for (int i = 0; i < 8; i++) {
                double angle = i * Math.PI / 4;
                g.drawLine((int) (to + 8 * Math.cos(angle)), (int) (192 + 8 * Math.sin(angle)),
                        (int) (to + 28 * Math.cos(angle)), (int) (192 + 28 * Math.sin(angle)));
            }
        }
        g.setStroke(new BasicStroke(1));
    }

    private void paintHealth(Graphics2D g, double attack) {
        double left = won ? 1 - attack : 1;
        g.setFont(getFont().deriveFont(Font.BOLD, 13f));
        g.setColor(Color.WHITE);
        g.drawString(monster, 410, 292);
        g.setColor(new Color(0x444444));
        g.fillRoundRect(410, 298, 180, 10, 10, 10);
        g.setColor(RED);
        g.fillRoundRect(410, 298, (int) (180 * left), 10, 10, 10);
    }

    /** Derrière le gardien : le coffre, qui s'illumine quand il tombe. */
    private void paintTreasure(Graphics2D g, double glow) {
        if (glow > 0) {
            g.setColor(new Color(224, 169, 27, (int) (90 * glow)));
            int radius = (int) (60 + 100 * glow);
            g.fillOval(530 - radius, 215 - radius, radius * 2, radius * 2);
        }
        g.setColor(new Color(0x7A4A22));
        g.fillArc(495, 182, 70, 52, 0, 180);
        g.fillRect(495, 208, 70, 42);
        g.setColor(GOLD);
        g.fillRect(495, 206, 70, 5);
        g.fillRect(523, 208, 14, 17);
    }

    private void caption(Graphics2D g, String text, int y, float size, Color color) {
        g.setFont(getFont().deriveFont(Font.BOLD, size));
        g.setColor(color);
        g.drawString(text, (WIDTH - g.getFontMetrics().stringWidth(text)) / 2, y);
    }
}

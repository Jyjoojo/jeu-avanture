package fr.jeu.aventure.view;

import fr.jeu.aventure.controller.GameController;
import fr.jeu.aventure.model.Ammunition;
import fr.jeu.aventure.model.Clue;
import fr.jeu.aventure.model.Difficulty;
import fr.jeu.aventure.model.Game;
import fr.jeu.aventure.model.GameStatus;
import fr.jeu.aventure.model.Item;
import fr.jeu.aventure.model.Key;
import fr.jeu.aventure.model.Journal;
import fr.jeu.aventure.model.Monster;
import fr.jeu.aventure.model.Npc;
import fr.jeu.aventure.model.Puzzle;
import fr.jeu.aventure.model.Refusal;
import fr.jeu.aventure.model.Room;
import fr.jeu.aventure.model.RoomMap;
import fr.jeu.aventure.model.Weapon;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Vue graphique. Elle lit le modèle pour s'afficher et transmet les clics au GameController.
 * Les phrases du fil des événements sont celles de la vue console, réutilisée comme narrateur.
 */
public class SwingView implements GameView {
    private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    private final ConsoleView narrator = new ConsoleView(new PrintStream(buffer, true, StandardCharsets.UTF_8));
    private GameController controller;

    private final JPanel content = new JPanel(new BorderLayout(8, 8));
    private final JLabel place = new JLabel();
    private final JLabel time = new JLabel();
    private final JTextArea description = readOnlyArea(4);
    private final JPanel items = row();
    private final JPanel characters = row();
    private final JLabel monsterLabel = new JLabel();
    private final JButton fight = new JButton("Combattre");
    private final JTextArea question = readOnlyArea(2);
    private final JTextField answer = new JTextField(20);
    private final JButton answerButton = new JButton("Répondre");
    private final JTextField phrase = new JTextField(20);
    private final JButton openButton = new JButton("Ouvrir le coffre");
    private final DefaultListModel<String> bagModel = new DefaultListModel<>();
    private final JList<String> bag = new JList<>(bagModel);
    private final JLabel resources = new JLabel();
    private final JButton use = new JButton("Utiliser");
    private final JButton details = new JButton("Voir la fiche");
    private final PlanPanel plan = new PlanPanel(this::goTo);
    private final JTextArea journal = readOnlyArea(10);
    private final JTextArea log = readOnlyArea(7);
    private final JButton back = new JButton("◀ Reculer");
    private final JButton observe = new JButton("Observer");
    private final JButton forward = new JButton("Avancer ▶");
    private final JComboBox<Difficulty> level = new JComboBox<>(Difficulty.values());
    private final JButton newGame = new JButton("Nouvelle partie");
    private final JButton rules = new JButton("Histoire et règles");

    public SwingView() {
        build();
    }

    /** Relie la vue à son contrôleur et branche les boutons. À appeler avant la première partie. */
    public void bind(GameController gameController) {
        controller = gameController;
        level.setSelectedItem(Difficulty.NORMAL);
        fight.addActionListener(e -> controller.fight());
        answerButton.addActionListener(e -> submit(answer, controller::answer));
        answer.addActionListener(e -> submit(answer, controller::answer));
        openButton.addActionListener(e -> submit(phrase, controller::openSafe));
        phrase.addActionListener(e -> submit(phrase, controller::openSafe));
        use.addActionListener(e -> {
            if (bag.getSelectedValue() != null) {
                controller.use(bag.getSelectedValue());
            }
        });
        details.addActionListener(e -> showSelectedSheet());
        bag.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2) {
                    showSelectedSheet();
                }
            }
        });
        rules.addActionListener(e -> showSheet("Histoire et règles",
                Introduction.STORY + "\n\n" + Introduction.GOAL + "\n\n" + Introduction.RULES));
        back.addActionListener(e -> controller.moveBack());
        observe.addActionListener(e -> controller.observe());
        forward.addActionListener(e -> controller.moveForward());
        newGame.addActionListener(e -> {
            log.setText("");
            controller.newGame((Difficulty) level.getSelectedItem());
        });
    }

    /** Affiche le niveau choisi à l'accueil, repris par « Nouvelle partie ». */
    public void selectDifficulty(Difficulty chosen) {
        level.setSelectedItem(chosen);
    }

    public JComponent getContent() {
        return content;
    }

    /** Clic sur le plan : seules les salles voisines sont accessibles. */
    private void goTo(int index) {
        Game game = controller.getGame();
        int here = game.isAtSafe() ? 5 : game.getRoute().indexOf(game.getCurrentRoom());
        if (index == here + 1) {
            controller.moveForward();
        } else if (index == here - 1) {
            controller.moveBack();
        }
    }

    private void showSelectedSheet() {
        Game game = controller.getGame();
        String selected = bag.getSelectedValue();
        if (selected == null) {
            showSheet("Objets", "Sélectionnez d'abord un objet du sac.");
            return;
        }
        game.getPlayer().getInventory().find(selected)
                .ifPresent(item -> showSheet(item.getName(), describe(game, item, true)));
    }

    private void showSheet(String title, String text) {
        JOptionPane.showMessageDialog(content, text, title, JOptionPane.INFORMATION_MESSAGE);
    }

    /** Fiche d'un objet. Le texte d'un indice n'est lisible qu'une fois l'objet ramassé. */
    static String describe(Game game, Item item, boolean owned) {
        StringBuilder sheet = new StringBuilder(item.getName())
                .append("\n\nDescription : ").append(item.getDescription())
                .append("\nUtilité : ").append(item.getUtility());
        if (item instanceof Weapon) {
            sheet.append("\nMunitions en réserve : ").append(game.getPlayer().getInventory().getAmmunition())
                    .append(". Il en faut au moins autant que les points de vie du monstre.");
        } else if (item instanceof Ammunition) {
            sheet.append("\nRamassées, elles s'ajoutent à la réserve du sac.");
        } else if (item instanceof Key) {
            sheet.append("\nPlacez-vous devant la porte fermée, sélectionnez la clé puis « Utiliser ».");
        } else if (item instanceof Clue clue) {
            sheet.append(owned ? "\nContenu : " + clue.getText() : "\nRamassez-le pour le lire.");
        } else if (item instanceof RoomMap) {
            sheet.append(owned
                    ? "\nParcours : " + game.getRoute().stream().map(Room::getName)
                            .collect(Collectors.joining(" → "))
                    : "\nRamassez-la pour voir le nom des salles sur le plan.");
        }
        return sheet.toString();
    }

    /** Bouton de ramassage accompagné de sa fiche, aussi accessible par clic droit. */
    private JPanel itemEntry(Game game, Item item, boolean playing) {
        Runnable sheet = () -> showSheet(item.getName(), describe(game, item, false));
        JButton take = action(item.getName(), playing, () -> controller.take(item.getName()));
        take.setToolTipText("Ramasser — " + item.getUtility());
        JPopupMenu menu = new JPopupMenu();
        JMenuItem examine = new JMenuItem("Voir la fiche");
        examine.addActionListener(e -> sheet.run());
        menu.add(examine);
        take.setComponentPopupMenu(menu);
        JButton info = action("?", true, sheet);
        info.setToolTipText("Fiche : " + item.getName());
        JPanel entry = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        entry.add(take);
        entry.add(info);
        return entry;
    }

    /** Rafraîchit le compte à rebours ; appelée chaque seconde par le lanceur. */
    public void refreshTime() {
        Game game = controller.getGame();
        if (game != null && game.getStatus() == GameStatus.IN_PROGRESS) {
            Duration left = game.getRemainingTime();
            time.setText("Temps restant %d:%02d".formatted(left.toMinutes(), left.toSecondsPart()));
        }
    }

    @Override
    public void showHelp() {
        narrate(() -> buffer.writeBytes(
                "Cliquez sur un objet pour le ramasser, sur un personnage pour lui parler.\n"
                        .getBytes(StandardCharsets.UTF_8)));
    }

    @Override
    public void showStatus(Game game) {
        onUiThread(this::refresh);
    }

    @Override
    public void showInventory(Game game) {
        onUiThread(this::refresh);
    }

    @Override
    public void showJournal(Game game) {
        onUiThread(this::refresh);
    }

    @Override
    public void showUnknownCommand(String command) {
        narrate(() -> narrator.showUnknownCommand(command));
    }

    @Override
    public void roomEntered(Game game) {
        narrate(() -> narrator.roomEntered(game));
    }

    @Override
    public void roomObserved(Game game) {
        narrate(() -> narrator.roomObserved(game));
    }

    @Override
    public void itemTaken(Item item) {
        narrate(() -> narrator.itemTaken(item));
    }

    @Override
    public void npcSpoke(Npc npc) {
        narrate(() -> narrator.npcSpoke(npc));
    }

    @Override
    public void doorUnlocked(Room destination) {
        narrate(() -> narrator.doorUnlocked(destination));
    }

    @Override
    public void itemExamined(Game game, Item item) {
        narrate(() -> narrator.itemExamined(game, item));
    }

    @Override
    public void puzzleSolved(Puzzle puzzle) {
        narrate(() -> narrator.puzzleSolved(puzzle));
    }

    @Override
    public void wrongAnswer() {
        narrate(narrator::wrongAnswer);
    }

    @Override
    public void monsterDefeated(Monster monster, List<Item> rewards) {
        narrate(() -> narrator.monsterDefeated(monster, rewards));
    }

    @Override
    public void combatLost(Monster monster, int livesLeft) {
        narrate(() -> narrator.combatLost(monster, livesLeft));
    }

    @Override
    public void actionRefused(Refusal reason) {
        if (reason == Refusal.GAME_OVER) {
            narrate(() -> write("La partie est terminée. Cliquez sur « Nouvelle partie »."));
        } else {
            narrate(() -> narrator.actionRefused(reason));
        }
    }

    @Override
    public void gameEnded(GameStatus status) {
        narrate(() -> write(switch (status) {
            case WON -> "Le coffre s'ouvre : vous avez découvert le trésor. Victoire !";
            case LOST -> "Plus aucune vie : la partie est perdue.";
            case TIME_EXPIRED -> "Le temps est écoulé : la partie est perdue.";
            case IN_PROGRESS -> "";
        }));
    }

    private void write(String line) {
        buffer.writeBytes((line + "\n").getBytes(StandardCharsets.UTF_8));
    }

    /** Ajoute au fil le texte produit, puis redessine. La minuterie appelle depuis un autre fil. */
    private void narrate(Runnable speech) {
        onUiThread(() -> {
            speech.run();
            log.append(buffer.toString(StandardCharsets.UTF_8).replace("\r", ""));
            buffer.reset();
            log.setCaretPosition(log.getDocument().getLength());
            refresh();
        });
    }

    private static void onUiThread(Runnable task) {
        if (SwingUtilities.isEventDispatchThread()) {
            task.run();
        } else {
            SwingUtilities.invokeLater(task);
        }
    }

    private static void submit(JTextField field, java.util.function.Consumer<String> action) {
        String text = field.getText().trim();
        if (!text.isEmpty()) {
            field.setText("");
            action.accept(text);
        }
    }

    private void refresh() {
        Game game = controller == null ? null : controller.getGame();
        if (game == null) {
            return;
        }
        boolean playing = game.getStatus() == GameStatus.IN_PROGRESS;
        boolean atSafe = game.isAtSafe();
        Room room = game.getCurrentRoom();

        place.setText(game.getPlayer().getName() + " — " + (atSafe ? "Coffre-fort" : room.getName()));
        refreshTime();
        description.setText(atSafe
                ? "Un coffre-fort scellé par une phrase magique."
                : room.getDescription() + "\n" + room.getEnvironment());

        items.removeAll();
        characters.removeAll();
        if (!atSafe) {
            room.getItems().forEach(item -> items.add(itemEntry(game, item, playing)));
            room.getNpcs().forEach(npc ->
                    characters.add(action(npc.getName(), playing, () -> controller.talkTo(npc.getName()))));
        }

        var monster = atSafe ? game.getSafe().getGuardian() : room.getMonster();
        monsterLabel.setText(monster
                .map(m -> "Monstre : " + m.getName() + " (" + m.getHitPoints() + " points de vie)")
                .orElse("Aucun monstre ici."));
        fight.setEnabled(playing && monster.isPresent());

        Puzzle puzzle = room.getPuzzle();
        boolean askable = !atSafe && !puzzle.isSolved();
        question.setText(atSafe ? "" : puzzle.isSolved()
                ? "Énigme résolue."
                : "Énigme (niveau " + puzzle.getLevel() + ") : " + puzzle.getQuestion());
        answer.setEnabled(playing && askable);
        answerButton.setEnabled(playing && askable);
        phrase.setEnabled(playing && atSafe);
        openButton.setEnabled(playing && atSafe);

        refreshBag(game);
        refreshJournal(game.getPlayer().getJournal());

        use.setEnabled(playing);
        plan.update(game);
        back.setEnabled(playing);
        observe.setEnabled(playing);
        forward.setEnabled(playing && !atSafe);

        content.revalidate();
        content.repaint();
    }

    private void refreshBag(Game game) {
        var inventory = game.getPlayer().getInventory();
        String selected = bag.getSelectedValue();
        bagModel.clear();
        inventory.getItems().forEach(item -> bagModel.addElement(item.getName()));
        bag.setSelectedValue(selected, false);
        resources.setText("Munitions : " + inventory.getAmmunition() + "   Vies : " + inventory.getExtraLives());
    }

    private void refreshJournal(Journal notes) {
        StringBuilder text = new StringBuilder("Mots obtenus :\n");
        notes.getMagicWords().forEach((word, roomName) ->
                text.append("  ").append(word).append(" (").append(roomName).append(")\n"));
        text.append("Indices :\n");
        notes.getClues().forEach(clue -> text.append("  ").append(clue).append('\n'));
        text.append("Témoignages :\n");
        notes.getTestimonies().forEach(line -> text.append("  ").append(line).append('\n'));
        notes.getSafeAddress().ifPresent(address -> text.append("Coffre : ").append(address).append('\n'));
        journal.setText(text.toString());
        journal.setCaretPosition(0);
    }

    private static JButton action(String label, boolean enabled, Runnable effect) {
        JButton button = new JButton(label);
        button.setEnabled(enabled);
        button.addActionListener(e -> effect.run());
        return button;
    }

    private void build() {
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        content.setPreferredSize(new Dimension(1220, 760));

        place.setFont(place.getFont().deriveFont(Font.BOLD, 18f));
        time.setFont(time.getFont().deriveFont(Font.BOLD, 16f));
        JPanel header = new JPanel(new BorderLayout());
        header.add(place, BorderLayout.WEST);
        header.add(time, BorderLayout.EAST);
        content.add(header, BorderLayout.NORTH);

        JPanel scene = new JPanel();
        scene.setLayout(new BoxLayout(scene, BoxLayout.Y_AXIS));
        addLine(scene, description);
        addLine(scene, titled("Objets (? : fiche de l'objet)", items));
        JPanel danger = row();
        danger.add(monsterLabel);
        danger.add(fight);
        JPanel meeting = new JPanel(new GridLayout(1, 2, 6, 0));
        meeting.add(titled("Personnages", characters));
        meeting.add(titled("Danger", danger));
        addLine(scene, meeting);
        JPanel riddle = new JPanel(new BorderLayout());
        riddle.add(question, BorderLayout.CENTER);
        JPanel reply = row();
        reply.add(answer);
        reply.add(answerButton);
        riddle.add(reply, BorderLayout.SOUTH);
        addLine(scene, titled("Énigme", riddle));
        JPanel safeRow = row();
        safeRow.add(phrase);
        safeRow.add(openButton);
        addLine(scene, titled("Phrase magique", safeRow));
        scene.add(Box.createVerticalGlue());

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.add(titled("Plan du domaine", plan), BorderLayout.NORTH);
        center.add(new JScrollPane(scene), BorderLayout.CENTER);
        content.add(center, BorderLayout.CENTER);

        bag.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resources.setToolTipText("Les munitions alimentent l'arme ; les vies sauvent d'un combat perdu.");
        JPanel bagPanel = new JPanel(new BorderLayout(4, 4));
        bagPanel.add(new JScrollPane(bag), BorderLayout.CENTER);
        JPanel bagButtons = new JPanel(new GridLayout(1, 2, 4, 0));
        bagButtons.add(use);
        bagButtons.add(details);
        JPanel bagFooter = new JPanel(new GridLayout(2, 1));
        bagFooter.add(resources);
        bagFooter.add(bagButtons);
        bagPanel.add(bagFooter, BorderLayout.SOUTH);

        JPanel side = new JPanel(new GridLayout(3, 1, 0, 8));
        side.setPreferredSize(new Dimension(340, 0));
        side.add(titled("Sac", bagPanel));
        side.add(titled("Journal", new JScrollPane(journal)));
        side.add(titled("Événements", new JScrollPane(log)));
        content.add(side, BorderLayout.EAST);

        JPanel moves = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        moves.add(back);
        moves.add(observe);
        moves.add(forward);
        moves.add(Box.createHorizontalStrut(40));
        moves.add(level);
        moves.add(newGame);
        moves.add(rules);
        content.add(moves, BorderLayout.SOUTH);
    }

    private static void addLine(JPanel column, JComponent line) {
        line.setAlignmentX(Component.LEFT_ALIGNMENT);
        column.add(line);
        column.add(Box.createVerticalStrut(6));
    }

    private static JPanel titled(String title, JComponent child) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(child, BorderLayout.CENTER);
        return panel;
    }

    private static JPanel row() {
        return new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
    }

    private static JTextArea readOnlyArea(int rows) {
        JTextArea area = new JTextArea(rows, 20);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return area;
    }
}

package fr.jeu.aventure.view;

import fr.jeu.aventure.model.Difficulty;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

/** Écran d'accueil : histoire, but, règles, puis choix du nom et de la difficulté. */
public class WelcomePanel extends JPanel {
    private static final String CONTROLS = """

            Dans la fenêtre
            • Se déplacer : cliquer sur une salle voisine du plan, ou « Avancer » / « Reculer ».
            • Ramasser un objet, parler à quelqu'un : cliquer sur son bouton, ou « Tout ramasser ».
            • Fiche d'un objet : bouton « ? » dans la salle, « Voir la fiche » dans le sac.
            • Utiliser une clé : la sélectionner dans le sac puis « Utiliser ».
            • Mots, indices et témoignages sont notés dans le journal.""";

    private final JTextField name = new JTextField(16);
    private final JComboBox<Difficulty> level = new JComboBox<>(Difficulty.values());

    public WelcomePanel() {
        super(new BorderLayout(0, 10));
        JLabel title = new JLabel("Le trésor d'Aldemar", JLabel.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        add(title, BorderLayout.NORTH);

        JTabbedPane pages = new JTabbedPane();
        pages.addTab("L'histoire", page(Introduction.STORY.replace("\n", " ").replace(". Ce soir", ".\n\nCe soir")
                + "\n\nVotre mission\n" + Introduction.GOAL.replace("\n", " ")));
        pages.addTab("Comment jouer", page(Introduction.RULES + "\n" + CONTROLS));
        add(pages, BorderLayout.CENTER);

        level.setSelectedItem(Difficulty.NORMAL);
        JPanel choices = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        choices.add(new JLabel("Nom de votre aventurier :"));
        choices.add(name);
        choices.add(new JLabel("Difficulté :"));
        choices.add(level);
        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.add(choices, BorderLayout.NORTH);
        bottom.add(new JLabel(Introduction.levels(), JLabel.CENTER), BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);
        setPreferredSize(new Dimension(660, 440));
    }

    public String playerName() {
        String typed = name.getText().trim();
        return typed.isEmpty() ? "Aventurier" : typed;
    }

    public Difficulty difficulty() {
        return (Difficulty) level.getSelectedItem();
    }

    private static JScrollPane page(String text) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        area.setCaretPosition(0);
        return new JScrollPane(area);
    }
}

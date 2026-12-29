package fr.jeu.aventure.view;

import fr.jeu.aventure.model.Difficulty;

import java.util.Arrays;
import java.util.stream.Collectors;

/** Texte présenté avant la partie, commun à la console et à la fenêtre. */
public final class Introduction {
    public static final String STORY = """
            Le vieil Aldemar, maître d'un domaine abandonné, a disparu en laissant une fortune
            enfermée dans un coffre-fort dont personne ne connaît l'adresse. Pour écarter les
            indignes, il a dispersé son secret dans les salles du manoir, gardées par des
            créatures et habitées par d'anciens serviteurs. Ils se souviennent de beaucoup de
            choses... mais tous ne disent pas la vérité.
            Ce soir, vous poussez la porte du domaine. Faites vite : il se refermera bientôt, et pour toujours.""";

    public static final String GOAL = """
            Traversez les cinq salles, réunissez les quatre mots de la phrase magique, découvrez
            l'adresse du coffre-fort, rendez-vous-y et ouvrez-le avant la fin du temps.""";

    public static final String RULES = """
            1. Observez chaque salle pour découvrir ses objets, ses personnages et son énigme.
               Retenez les détails : ils peuvent être demandés plus tard.
            2. Ramassez les objets : arme, munitions, clés, vies, carte et notes.
            3. Parlez aux personnages, mais méfiez-vous : ils peuvent mentir.
            4. Résolvez les énigmes, de plus en plus difficiles. Les quatre premières donnent
               chacune un mot magique ; la dernière donne l'adresse du coffre.
            5. Les mots ne viennent pas dans l'ordre : les notes indiquent leurs positions.
            6. Un monstre bloque la sortie. Pour le vaincre, il faut une arme et au moins autant
               de munitions que ses points de vie. Un échec coûte une vie ; sans vie, c'est perdu.
            7. Certaines portes sont fermées : utilisez la bonne clé devant la porte.
            8. Au coffre, affrontez le gardien, puis prononcez la phrase magique dans l'ordre.""";

    private Introduction() {
    }

    /** Durée accordée par chaque niveau, par exemple « FACILE : 20 min ». */
    public static String levels() {
        return Arrays.stream(Difficulty.values())
                .map(level -> level.name() + " : " + level.timeLimit().toMinutes() + " min")
                .collect(Collectors.joining("   "));
    }
}

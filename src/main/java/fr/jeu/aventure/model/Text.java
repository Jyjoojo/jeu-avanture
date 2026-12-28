package fr.jeu.aventure.model;

import java.text.Normalizer;
import java.util.Locale;

/** Comparaison tolérante : casse, accents et espaces multiples sont ignorés. */
public final class Text {
    private Text() {
    }

    public static String normalize(String text) {
        if (text == null) {
            return "";
        }
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .trim()
                .replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);
    }

    public static boolean same(String first, String second) {
        return normalize(first).equals(normalize(second));
    }
}

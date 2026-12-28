package fr.jeu.aventure.model;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Properties;

/** Contenu du jeu, lu dans un fichier de données puis vérifié avant de lancer une partie. */
public final class RoomCatalog {
    private static final String DEFAULT_RESOURCE = "/salles.properties";

    private final RoomTemplate first;
    private final List<RoomTemplate> middle;
    private final RoomTemplate last;
    private final List<List<String>> phrases;
    private final List<String> addresses;

    private RoomCatalog(Properties data) {
        first = room(data, required(data, "depart"), true);
        middle = list(required(data, "intermediaires"), ",").stream()
                .map(id -> room(data, id, true))
                .toList();
        last = room(data, required(data, "derniere"), false);
        phrases = list(required(data, "phrases"), "\\|").stream()
                .map(phrase -> list(phrase, "\\s+"))
                .toList();
        addresses = list(required(data, "adresses"), "\\|");
        check();
    }

    /** Catalogue livré avec le jeu. */
    public static RoomCatalog standard() {
        InputStream stream = Objects.requireNonNull(
                RoomCatalog.class.getResourceAsStream(DEFAULT_RESOURCE), DEFAULT_RESOURCE + " introuvable");
        try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return read(reader);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Catalogue fourni par l'utilisateur. */
    public static RoomCatalog from(Path file) throws IOException {
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            return read(reader);
        }
    }

    /** @throws IllegalArgumentException si le contenu ne permet pas de construire une partie */
    static RoomCatalog read(Reader reader) throws IOException {
        Properties data = new Properties();
        data.load(reader);
        return new RoomCatalog(data);
    }

    RoomTemplate first() {
        return first;
    }

    List<RoomTemplate> middle() {
        return middle;
    }

    RoomTemplate last() {
        return last;
    }

    List<List<String>> phrases() {
        return phrases;
    }

    List<String> addresses() {
        return addresses;
    }

    private void check() {
        require(first.monsterName() != null, "la salle de départ doit avoir un monstre");
        require(middle.size() >= 3, "il faut au moins trois salles intermédiaires");
        require(middle.stream().filter(r -> r.monsterName() == null).count() <= 2,
                "au plus deux salles intermédiaires peuvent être sans monstre");
        List<String> names = new java.util.ArrayList<>(middle.stream().map(RoomTemplate::name).toList());
        names.add(first.name());
        names.add(last.name());
        require(new HashSet<>(names).size() == names.size(), "chaque salle doit avoir un nom unique");
        require(phrases.stream().allMatch(p -> p.size() == 4 && new HashSet<>(p).size() == 4),
                "chaque phrase magique doit compter quatre mots différents");
    }

    private static RoomTemplate room(Properties data, String id, boolean withMonsterAndQuestion) {
        String monster = withMonsterAndQuestion ? data.getProperty(id + ".monstre", "").trim() : "";
        return new RoomTemplate(
                required(data, id + ".nom"),
                required(data, id + ".description"),
                required(data, id + ".decor"),
                required(data, id + ".symbole"),
                withMonsterAndQuestion ? required(data, id + ".question") : "",
                withMonsterAndQuestion ? required(data, id + ".reponse") : "",
                required(data, id + ".pnj"),
                required(data, id + ".pnj.mot"),
                monster.isEmpty() ? null : monster,
                monster.isEmpty() ? 0 : hitPoints(data, id + ".monstre.pv"));
    }

    private static int hitPoints(Properties data, String key) {
        String value = required(data, key);
        require(value.matches("[1-9]\\d{0,2}"), key + " doit être un entier positif");
        return Integer.parseInt(value);
    }

    private static String required(Properties data, String key) {
        String value = data.getProperty(key, "").trim();
        require(!value.isEmpty(), "valeur manquante : " + key);
        return value;
    }

    private static List<String> list(String value, String separator) {
        return Arrays.stream(value.split(separator)).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException("Fichier des salles invalide : " + message);
        }
    }
}

package fr.jeu.aventure.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

/**
 * Rédige les propos des PNJ à partir de la partie générée : parcours, objets, monstres, énigmes
 * et indices. Chaque PNJ aborde un sujet différent et l'un de ceux des salles intermédiaires ment.
 */
final class TestimonyWriter {

    /** La version exacte d'une information et sa version mensongère. */
    private record Claim(String truth, String lie) {
    }

    private final Random random;

    TestimonyWriter(Random random) {
        this.random = random;
    }

    void write(List<Room> route, List<String> phrase, List<String> words) {
        List<Claim> claims = new ArrayList<>(List.of(
                aboutPath(route),
                aboutObjects(route),
                aboutMonsters(route),
                aboutPuzzles(),
                aboutWordPosition(route, phrase, words)));
        Collections.shuffle(claims, random);
        int liar = 1 + random.nextInt(3);

        for (int i = 0; i < route.size(); i++) {
            Claim claim = claims.get(i);
            String said = i == liar ? claim.lie() : claim.truth();
            for (Npc npc : route.get(i).getNpcs()) {
                npc.setStatement(said + " Retenez mon mot : « " + npc.getPassword() + " ».");
            }
        }
    }

    private Claim aboutPath(List<Room> route) {
        String format = "Juste avant « " + route.get(4).getName() + " », vous traverserez « %s ».";
        return new Claim(
                format.formatted(route.get(3).getName()),
                format.formatted(route.get(1).getName()));
    }

    private Claim aboutObjects(List<Room> route) {
        String format = "La clé dorée est détenue dans « %s ».";
        return new Claim(
                format.formatted(route.get(2).getName()),
                format.formatted(route.get(1).getName()));
    }

    private Claim aboutMonsters(List<Room> route) {
        List<Room> guarded = IntStream.range(1, 4).mapToObj(route::get)
                .filter(room -> room.getMonster().isPresent())
                .toList();
        Room room = guarded.get(random.nextInt(guarded.size()));
        int hitPoints = room.getMonster().orElseThrow().getHitPoints();
        String format = "Le monstre de « %s » a %d points de vie.";
        return new Claim(
                format.formatted(room.getName(), hitPoints),
                format.formatted(room.getName(), hitPoints - 1));
    }

    private Claim aboutPuzzles() {
        String format = "La dernière énigme porte sur %s.";
        return new Claim(
                format.formatted("les symboles aperçus en chemin"),
                format.formatted("le nombre de monstres vaincus"));
    }

    private Claim aboutWordPosition(List<Room> route, List<String> phrase, List<String> words) {
        int subject = random.nextInt(3);
        int position = phrase.indexOf(words.get(subject)) + 1;
        String format = "Le mot obtenu dans « %s » va en position %d.";
        return new Claim(
                format.formatted(route.get(subject).getName(), position),
                format.formatted(route.get(subject).getName(), position % 4 + 1));
    }
}

package io.github.oreotrollturbo.crusalisutils.crusalismaps.data.dynmap;

import java.util.List;

public class NationData {

    String name;
    String capital;
    String[] towns;
    String[] allies;
    String[] enemies;


    public NationData(String name, String capital, String[] towns, String[] allies, String[] enemies) {
        this.name = name;
        this.capital = capital;
        this.towns = towns;
        this.allies = allies;
        this.enemies = enemies;
    }

    public String getName() {
        return name;
    }

    public String getCapital() {
        return capital;
    }

    public List<String> getTowns() {
        return List.of(towns);
    }

    public List<String> getAllies() {
        return List.of(allies);
    }

    public List<String> getEnemies() {
        return List.of(enemies);
    }
}

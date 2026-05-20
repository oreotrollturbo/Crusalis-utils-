package io.github.oreotrollturbo.crusalisutils.crusalismaps.data.dynmap;

public class TownData {

    private String name;
    public NationData nation;
    private double[] coords;
    private int[] territories;

    public TownData(String name, double[] coords, int[] territories) {
        this.name = name;
        this.coords = coords;
        this.territories = territories;
    }

    public String getName() {
        return name;
    }

    public double[] getCoords() {
        return coords;
    }

    public int[] getTerritories() {
        return territories;
    }
}

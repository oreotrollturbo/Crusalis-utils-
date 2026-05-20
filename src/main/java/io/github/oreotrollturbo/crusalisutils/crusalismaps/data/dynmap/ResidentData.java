package io.github.oreotrollturbo.crusalisutils.crusalismaps.data.dynmap;

public class ResidentData {
    private final String name;
    private final String town;
    private final String nation;

    public ResidentData(String name,String town ,String nation) {
        this.name = name;
        this.town = town;
        this.nation = nation;
    }

    // Assume getters are defined
    public String getName() {
        return name;
    }


    public String getTown() {
        return town;
    }

    public String getNation() {
        return nation;
    }
}

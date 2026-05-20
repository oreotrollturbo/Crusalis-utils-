package io.github.oreotrollturbo.crusalisutils.crusalismaps.data.dynmap;

import io.github.oreotrollturbo.crusalisutils.clothconfig.ModConfig;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.DynampUtils;
import me.shedaniel.autoconfig.AutoConfig;

import java.util.List;

public class PortData {
    private final String[] groups;
    private final String name;
    private final double x;
    private final double z;
    private NationData nation;

    public PortData(String name, String[] groups, double x, double z) {
        this.name = name;
        this.groups = groups;
        this.x = x;
        this.z = z;
    }


    public List<String> getGroups() {
        return List.of(groups);
    }

    public String getName() {
        return name;
    }

    public double getX() {
        return x;
    }

    public double getZ() {
        return z;
    }


    public NationData getNation() {
        return nation; // Blocks until completed
    }


    public boolean canBeUsedByPlayer(){
        ModConfig config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();

        if (config.ignoredPorts.list.contains(name)){
            return false;
        }

        NationData portNation = nation;
        NationData playerNationData = DynampUtils.getClientDetectedNation();

        if (portNation == null){
            return true;
        }

        return name.contains("exit") || playerNationData.getName().equalsIgnoreCase(portNation.name)
                || playerNationData.getAllies().contains(portNation.name);
    }

    @Override
    public String toString() {
        return "{Name: " + name + ", Groups: " + groups.toString() + ", Nation: " + getNation() + ", X: " + x + ", Z: " + z + "}";
    }


    public void setPortNation() {

        TerritoryData territoryData = DynampUtils.getTerritoryAtChunk((int) x/16,(int)z/16,false);

        if (territoryData == null) {
            return;
        }

        this.nation = territoryData.nation;
    }
}
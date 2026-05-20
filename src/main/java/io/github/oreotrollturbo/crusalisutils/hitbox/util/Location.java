package io.github.oreotrollturbo.crusalisutils.hitbox.util;

import java.util.Arrays;

public class Location {
    public final double x, z;

    public Location(double x, double z) {
        this.x = x;
        this.z = z;
    }

    @Override
    public String toString() {
        double[] coords = {x, z}; // Simplified array initialization
        return Arrays.toString(coords); // Properly formats the array
    }
}

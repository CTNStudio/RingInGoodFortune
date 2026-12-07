package io.github.ctnstudio.ringingoodfortune.util.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

public final class BasinHeadLandingUtil {
    public static boolean crossesHeadFromAbove(AABB basinStart, AABB basinEnd, AABB headStart, AABB headEnd) {
        double initialGap = basinStart.minY - headStart.maxY;
        double finalGap = basinEnd.minY - headEnd.maxY;
        if (basinEnd.minY >= basinStart.minY || initialGap <= 0.0 || finalGap > 0.0) {
            return false;
        }

        double time = initialGap / (initialGap - finalGap);
        return overlapsAt(time, basinStart.minX, basinEnd.minX, basinStart.maxX, basinEnd.maxX,
                headStart.minX, headEnd.minX, headStart.maxX, headEnd.maxX)
                && overlapsAt(time, basinStart.minZ, basinEnd.minZ, basinStart.maxZ, basinEnd.maxZ,
                headStart.minZ, headEnd.minZ, headStart.maxZ, headEnd.maxZ);
    }

    private static boolean overlapsAt(double time, double firstMinStart, double firstMinEnd,
                                      double firstMaxStart, double firstMaxEnd, double secondMinStart,
                                      double secondMinEnd, double secondMaxStart, double secondMaxEnd) {
        return Math.min(Mth.lerp(time, firstMaxStart, firstMaxEnd), Mth.lerp(time, secondMaxStart, secondMaxEnd))
                > Math.max(Mth.lerp(time, firstMinStart, firstMinEnd), Mth.lerp(time, secondMinStart, secondMinEnd));
    }
}

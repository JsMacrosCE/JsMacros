package com.jsmacrosce.jsmacros.client.api.library.impl;

import net.minecraft.world.level.LevelHeightAccessor;

/**
 * Checks the parts of the World library helper that can run without a client level.
 */
public final class FWorldTest {
    private static int checks;

    public static void main(String[] args) {
        LevelHeightAccessor overworld = LevelHeightAccessor.create(-64, 384);
        check(FWorld.clampWorldY(overworld, -1000) == -64, "below the build limit clamps to minY");
        check(FWorld.clampWorldY(overworld, -64) == -64, "minY is inside the range");
        check(FWorld.clampWorldY(overworld, 0) == 0, "sea level is inside the range");
        check(FWorld.clampWorldY(overworld, 319) == 319, "maxY is inside the range");
        check(FWorld.clampWorldY(overworld, 320) == 319, "one block above the build limit clamps to maxY");
        check(FWorld.clampWorldY(overworld, 1000) == 319, "far above the build limit clamps to maxY");

        LevelHeightAccessor nether = LevelHeightAccessor.create(0, 256);
        check(FWorld.clampWorldY(nether, -1) == 0, "zero-min worlds clamp below zero to zero");
        check(FWorld.clampWorldY(nether, 256) == 255, "zero-min worlds use height minus one as maxY");

        System.out.println("FWorld: " + checks + " checks passed");
    }

    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}

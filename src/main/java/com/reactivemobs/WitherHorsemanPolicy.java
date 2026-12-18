package com.reactivemobs;

final class WitherHorsemanPolicy {
    static final float SPAWN_CHANCE = 0.15f;

    private WitherHorsemanPolicy() {}

    static boolean shouldSpawn(boolean witherSkeleton, boolean nether, boolean naturalSpawn,
                               boolean alreadyRolled, float roll) {
        return witherSkeleton && nether && naturalSpawn && !alreadyRolled
                && roll >= 0.0f && roll < SPAWN_CHANCE;
    }

    static boolean shouldUseBow(float roll) {
        return roll >= 0.0f && roll < 0.5f;
    }
}

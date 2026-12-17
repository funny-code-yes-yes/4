package com.reactivemobs;

final class VillageGolemDefensePolicy {
    private VillageGolemDefensePolicy() {}

    static boolean shouldContinueDefense(boolean golemAlive, boolean attackerAlive,
                                         boolean attackerIsHostile, long now, long expiresAt) {
        return golemAlive && attackerAlive && attackerIsHostile && now < expiresAt;
    }

    static boolean shouldRetarget(boolean defenseActive, boolean currentTargetIsPlayer,
                                  boolean currentTargetIsAttacker) {
        return defenseActive && !currentTargetIsPlayer && !currentTargetIsAttacker;
    }
}

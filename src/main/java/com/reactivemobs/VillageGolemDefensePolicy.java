package com.reactivemobs;

final class VillageGolemDefensePolicy {
    private static final double THREAT_RADIUS_SQUARED = 32.0 * 32.0;

    private VillageGolemDefensePolicy() {}

    static boolean shouldContinueDefense(boolean golemAlive, boolean attackerAlive,
                                         boolean attackerIsHostile, long now, long expiresAt) {
        return golemAlive && attackerAlive && attackerIsHostile && now < expiresAt;
    }

    static boolean shouldRetarget(boolean defenseActive, boolean currentTargetIsAttacker) {
        return defenseActive && !currentTargetIsAttacker;
    }

    static boolean shouldExtendDefense(boolean attackerAlive, boolean attackerIsHostile,
                                       boolean protectedResidentAlive, boolean targetsResident,
                                       double distanceSquared) {
        return attackerAlive && attackerIsHostile && protectedResidentAlive
                && (targetsResident || distanceSquared <= THREAT_RADIUS_SQUARED);
    }
}

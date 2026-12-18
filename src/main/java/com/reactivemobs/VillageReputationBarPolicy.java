package com.reactivemobs;

final class VillageReputationBarPolicy {
    private VillageReputationBarPolicy() {}

    static boolean shouldKeepActiveVillage(boolean sameDimension, boolean withinActiveRadius,
                                           boolean candidateIdentified, boolean sameVillage) {
        return sameDimension && withinActiveRadius && (!candidateIdentified || sameVillage);
    }
}

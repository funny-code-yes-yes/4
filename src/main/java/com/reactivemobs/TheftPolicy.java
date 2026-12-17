package com.reactivemobs;

final class TheftPolicy {
    private TheftPolicy() {}

    static boolean triggersTheft(boolean eligibleBlock, boolean playerPlaced, boolean creative) {
        return eligibleBlock && !playerPlaced && !creative;
    }

    static boolean isExemptDecoration(boolean flower, boolean torch, boolean fence,
                                     boolean fern, boolean button) {
        return flower || torch || fence || fern || button;
    }

    static boolean isExemptVillageBlock(boolean dirtPath, boolean sand) {
        return dirtPath || sand;
    }

    static boolean isVillageWoodTheft(boolean woodenBlock, boolean nearVillagerOrGolem) {
        return woodenBlock && nearVillagerOrGolem;
    }

    static boolean isFreeShareBlock(boolean crop, boolean freeShareBlock) {
        return crop || freeShareBlock;
    }

    static boolean isFreeTerrain(boolean shortGrass, boolean tallGrass,
                                 boolean grassBlock, boolean dirt) {
        return shortGrass || tallGrass || grassBlock || dirt;
    }

    static boolean isVillageProperty(boolean nearResidents, boolean villageFixture,
                                     boolean villageStorage, boolean nearStorageResidents,
                                     boolean villageWoodBlock, boolean freeShareBlock,
                                     boolean naturalTreeFeature, boolean villageStructure) {
        return isVillageProperty(nearResidents, villageFixture, villageStorage,
                nearStorageResidents, villageWoodBlock, freeShareBlock,
                naturalTreeFeature, villageStructure, false);
    }

    static boolean isVillageProperty(boolean nearResidents, boolean villageFixture,
                                     boolean villageStorage, boolean nearStorageResidents,
                                     boolean villageWoodBlock, boolean freeShareBlock,
                                     boolean naturalTreeFeature, boolean villageStructure,
                                     boolean freeTerrain) {
        boolean recognizedProperty = villageFixture || villageStorage || villageWoodBlock;
        return !freeShareBlock && !naturalTreeFeature && !freeTerrain
                && recognizedProperty
                && (villageStructure
                || (nearResidents && villageFixture)
                || (villageStorage && nearStorageResidents)
                || isVillageWoodTheft(villageWoodBlock, nearResidents));
    }
}

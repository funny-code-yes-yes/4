package com.reactivemobs;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

final class VillageIdentityPolicy {
    static final int MAX_CENTER_DRIFT = 48;

    private VillageIdentityPolicy() {}

    static boolean isSameVillageAnchor(long deltaX, long deltaZ) {
        return deltaX * deltaX + deltaZ * deltaZ
                <= (long) MAX_CENTER_DRIFT * MAX_CENTER_DRIFT;
    }

    static String nearestCanonicalAnchor(int x, int z, Collection<String> anchors) {
        String nearest = null;
        long nearestDistanceSquared = Long.MAX_VALUE;
        for (String anchor : anchors) {
            int separator = anchor.indexOf(',');
            if (separator <= 0) continue;
            try {
                int anchorX = Integer.parseInt(anchor.substring(0, separator));
                int anchorZ = Integer.parseInt(anchor.substring(separator + 1));
                long deltaX = (long) x - anchorX;
                long deltaZ = (long) z - anchorZ;
                long distanceSquared = deltaX * deltaX + deltaZ * deltaZ;
                if (isSameVillageAnchor(deltaX, deltaZ)
                        && distanceSquared < nearestDistanceSquared) {
                    nearest = anchor;
                    nearestDistanceSquared = distanceSquared;
                }
            } catch (NumberFormatException ignored) {
                // Skip malformed persisted coordinates.
            }
        }
        return nearest;
    }

    static List<String> matchingStorageKeys(String dimension, int x, int z,
                                            Collection<String> storageKeys) {
        List<String> matches = new ArrayList<>();
        for (String key : storageKeys) {
            int lastSeparator = key.lastIndexOf('|');
            int previousSeparator = lastSeparator <= 0
                    ? -1 : key.lastIndexOf('|', lastSeparator - 1);
            if (previousSeparator <= 0
                    || !key.substring(0, previousSeparator).equals(dimension)) continue;
            try {
                int keyX = Integer.parseInt(key.substring(previousSeparator + 1, lastSeparator));
                int keyZ = Integer.parseInt(key.substring(lastSeparator + 1));
                if (isSameVillageAnchor((long) x - keyX, (long) z - keyZ)) matches.add(key);
            } catch (NumberFormatException ignored) {
                // Skip malformed persisted keys.
            }
        }
        return matches;
    }
}

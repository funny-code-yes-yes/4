package com.reactivemobs;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, ReactiveMobs.MODID);
    public static final DeferredHolder<SoundEvent, SoundEvent> VILLAGE_HOSTILE =
            SOUNDS.register("village_hostile", () -> SoundEvent.createVariableRangeEvent(
                    Identifier.fromNamespaceAndPath(ReactiveMobs.MODID, "village_hostile")));

    private ModSounds() {}
}

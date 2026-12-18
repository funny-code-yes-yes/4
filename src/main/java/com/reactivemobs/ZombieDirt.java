package com.reactivemobs;

import java.util.HashMap;
import java.util.Map;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Frosted-ice style decay for ordinary dirt placed by shovel zombies. Saved with the world. */
@EventBusSubscriber(modid = "reactive_mobs")
public final class ZombieDirt extends SavedData {
    private static final String NAME = "reactive_mobs_zombie_dirt";
    private static final int MAX_AGE = 3;

    private static final class Decay {
        int age;
        long next;

        Decay(int age, long next) {
            this.age = age;
            this.next = next;
        }
    }

    private final Map<BlockPos, Decay> blocks = new HashMap<>();

    private static final Codec<ZombieDirt> CODEC = CompoundTag.CODEC.xmap(ZombieDirt::load, ZombieDirt::save);
    private static final SavedDataType<ZombieDirt> TYPE = new SavedDataType<>(
            Identifier.withDefaultNamespace(NAME), ZombieDirt::new, CODEC, DataFixTypes.LEVEL);

    private static ZombieDirt get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    private static ZombieDirt load(CompoundTag tag) {
        ZombieDirt data = new ZombieDirt();
        for (Tag entry : tag.getListOrEmpty("blocks")) {
            CompoundTag block = (CompoundTag) entry;
            data.blocks.put(BlockPos.of(block.getLongOr("pos", 0L)),
                    new Decay(block.getIntOr("age", 0), block.getLongOr("next", 0L)));
        }
        return data;
    }

    private CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        blocks.forEach((pos, decay) -> {
            CompoundTag block = new CompoundTag();
            block.putLong("pos", pos.asLong());
            block.putInt("age", decay.age);
            block.putLong("next", decay.next);
            list.add(block);
        });
        tag.put("blocks", list);
        return tag;
    }

    /** Call after a shovel zombie places dirt. First stage matches frosted ice: 3 to 6 seconds. */
    static void track(ServerLevel level, BlockPos pos) {
        ZombieDirt data = get(level);
        data.blocks.put(pos.immutable(),
                new Decay(0, level.getGameTime() + 60 + level.getRandom().nextInt(61)));
        data.setDirty();
    }

    // Dirt can grow grass while it waits; that is still the zombie's block.
    private static boolean stillDirt(BlockState state) {
        return state.is(Blocks.DIRT) || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.MYCELIUM);
    }

    private static int crackId(BlockPos pos) {
        // Negative so it never collides with an entity's own breaking animation.
        return -1 - (pos.hashCode() & 0x7fffffff);
    }

    private void forget(ServerLevel level, BlockPos pos) {
        if (blocks.remove(pos) != null) {
            level.destroyBlockProgress(crackId(pos), pos, -1);
            setDirty();
        }
    }

    @SubscribeEvent
    public static void onTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        ZombieDirt data = get(level);
        long now = level.getGameTime();
        for (BlockPos pos : data.blocks.keySet().toArray(BlockPos[]::new)) {
            Decay decay = data.blocks.get(pos);
            if (decay == null || now < decay.next || !level.isLoaded(pos)) continue;
            if (!stillDirt(level.getBlockState(pos))) {
                data.forget(level, pos);
                continue;
            }
            if (decay.age < MAX_AGE) {
                decay.age++;
                decay.next = now + 20 + level.getRandom().nextInt(21);
                level.destroyBlockProgress(crackId(pos), pos, decay.age * 3 - 1);
                data.setDirty();
            } else {
                data.forget(level, pos);
                level.destroyBlock(pos, false);
                // Like frosted ice, crumbling hurries along the blocks touching it.
                for (Direction direction : Direction.values()) {
                    Decay neighbor = data.blocks.get(pos.relative(direction));
                    if (neighbor != null) neighbor.next = Math.min(neighbor.next, now + 5);
                }
            }
        }
    }

    // A player breaking or replacing the block ends the tracking, so their own blocks are safe.
    @SubscribeEvent
    public static void onBreak(BreakBlockEvent event) {
        if (event.getLevel() instanceof ServerLevel level) get(level).forget(level, event.getPos());
    }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getLevel() instanceof ServerLevel level) get(level).forget(level, event.getPos());
    }
}

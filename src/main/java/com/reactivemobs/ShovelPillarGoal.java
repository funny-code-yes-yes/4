package com.reactivemobs;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.level.block.Blocks;

/** Lets a shovel zombie nerd-pole up to a player: center, jump, place dirt underfoot, repeat. */
final class ShovelPillarGoal extends Goal {
    private static final String BLOCKS = "rm_shovel_build_blocks";

    private final Zombie zombie;
    private BlockPos base;      // set while mid-jump
    private int jumpTicks;
    private int cooldown;

    ShovelPillarGoal(Zombie zombie) {
        this.zombie = zombie;
        setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
    }

    private int blocksLeft() {
        CompoundTag data = zombie.getPersistentData();
        return data.contains(BLOCKS) ? data.getInt(BLOCKS) : ShovelBuildPolicy.INITIAL_BLOCKS;
    }

    /** The player being climbed towards, or null if there is no reason to pole. */
    private Player target() {
        if (!zombie.isAlive() || zombie.isBaby() || blocksLeft() <= 0
                || !(zombie.getMainHandItem().getItem() instanceof ShovelItem)
                || !(zombie.getTarget() instanceof Player player)
                || !player.isAlive() || player.isCreative() || player.isSpectator()
                || Behaviors.isFleeing(zombie)) return null;
        double dx = player.getX() - zombie.getX();
        double dz = player.getZ() - zombie.getZ();
        if (dx * dx + dz * dz > ShovelBuildPolicy.MAX_HORIZONTAL_DISTANCE_SQUARED
                || player.blockPosition().getY() - zombie.blockPosition().getY()
                        < ShovelBuildPolicy.MIN_HEIGHT_DIFFERENCE) return null;
        return player;
    }

    private BlockPos feet() {
        return BlockPos.containing(zombie.getX(), zombie.getY() + 0.5, zombie.getZ());
    }

    private boolean hasRoom(BlockPos pos) {
        if (!zombie.level().getBlockState(pos).canBeReplaced()) return false;
        for (int dy = 1; dy <= 3; dy++) {
            BlockPos above = pos.above(dy);
            if (!zombie.level().getBlockState(above).getCollisionShape(zombie.level(), above).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private boolean inMeleeReach(Player player) {
        return zombie.isWithinMeleeAttackRange(player) && zombie.hasLineOfSight(player);
    }

    @Override
    public boolean canUse() {
        Player player = target();
        if (player == null || !zombie.onGround() || inMeleeReach(player)) return false;
        // Walk up close first, unless the path has already run out.
        double dx = player.getX() - zombie.getX();
        double dz = player.getZ() - zombie.getZ();
        if (dx * dx + dz * dz > 6.25 && !zombie.getNavigation().isDone()) return false;
        return hasRoom(feet()) && Behaviors.cannotReachCached(zombie, player, zombie.level().getGameTime());
    }

    @Override
    public boolean canContinueToUse() {
        if (base != null) return zombie.isAlive();
        Player player = target();
        if (player == null) return false;
        if (!zombie.onGround()) return true;
        return !inMeleeReach(player) && hasRoom(feet())
                && Behaviors.cannotReachCached(zombie, player, zombie.level().getGameTime());
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        zombie.getNavigation().stop();
    }

    @Override
    public void stop() {
        base = null;
        cooldown = 0;
    }

    @Override
    public void tick() {
        zombie.getNavigation().stop();
        if (zombie.getTarget() != null) zombie.getLookControl().setLookAt(zombie.getTarget(), 30f, 30f);
        BlockPos column = base != null ? base : feet();
        zombie.getMoveControl().setWantedPosition(
                column.getX() + 0.5, zombie.getY(), column.getZ() + 0.5, 1.0);

        if (base != null) {
            if (zombie.getY() >= base.getY() + 1.0) {
                place((ServerLevel) zombie.level());
                base = null;
            } else if (++jumpTicks > 20) {
                base = null;
            }
            return;
        }
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        double offX = zombie.getX() - (column.getX() + 0.5);
        double offZ = zombie.getZ() - (column.getZ() + 0.5);
        if (zombie.onGround() && offX * offX + offZ * offZ <= 0.04) {
            zombie.getJumpControl().jump();
            base = column;
            jumpTicks = 0;
        }
    }

    private void place(ServerLevel level) {
        cooldown = ShovelBuildPolicy.buildIntervalTicks(
                zombie.getMainHandItem().getDestroySpeed(Blocks.DIRT.defaultBlockState()));
        if (!level.getBlockState(base).canBeReplaced()
                || !level.setBlock(base, Blocks.DIRT.defaultBlockState(), 3)) return;
        Behaviors.playDirtPlaceSound(level, base);
        ZombieDirt.track(level, base);
        zombie.getPersistentData().putInt(BLOCKS, blocksLeft() - 1);
        Behaviors.forgetReach(zombie);
    }
}

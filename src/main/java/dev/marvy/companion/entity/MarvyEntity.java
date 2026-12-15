package dev.marvy.companion.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.passive.AllayEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import java.util.UUID;

/**
 * First functional Marvy companion entity.
 * The vanilla Allay appearance is temporary; custom adventurer visuals are next.
 */
public final class MarvyEntity extends AllayEntity {
    private static final String OWNER_NBT = "MarvyOwner";
    private static final String FOLLOWING_NBT = "MarvyFollowing";

    private UUID ownerUuid;
    private boolean followingPlayer = true;

    public MarvyEntity(EntityType<? extends AllayEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return AllayEntity.createAllayAttributes();
    }

    public void setOwner(ServerPlayerEntity owner) {
        this.ownerUuid = owner.getUuid();
    }

    public UUID getOwnerUuid() {
        return ownerUuid;
    }

    public boolean isOwnedBy(PlayerEntity player) {
        return ownerUuid != null && ownerUuid.equals(player.getUuid());
    }

    public void setFollowingPlayer(boolean following) {
        this.followingPlayer = following;
        if (!following) {
            getNavigation().stop();
        }
    }

    public boolean isFollowingPlayer() {
        return followingPlayer;
    }

    @Override
    public void tick() {
        super.tick();
        if (getEntityWorld().isClient() || !followingPlayer || getTarget() != null) {
            return;
        }

        // Only follow the player who summoned Marvy. Never switch to a stranger.
        if (ownerUuid == null || !(getEntityWorld() instanceof ServerWorld serverWorld)) {
            getNavigation().stop();
            return;
        }

        ServerPlayerEntity owner = serverWorld.getPlayerByUuid(ownerUuid);
        if (owner == null || owner.isSpectator()) {
            getNavigation().stop();
            return;
        }

        double distance = distanceTo(owner);
        if (distance > 3.0D) {
            getNavigation().startMovingTo(owner, 1.15D);
        } else {
            getNavigation().stop();
        }

        // Catch up if the owner gets far away, but only within the same world.
        if (distance > 24.0D && !owner.isRemoved()) {
            teleport(owner.getX(), owner.getY(), owner.getZ(), true);
        }
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (ownerUuid != null) {
            nbt.putUuid(OWNER_NBT, ownerUuid);
        }
        nbt.putBoolean(FOLLOWING_NBT, followingPlayer);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        ownerUuid = nbt.containsUuid(OWNER_NBT) ? nbt.getUuid(OWNER_NBT).orElse(null) : null;
        followingPlayer = !nbt.contains(FOLLOWING_NBT) || nbt.getBoolean(FOLLOWING_NBT);
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }
}

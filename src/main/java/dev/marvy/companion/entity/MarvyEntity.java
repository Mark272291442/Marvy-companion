package dev.marvy.companion.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.AllayEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.world.World;

import java.util.UUID;

/**
 * First functional Marvy companion entity.
 * The vanilla Allay appearance is temporary; custom adventurer visuals are next.
 */
public final class MarvyEntity extends AllayEntity {
    private static final String OWNER_KEY = "MarvyOwner";
    private static final String FOLLOWING_KEY = "MarvyFollowing";

    private UUID ownerUuid;
    private boolean followingPlayer = true;

    public MarvyEntity(EntityType<? extends AllayEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return AllayEntity.createAllayAttributes()
                .add(EntityAttributes.ATTACK_DAMAGE, 4.0D);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        // Marvy only attacks targets explicitly threatening her owner.
        goalSelector.add(2, new MeleeAttackGoal(this, 1.2D, true));
    }

    public void setOwner(PlayerEntity owner) {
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
        if (getEntityWorld().isClient()) return;

        // Only follow or defend the player who summoned Marvy.
        if (ownerUuid == null || !(getEntityWorld() instanceof ServerWorld serverWorld)) {
            getNavigation().stop();
            return;
        }

        PlayerEntity owner = serverWorld.getPlayerByUuid(ownerUuid);
        if (owner == null || owner.isSpectator()) {
            getNavigation().stop();
            setTarget(null);
            return;
        }

        // Defend only against hostile mobs currently targeting the owner.
        if (getTarget() == null || !getTarget().isAlive()) {
            HostileEntity threat = getEntityWorld().getEntitiesByClass(
                    HostileEntity.class,
                    owner.getBoundingBox().expand(10.0D),
                    hostile -> hostile.isAlive() && hostile.getTarget() == owner
            ).stream().min(java.util.Comparator.comparingDouble(this::squaredDistanceTo)).orElse(null);
            if (threat != null) {
                setTarget(threat);
                getNavigation().stop();
                return;
            }
        }
        if (getTarget() != null) return;

        if (!followingPlayer) {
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
    protected void writeCustomData(WriteView view) {
        super.writeCustomData(view);
        if (ownerUuid != null) {
            view.putString(OWNER_KEY, ownerUuid.toString());
        }
        view.putBoolean(FOLLOWING_KEY, followingPlayer);
    }

    @Override
    protected void readCustomData(ReadView view) {
        super.readCustomData(view);
        String savedOwner = view.getString(OWNER_KEY, "");
        ownerUuid = null;
        if (!savedOwner.isBlank()) {
            try {
                ownerUuid = UUID.fromString(savedOwner);
            } catch (IllegalArgumentException ignored) {
                // Ignore invalid data and leave Marvy unowned rather than crashing world load.
            }
        }
        followingPlayer = view.getBoolean(FOLLOWING_KEY, true);
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }
}

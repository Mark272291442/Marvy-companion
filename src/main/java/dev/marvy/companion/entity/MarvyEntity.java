package dev.marvy.companion.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.passive.AllayEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

/**
 * First functional Marvy companion entity.
 * The vanilla Allay appearance is temporary; custom adventurer visuals are next.
 */
public final class MarvyEntity extends AllayEntity {
    private boolean followingPlayer = true;

    public MarvyEntity(EntityType<? extends AllayEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return AllayEntity.createAllayAttributes();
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
        if (!getEntityWorld().isClient() && followingPlayer && getTarget() == null) {
            PlayerEntity player = getEntityWorld().getClosestPlayer(this, 24.0);
            if (player != null && distanceTo(player) > 3.0F) {
                getNavigation().startMovingTo(player, 1.15);
            } else if (player != null) {
                getNavigation().stop();
            }
        }
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }
}

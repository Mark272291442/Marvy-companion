package dev.marvy.companion.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.passive.AllayEntity;
import net.minecraft.world.World;

/**
 * Initial spawnable companion entity. The first renderer uses the vanilla Allay
 * model as a safe visual placeholder while the custom adventurer model is built.
 */
public final class MarvyEntity extends AllayEntity {
    public MarvyEntity(EntityType<? extends AllayEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return AllayEntity.createAllayAttributes();
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }
}

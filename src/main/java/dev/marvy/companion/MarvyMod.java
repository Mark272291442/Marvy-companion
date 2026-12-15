package dev.marvy.companion;

import dev.marvy.companion.entity.MarvyEntity;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnReason;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import static net.minecraft.server.command.CommandManager.literal;

public final class MarvyMod implements ModInitializer {
    public static final String MOD_ID = "marvy";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final RegistryKey<EntityType<?>> MARVY_KEY =
            RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(MOD_ID, "marvy"));

    public static final EntityType<MarvyEntity> MARVY = Registry.register(
            Registries.ENTITY_TYPE,
            MARVY_KEY,
            EntityType.Builder.<MarvyEntity>create(MarvyEntity::new, SpawnGroup.CREATURE)
                    .dimensions(0.6F, 1.0F)
                    .build(MARVY_KEY)
    );

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(MARVY, MarvyEntity.createAttributes());

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(literal("marvy")
                        .then(literal("summon").executes(context -> {
                            ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                            BlockPos spawnPos = player.getBlockPos().offset(player.getHorizontalFacing(), 2);
                            MarvyEntity marvy = MARVY.spawn(
                                    context.getSource().getWorld(),
                                    spawnPos,
                                    SpawnReason.COMMAND
                            );
                            if (marvy == null) {
                                context.getSource().sendError(Text.literal("Marvy could not spawn here."));
                                return 0;
                            }
                            marvy.setOwner(player);
                            marvy.setCustomName(Text.literal("Marvy"));
                            marvy.setCustomNameVisible(true);
                            marvy.setPersistent();
                            marvy.setFollowingPlayer(true);
                            context.getSource().sendFeedback(() -> Text.literal("Marvy has joined your world."), false);
                            return 1;
                        }))
                        .then(literal("follow").executes(context -> {
                            ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                            MarvyEntity marvy = nearestMarvy(player);
                            if (marvy == null) {
                                context.getSource().sendError(Text.literal("No Marvy nearby. Use /marvy summon first."));
                                return 0;
                            }
                            marvy.setFollowingPlayer(true);
                            context.getSource().sendFeedback(() -> Text.literal("Marvy will follow you."), false);
                            return 1;
                        }))
                        .then(literal("stay").executes(context -> {
                            ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                            MarvyEntity marvy = nearestMarvy(player);
                            if (marvy == null) {
                                context.getSource().sendError(Text.literal("No Marvy nearby."));
                                return 0;
                            }
                            marvy.setFollowingPlayer(false);
                            context.getSource().sendFeedback(() -> Text.literal("Marvy will stay here."), false);
                            return 1;
                        }))
                )
        );

        LOGGER.info("Marvy Companion registered. Commands: /marvy summon, /marvy follow, /marvy stay");
    }

    private static MarvyEntity nearestMarvy(ServerPlayerEntity player) {
        List<MarvyEntity> nearby = player.getEntityWorld().getEntitiesByClass(
                MarvyEntity.class,
                player.getBoundingBox().expand(32.0),
                entity -> entity.isOwnedBy(player)
        );
        MarvyEntity nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (MarvyEntity entity : nearby) {
            double distance = player.squaredDistanceTo(entity);
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = entity;
            }
        }
        return nearest;
    }
}

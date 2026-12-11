package dk.magnusjensen.jademoddedentities.integrations.guardvillagers;

import dk.magnusjensen.jademoddedentities.Constants;
import dk.magnusjensen.jademoddedentities.integrations.JadeRegistration;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.GameProfileCache;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import snownee.jade.api.*;
import snownee.jade.api.config.IPluginConfig;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.UUID;

/**
 * Fabric copy of the NeoForge Guard Villagers provider, for mrsterner's Fabric/Quilt port.
 * The port's jar can't be remapped by Loom, so GuardEntity is looked up by name. The methods used
 * are the mod's own (not Minecraft's), so their names are the same in dev and production.
 */
public enum GuardVillagersComponentProvider implements IEntityComponentProvider, IServerDataProvider<EntityAccessor>, JadeRegistration {
    INSTANCE;

    private static final ResourceLocation UID = Constants.rl("guard_villagers");
    private static final String GUARD_CLASS = "dev.sterner.guardvillagers.common.entity.GuardEntity";

    private static final String OWNER = "Owner";

    private Class<? extends Entity> guardClass;
    private MethodHandle isFollowing;
    private MethodHandle isPatrolling;
    private MethodHandle getOwnerId;

    @SuppressWarnings("unchecked")
    private boolean lookup() {
        if (guardClass != null) {
            return true;
        }
        try {
            Class<?> clazz = Class.forName(GUARD_CLASS);
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            isFollowing = lookup.findVirtual(clazz, "isFollowing", MethodType.methodType(boolean.class));
            isPatrolling = lookup.findVirtual(clazz, "isPatrolling", MethodType.methodType(boolean.class));
            getOwnerId = lookup.findVirtual(clazz, "getOwnerId", MethodType.methodType(UUID.class));
            guardClass = (Class<? extends Entity>) clazz;
            return true;
        } catch (ReflectiveOperationException e) {
            Constants.LOG.error("Guard Villagers (Fabric) integration disabled: could not find {}", GUARD_CLASS, e);
            return false;
        }
    }

    @Override
    public void initClient(IWailaClientRegistration registration) {
        if (lookup()) {
            registration.registerEntityComponent(INSTANCE, guardClass);
        }
    }

    @Override
    public void init(IWailaCommonRegistration registration) {
        if (lookup()) {
            registration.registerEntityDataProvider(INSTANCE, guardClass);
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        Entity guard = accessor.getEntity();
        UUID ownerId = invoke(getOwnerId, guard);

        if (Boolean.TRUE.equals(invoke(isFollowing, guard)) && ownerId != null) {
            tooltip.add(Component.translatable("jme.guard_villagers.following", ownerName(guard, ownerId, accessor))
                    .withStyle(ChatFormatting.GREEN));
        } else if (Boolean.TRUE.equals(invoke(isPatrolling, guard))) {
            tooltip.add(Component.translatable("jme.guard_villagers.patrolling").withStyle(ChatFormatting.AQUA));
        } else {
            tooltip.add(Component.translatable("jme.guard_villagers.idle").withStyle(ChatFormatting.GRAY));
        }
    }

    private static String ownerName(Entity guard, UUID ownerId, EntityAccessor accessor) {
        String serverName = accessor.getServerData().getString(OWNER);
        if (!serverName.isEmpty()) {
            return serverName;
        }

        Player player = guard.level().getPlayerByUUID(ownerId);
        return player != null ? player.getGameProfile().getName() : "???";
    }

    @Override
    public void appendServerData(CompoundTag tag, EntityAccessor accessor) {
        UUID ownerId = invoke(getOwnerId, accessor.getEntity());
        if (ownerId == null) {
            return;
        }

        MinecraftServer server = accessor.getLevel().getServer();
        GameProfileCache profileCache = server != null ? server.getProfileCache() : null;
        if (profileCache != null) {
            profileCache.get(ownerId).ifPresent(profile -> tag.putString(OWNER, profile.getName()));
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T invoke(MethodHandle handle, Entity guard) {
        try {
            return (T) handle.invoke(guard);
        } catch (Throwable e) {
            return null;
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}

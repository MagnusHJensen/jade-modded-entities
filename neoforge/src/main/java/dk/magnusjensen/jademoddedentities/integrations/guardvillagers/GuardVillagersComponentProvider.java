package dk.magnusjensen.jademoddedentities.integrations.guardvillagers;

import dk.magnusjensen.jademoddedentities.Constants;
import dk.magnusjensen.jademoddedentities.integrations.JadeRegistration;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.UsernameCache;
import snownee.jade.api.*;
import snownee.jade.api.config.IPluginConfig;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.UUID;

public enum GuardVillagersComponentProvider implements IEntityComponentProvider, IServerDataProvider<EntityAccessor>, JadeRegistration {
    INSTANCE;

    private static final ResourceLocation UID = Constants.rl("guard_villagers");

    private static final String OWNER = "Owner";

    @Override
    public void initClient(IWailaClientRegistration registration) {
        registration.registerEntityComponent(INSTANCE, Guard.class);
    }

    @Override
    public void init(IWailaCommonRegistration registration) {
        registration.registerEntityDataProvider(INSTANCE, Guard.class);
    }

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        Guard guard = (Guard) accessor.getEntity();

        if (guard.isFollowing() && guard.getOwnerId() != null) {
            tooltip.add(Component.translatable("jme.guard_villagers.following", ownerName(guard, accessor))
                    .withStyle(ChatFormatting.GREEN));
        } else if (guard.isPatrolling()) {
            tooltip.add(Component.translatable("jme.guard_villagers.patrolling").withStyle(ChatFormatting.AQUA));
        } else {
            tooltip.add(Component.translatable("jme.guard_villagers.idle").withStyle(ChatFormatting.GRAY));
        }
    }

    private static String ownerName(Guard guard, EntityAccessor accessor) {
        String serverName = accessor.getServerData().getString(OWNER);
        if (!serverName.isEmpty()) {
            return serverName;
        }

        Player player = guard.level().getPlayerByUUID(guard.getOwnerId());
        return player != null ? player.getGameProfile().getName() : "???";
    }

    @Override
    public void appendServerData(CompoundTag tag, EntityAccessor accessor) {
        UUID ownerId = ((Guard) accessor.getEntity()).getOwnerId();
        if (ownerId == null) {
            return;
        }

        String name = UsernameCache.getLastKnownUsername(ownerId);
        if (name != null) {
            tag.putString(OWNER, name);
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}

package dk.magnusjensen.jademoddedentities.integrations.mca;

import dk.magnusjensen.jademoddedentities.Constants;
import dk.magnusjensen.jademoddedentities.integrations.JadeRegistration;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.*;
import snownee.jade.api.config.IPluginConfig;

public enum MCAComponentProvider implements IEntityComponentProvider, IServerDataProvider<EntityAccessor>, JadeRegistration {
    INSTANCE;

    private static final ResourceLocation UID = Constants.rl("mca");


    @Override
    public void initClient(IWailaClientRegistration registration) {
        registration.registerEntityComponent(INSTANCE, VillagerEntityMCA.class);
    }

    @Override
    public void init(IWailaCommonRegistration registration) {
        registration.registerEntityDataProvider(INSTANCE, VillagerEntityMCA.class);
    }

    @Override
    public void appendTooltip(ITooltip iTooltip, EntityAccessor entityAccessor, IPluginConfig iPluginConfig) {
        var villager = (VillagerEntityMCA) entityAccessor.getEntity();
        iTooltip.add(villager.getVillagerBrain().getMood().getText().plainCopy().append(" • ").append(villager.getVillagerBrain().getPersonality().getName()));

        var maritalStatus = entityAccessor.getServerData().getString("MaritalStatus");
        iTooltip.add(Component.literal(maritalStatus).append(" • ").append(String.format("%d hearts", villager.getVillagerBrain().getMemoriesForPlayer(entityAccessor.getPlayer()).getHearts())));
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag compoundTag, EntityAccessor entityAccessor) {
        var villager = (VillagerEntityMCA) entityAccessor.getEntity();
        var maritalStatus = "Single";
        if (villager.getRelationships().isEngaged()) {
            maritalStatus ="Engaged";
        } else if (villager.getRelationships().isPromised()) {
            maritalStatus = "Promised";
        } else if (villager.getRelationships().isMarried()) {
            maritalStatus = "Married";
        }

        compoundTag.putString("MaritalStatus", maritalStatus);
    }
}

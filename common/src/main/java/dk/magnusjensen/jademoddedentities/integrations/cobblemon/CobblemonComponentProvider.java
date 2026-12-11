package dk.magnusjensen.jademoddedentities.integrations.cobblemon;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Gender;
import com.cobblemon.mod.common.pokemon.Pokemon;
import dk.magnusjensen.jademoddedentities.Constants;
import dk.magnusjensen.jademoddedentities.integrations.JadeRegistration;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.*;
import snownee.jade.api.config.IPluginConfig;

public enum CobblemonComponentProvider implements IEntityComponentProvider, IServerDataProvider<EntityAccessor>, JadeRegistration {
    INSTANCE;

    private static final ResourceLocation UID = Constants.rl("cobblemon");

    private static final String LEVEL = "Level";
    private static final String GENDER = "Gender";
    private static final String SHINY = "Shiny";
    private static final String ALPHA = "Alpha";
    private static final String WILD = "Wild";
    private static final String NPC = "Npc";

    @Override
    public void initClient(IWailaClientRegistration registration) {
        registration.registerEntityComponent(INSTANCE, PokemonEntity.class);
    }

    @Override
    public void init(IWailaCommonRegistration registration) {
        registration.registerEntityDataProvider(INSTANCE, PokemonEntity.class);
    }

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains(LEVEL)) {
            return;
        }

        MutableComponent line = Component.translatable("jme.cobblemon.level", data.getInt(LEVEL));

        switch (data.getString(GENDER)) {
            case "MALE" -> line.append(separator()).append(Component.literal("♂").withStyle(ChatFormatting.BLUE));
            case "FEMALE" -> line.append(separator()).append(Component.literal("♀").withStyle(ChatFormatting.LIGHT_PURPLE));
            default -> {}
        }

        if (data.getBoolean(SHINY)) {
            line.append(separator()).append(Component.translatable("jme.cobblemon.shiny").withStyle(ChatFormatting.GOLD));
        }

        if (data.getBoolean(ALPHA)) {
            line.append(separator()).append(Component.translatable("jme.cobblemon.alpha").withStyle(ChatFormatting.RED));
        }

        tooltip.add(line);

        PokemonEntity entity = (PokemonEntity) accessor.getEntity();
        if (entity.isBattling()) {
            tooltip.add(Component.translatable("jme.cobblemon.battling").withStyle(ChatFormatting.YELLOW));
        } else if (data.getBoolean(WILD)) {
            tooltip.add(Component.translatable("jme.cobblemon.wild").withStyle(ChatFormatting.GRAY));
        } else if (data.getBoolean(NPC)) {
            tooltip.add(Component.translatable("jme.cobblemon.npc").withStyle(ChatFormatting.GRAY));
        }
    }

    private static Component separator() {
        return Component.literal(" • ");
    }

    @Override
    public void appendServerData(CompoundTag tag, EntityAccessor accessor) {
        Pokemon pokemon = ((PokemonEntity) accessor.getEntity()).getPokemon();

        tag.putInt(LEVEL, pokemon.getLevel());
        Gender gender = pokemon.getGender();
        tag.putString(GENDER, gender.name());
        tag.putBoolean(SHINY, pokemon.getShiny());
        tag.putBoolean(ALPHA, pokemon.isAlpha());
        tag.putBoolean(WILD, pokemon.isWild());
        tag.putBoolean(NPC, pokemon.isNPCOwned());
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}

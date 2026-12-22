package dk.magnusjensen.jademoddedentities.integrations.swem;

import com.alaharranhonor.swcore.api.AnimalGenetics;
import com.alaharranhonor.swcore.api.AnimalSpecies;
import com.alaharranhonor.swcore.api.AnimalState;
import com.alaharranhonor.swcore.api.AnimalTraining;
import com.alaharranhonor.swcore.api.HeightRange;
import com.alaharranhonor.swcore.genetics.BreedMix;
import com.alaharranhonor.swcore.genetics.Genetics;
import com.alaharranhonor.swemcommon.entity.horse.AbstractSwemHorse;
import com.alaharranhonor.swemcommon.entity.horse.progression.HorseAffinity;
import com.alaharranhonor.swemcommon.entity.horse.progression.HorseTraining;
import com.alaharranhonor.swemcommon.genetics.ColorName;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.util.StringUtil;
import java.util.Comparator;
import dk.magnusjensen.jademoddedentities.Constants;
import dk.magnusjensen.jademoddedentities.integrations.JadeRegistration;
import dk.magnusjensen.jademoddedentities.utilities.Utils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec2;
import snownee.jade.api.*;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.config.IWailaConfig;
import snownee.jade.impl.ui.HealthElement;
import snownee.jade.impl.ui.TextElement;

public enum SWEMComponentProvider implements IEntityComponentProvider, JadeRegistration {
    INSTANCE;


    private static final ResourceLocation UID = Constants.rl("swem");
    private static final ResourceLocation SWEM_LEVELS = Constants.rl("swem.levels");
    private static final ResourceLocation SWEM_GENDER = Constants.rl("swem.gender");
    public static final ResourceLocation SWEM_COAT = Constants.rl("swem.coat");
    private static final ResourceLocation SWEM_BREED = Constants.rl("swem.breed");
    private static final ResourceLocation SWEM_HEIGHT = Constants.rl("swem.height");
    private static final ResourceLocation SWEM_NEEDS = Constants.rl("swem.needs");
    private static final ResourceLocation SWEM_BREEDING = Constants.rl("swem.breeding");
    private static final ResourceLocation HIDE_DEFAULT = Constants.rl("swem.hide_default");

    @Override
    public void appendTooltip(ITooltip iTooltip, EntityAccessor entityAccessor, IPluginConfig iPluginConfig) {
        var entity = entityAccessor.getEntity();
        if (!(entity instanceof AbstractSwemHorse swemHorse)) {
            return;
        }

        this.addSWEMLevels(iTooltip, swemHorse, iPluginConfig, entityAccessor.showDetails());
        this.addSWEMGender(iTooltip, swemHorse, iPluginConfig);
        this.addSWEMBreed(iTooltip, swemHorse, iPluginConfig);
        this.addSWEMCoat(iTooltip, swemHorse, iPluginConfig);

        if (entityAccessor.showDetails()) {
            this.addSWEMNeeds(iTooltip, swemHorse, iPluginConfig);
            this.addSWEMBreedingInfo(iTooltip, swemHorse, iPluginConfig);
        }
    }

    public void addSWEMLevels(ITooltip tooltip, AbstractSwemHorse swemHorse, IPluginConfig config, boolean isDetailed) {
        if (!config.get(SWEM_LEVELS)) {
            return;
        }

        var affinity = HorseAffinity.levelName(AnimalState.affinity(swemHorse));

        if (!isDetailed) {
            tooltip.add(Component.translatable("jme.swem.levels", affinity,
                skillName(swemHorse, AnimalTraining.Skill.SPEED),
                skillName(swemHorse, AnimalTraining.Skill.JUMP),
                skillName(swemHorse, AnimalTraining.Skill.HEALTH)));
        } else {
            // Two skills per row, with XP towards the next level
            tooltip.add(affinity);
            tooltip.append(Component.literal("  "));
            tooltip.append(skillProgress(swemHorse, AnimalTraining.Skill.SPEED));
            tooltip.add(skillProgress(swemHorse, AnimalTraining.Skill.JUMP));
            tooltip.append(Component.literal("  "));
            tooltip.append(skillProgress(swemHorse, AnimalTraining.Skill.HEALTH));
        }
    }

    private static Component skillProgress(AbstractSwemHorse horse, AnimalTraining.Skill skill) {
        var steps = AnimalTraining.steps(horse, skill);
        var name = HorseTraining.levelName(skill, steps);
        if (steps >= skill.maxSteps()) {
            return Component.translatable("jme.swem.max", name);
        }
        return Component.translatable("jme.swem.xp", name,
            Math.round(AnimalTraining.xp(horse, skill)), Math.round(AnimalTraining.required(horse, skill)));
    }

    private static Component skillName(AbstractSwemHorse horse, AnimalTraining.Skill skill) {
        return HorseTraining.levelName(skill, AnimalTraining.steps(horse, skill));
    }

    public void addSWEMGender(ITooltip tooltip, AbstractSwemHorse swemHorse, IPluginConfig config) {
        if (!config.get(SWEM_GENDER)) {
            return;
        }
        var element = new HealthElement(1, 0);
        if (swemHorse.isInLove()) {
            element = new HealthElement(1, 1);
        }

        tooltip.add(Component.translatable("jme.swem.gender", getGenderName(swemHorse)));

        var isFertile = !AnimalState.isInfertile(swemHorse);
        if (isFertile) {
            // Only add love heart if fertile
            tooltip.append(element.translate(new Vec2(4, 0)));
        }

        if (AnimalState.isPregnant(swemHorse)) {
            var offset = new Vec2(9, 0);
            if (!isFertile) {
                offset = new Vec2(4, 0);
            }
            tooltip.append(new TextElement(Component.literal("Pregnancy: " + AnimalState.pregnancyPercent(swemHorse) + "%"))
                .translate(offset));
        }
    }

    private static Component getGenderName(AbstractSwemHorse swemHorse) {
        var breeding = swemHorse.getBreeding();
        if (AnimalState.isMale(swemHorse) && AnimalState.isInfertile(swemHorse) && !swemHorse.isBaby()) {
            return Component.translatable("horse.swem.gender.gelding");
        }
        return breeding.getName();
    }

    public void addSWEMBreed(ITooltip tooltip, AbstractSwemHorse horse, IPluginConfig config) {
        if (config.get(SWEM_BREED)) {
            var breed = breedName(horse);
            if (breed != null) {
                tooltip.add(breed);
            }
        }
    }

    private static Component breedName(AbstractSwemHorse horse) {
        if (Genetics.has(horse)) {
            var mix = Genetics.breeds(horse);
            if (mix != null && !mix.isEmpty()) {
                var shares = mix.shares().stream()
                    .sorted(Comparator.comparingDouble(BreedMix.Share::percent).reversed())
                    .limit(3)
                    .toList();
                if (shares.size() == 1) {
                    return nameOf(shares.get(0).breed());
                }
                var out = Component.empty();
                for (int i = 0; i < shares.size(); i++) {
                    if (i > 0) out.append(Component.literal(", "));
                    var share = shares.get(i);
                    out.append(nameOf(share.breed()));
                    out.append(Component.literal(" " + Math.round(share.percent() / BreedMix.WHOLE * 100) + "%"));
                }
                return out;
            }
        }
        return AnimalSpecies.breed(horse).map(SWEMComponentProvider::nameOf).orElse(null);
    }

    private static Component nameOf(ResourceLocation breed) {
        var path = breed.getPath();
        var slash = path.lastIndexOf('/');
        if (slash >= 0) path = path.substring(slash + 1);
        for (var key : new String[]{"swem.genetics.breed." + path, "breed." + breed.getNamespace() + "." + path}) {
            if (I18n.exists(key)) {
                return Component.translatable(key);
            }
        }
        return Component.literal(Utils.titleCase(path));
    }

    public void addSWEMNeeds(ITooltip tooltip, AbstractSwemHorse horse, IPluginConfig config) {
        if (!config.get(SWEM_NEEDS)) {
            return;
        }

        var line = Component.translatable("jme.swem.need." + AnimalState.worstNeed(horse).name().toLowerCase());
        if (AnimalState.isHungry(horse)) {
            line.append(Component.literal(" \u2022 ")).append(Component.translatable("jme.swem.hungry"));
        }
        if (AnimalState.isThirsty(horse)) {
            line.append(Component.literal(" \u2022 ")).append(Component.translatable("jme.swem.thirsty"));
        }
        tooltip.add(line);
    }

    public void addSWEMBreedingInfo(ITooltip tooltip, AbstractSwemHorse horse, IPluginConfig config) {
        if (!config.get(SWEM_BREEDING) || horse.isBaby()) {
            return;
        }

        var line = Component.empty();
        var births = AnimalState.births(horse);
        var cap = AnimalState.birthsCap(horse);
        line.append(cap.isPresent()
            ? Component.translatable("jme.swem.foals.cap", births, cap.getAsInt())
            : Component.translatable("jme.swem.foals", births));

        line.append(Component.literal(" \u2022 "));
        if (AnimalState.isInfertile(horse)) {
            line.append(Component.translatable("swem.breeding.infertile"));
        } else {
            var cooldown = horse.getBreeding().getBreedCooldown();
            line.append(cooldown > 0
                ? Component.translatable("jme.swem.cooldown", StringUtil.formatTickDuration(cooldown, 20f))
                : Component.translatable("jme.swem.ready"));
        }
        tooltip.add(line);
    }

    public void addSWEMCoat(ITooltip tooltip, AbstractSwemHorse swemHorse, IPluginConfig config) {
        var showCoat = config.get(SWEM_COAT);
        if (showCoat) {
            tooltip.add(coatName(swemHorse), SWEM_COAT);
        }

        if (config.get(SWEM_HEIGHT)) {
            // Shares the (short) coat line to keep the tooltip compact
            AnimalGenetics.height(swemHorse).ifPresent(inches -> {
                var height = Component.translatable("jme.swem.height", HeightRange.hands(inches));
                if (showCoat) {
                    tooltip.append(Component.literal(" \u2022 "));
                    tooltip.append(height);
                } else {
                    tooltip.add(height);
                }
            });
        }
    }

    private static Component coatName(AbstractSwemHorse swemHorse) {
        if (Genetics.has(swemHorse)) {
            var genes = Genetics.genes(swemHorse);
            if (genes != null) {
                return ColorName.of(genes);
            }
        }
        return Component.literal(Utils.titleCase(swemHorse.getCoatBehavior().coat().id().getPath()));
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void initClient(IWailaClientRegistration registration) {
        registration.registerEntityComponent(INSTANCE, AbstractSwemHorse.class);
        registration.addConfig(SWEM_LEVELS, true);
        registration.addConfig(SWEM_GENDER, true);
        registration.addConfig(SWEM_COAT, true);
        registration.addConfig(SWEM_BREED, true);
        registration.addConfig(SWEM_HEIGHT, true);
        registration.addConfig(SWEM_NEEDS, true);
        registration.addConfig(SWEM_BREEDING, true);
        registration.addConfig(HIDE_DEFAULT, true);

        registration.addTooltipCollectedCallback((iTooltip, accessor) -> {
            if (!(accessor.getAccessorType() == EntityAccessor.class)) {
                return;
            }

            EntityAccessor entityAccessor = (EntityAccessor) accessor;
            var entity = entityAccessor.getEntity();
            if (!(entity instanceof AbstractSwemHorse)) {
                return;
            }

            if (IWailaConfig.get().getPlugin().get(HIDE_DEFAULT) && IWailaConfig.get().getPlugin().get(UID)) {
                iTooltip.getTooltip().remove(JadeIds.MC_POTION_EFFECTS);
                iTooltip.getTooltip().remove(JadeIds.MC_HORSE_STATS);
                iTooltip.getTooltip().remove(JadeIds.MC_ENTITY_ARMOR);
            }
        });
    }

    @Override
    public void init(IWailaCommonRegistration registration) {
    }
}

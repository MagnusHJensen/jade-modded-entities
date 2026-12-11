package dk.magnusjensen.jademoddedentities;

import dk.magnusjensen.jademoddedentities.integrations.cobblemon.CobblemonComponentProvider;
import dk.magnusjensen.jademoddedentities.integrations.mca.MCAComponentProvider;
import dk.magnusjensen.jademoddedentities.integrations.vanilla.VillagerComponentProvider;
import dk.magnusjensen.jademoddedentities.platform.Services;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class JadeModdedEntitiesPlugin implements IWailaPlugin {
    @Override
    public void register(IWailaCommonRegistration registration) {
        IWailaPlugin.super.register(registration);

        VillagerComponentProvider.INSTANCE.init(registration);

        if (Services.PLATFORM.isModLoaded("mca")) {
            MCAComponentProvider.INSTANCE.init(registration);
        }

        if (Services.PLATFORM.isModLoaded("cobblemon")) {
            CobblemonComponentProvider.INSTANCE.init(registration);
        }

        // We delegate registration to the individual component, to avoid loading class references of optional mods.
        Services.PLATFORM.registerIntegrations(registration);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        IWailaPlugin.super.registerClient(registration);

        VillagerComponentProvider.INSTANCE.initClient(registration);

        if (Services.PLATFORM.isModLoaded("mca")) {
            MCAComponentProvider.INSTANCE.initClient(registration);
        }

        if (Services.PLATFORM.isModLoaded("cobblemon")) {
            CobblemonComponentProvider.INSTANCE.initClient(registration);
        }

        // We delegate registration to the individual component, to avoid loading class references of optional mods.
        Services.PLATFORM.registerClientIntegrations(registration);
    }
}

package io.github.twister716.unimats.platform.neoforge;

//? if neoforge {
import io.github.twister716.unimats.compat.mekanism.MekanismChemicals;
import mekanism.api.MekanismAPI;
import net.neoforged.neoforge.registries.RegisterEvent;

final class MekanismRegistration {
    private MekanismRegistration() {
    }

    static void register(RegisterEvent event) {
        event.register(MekanismAPI.CHEMICAL_REGISTRY_NAME, helper -> MekanismChemicals.register(helper::register));
    }
}
//?}

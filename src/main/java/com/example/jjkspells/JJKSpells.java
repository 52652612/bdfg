package com.example.jjkspells;

import com.example.jjkspells.registry.JJKEffects;
import com.example.jjkspells.registry.JJKSpellRegistry;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.common.Mod;

@Mod(JJKSpells.MODID)
public class JJKSpells {
    public static final String MODID = "jjkspells";

    public JJKSpells(IEventBus modBus, ModContainer container) {
        JJKSpellRegistry.SPELLS.register(modBus);
        JJKEffects.EFFECTS.register(modBus);
        container.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }
}

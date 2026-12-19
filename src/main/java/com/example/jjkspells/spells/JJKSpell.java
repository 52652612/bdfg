package com.example.jjkspells.spells;

import com.example.jjkspells.JJKSpells;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import net.minecraft.resources.ResourceLocation;

/** База для всех заклинаний мода: убирает шаблонный код. */
public abstract class JJKSpell extends AbstractSpell {
    private final ResourceLocation spellId;
    private final CastType castType;
    private final DefaultConfig config;

    protected JJKSpell(String name, ResourceLocation school, SpellRarity minRarity, int maxLevel,
                       int cooldownSeconds, CastType castType, int castTimeTicks,
                       int baseMana, int manaPerLevel, int basePower, int powerPerLevel) {
        this.spellId = ResourceLocation.fromNamespaceAndPath(JJKSpells.MODID, name);
        this.castType = castType;
        this.config = new DefaultConfig()
                .setMinRarity(minRarity)
                .setSchoolResource(school)
                .setMaxLevel(maxLevel)
                .setCooldownSeconds(cooldownSeconds)
                .build();
        this.castTime = castTimeTicks;
        this.baseManaCost = baseMana;
        this.manaCostPerLevel = manaPerLevel;
        this.baseSpellPower = basePower;
        this.spellPowerPerLevel = powerPerLevel;
    }

    @Override public ResourceLocation getSpellResource() { return spellId; }
    @Override public DefaultConfig getDefaultConfig() { return config; }
    @Override public CastType getCastType() { return castType; }
}

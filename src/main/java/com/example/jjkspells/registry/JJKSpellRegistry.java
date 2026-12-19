package com.example.jjkspells.registry;

import com.example.jjkspells.JJKSpells;
import com.example.jjkspells.spells.*;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class JJKSpellRegistry {
    public static final DeferredRegister<AbstractSpell> SPELLS =
            DeferredRegister.create(SpellRegistry.SPELL_REGISTRY_KEY, JJKSpells.MODID);

    private static Supplier<AbstractSpell> reg(AbstractSpell spell) {
        return SPELLS.register(spell.getSpellName(), () -> spell);
    }

    // Хигурума
    public static final Supplier<AbstractSpell> JUDGMENT_DOMAIN = reg(new JudgmentDomainSpell());
    public static final Supplier<AbstractSpell> CONFISCATION = reg(new ConfiscationSpell());
    public static final Supplier<AbstractSpell> EXECUTIONER_SWORD = reg(new ExecutionerSwordSpell());
    public static final Supplier<AbstractSpell> JUDGEMAN_GAVEL = reg(new JudgemanGavelSpell());
    // Сукуна
    public static final Supplier<AbstractSpell> DISMANTLE = reg(new DismantleSpell());
    public static final Supplier<AbstractSpell> CLEAVE_WEB = reg(new CleaveWebSpell());
    public static final Supplier<AbstractSpell> FUGA = reg(new FugaSpell());
    public static final Supplier<AbstractSpell> WORLD_SLASH = reg(new WorldSlashSpell());
    public static final Supplier<AbstractSpell> MALEVOLENT_SHRINE = reg(new MalevolentShrineSpell());
    // Махорага
    public static final Supplier<AbstractSpell> MAHORAGA_WHEEL = reg(new MahoragaWheelSpell());
    public static final Supplier<AbstractSpell> MAHORAGA_MIGHT = reg(new MahoragaMightSpell());
}

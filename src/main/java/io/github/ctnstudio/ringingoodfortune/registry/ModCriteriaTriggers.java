package io.github.ctnstudio.ringingoodfortune.registry;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.advancement.SimpleEventTrigger;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCriteriaTriggers {
    private static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
            DeferredRegister.create(Registries.TRIGGER_TYPE, RingInGoodFortune.MOD_ID);

    public static final DeferredHolder<CriterionTrigger<?>, SimpleEventTrigger> SNAP_POP =
            TRIGGERS.register("snap_pop", SimpleEventTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, SimpleEventTrigger> SPARKLER_NIGHT =
            TRIGGERS.register("sparkler_night", SimpleEventTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, SimpleEventTrigger> BOW_SHOT =
            TRIGGERS.register("bow_shot", SimpleEventTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, SimpleEventTrigger> BLAST_FISHING =
            TRIGGERS.register("blast_fishing", SimpleEventTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, SimpleEventTrigger> CHEST_PRANK =
            TRIGGERS.register("chest_prank", SimpleEventTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, SimpleEventTrigger> SKY_RIDER =
            TRIGGERS.register("sky_rider", SimpleEventTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, SimpleEventTrigger> BASIN_HEAD =
            TRIGGERS.register("basin_head", SimpleEventTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, SimpleEventTrigger> KITCHEN_GOD_OFFERING =
            TRIGGERS.register("kitchen_god_offering", SimpleEventTrigger::new);

    private ModCriteriaTriggers() {}

    public static void register(IEventBus bus) {
        TRIGGERS.register(bus);
    }
}

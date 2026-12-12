package top.ctnstudio.ringingoodfortune.common.advancement;

import com.google.gson.JsonObject;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;

public final class SimpleEventTrigger extends SimpleCriterionTrigger<AbstractCriterionTriggerInstance> {
	private final ResourceLocation id;

	public SimpleEventTrigger(String name) {
		id = RingInGoodFortune.identifier(name);
	}

	@Override
	public ResourceLocation getId() {
		return id;
	}

	@Override
	protected AbstractCriterionTriggerInstance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
		return new AbstractCriterionTriggerInstance(id, player) {};
	}

	public void trigger(ServerPlayer player) {
		trigger(player, instance -> true);
	}
}

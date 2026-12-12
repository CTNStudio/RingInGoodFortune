package top.ctnstudio.ringingoodfortune.events;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.item.firecracker.IronBasinItem;

import java.util.UUID;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID)
public final class BasinEquipmentEvents {
	private static final AttributeModifier HEAD_ARMOR = new AttributeModifier(
			UUID.fromString("3451992c-ad7e-4a37-b883-8bea12d32444"), "Basin head armor", 1, AttributeModifier.Operation.ADDITION);

	@SubscribeEvent
	public static void headArmor(ItemAttributeModifierEvent event) {
		if (event.getSlotType() != EquipmentSlot.HEAD) return;
		var stack = event.getItemStack();
		if (stack.getItem() instanceof IronBasinItem || stack.is(Items.BUCKET)) {
			event.addModifier(Attributes.ARMOR, HEAD_ARMOR);
		}
	}
}

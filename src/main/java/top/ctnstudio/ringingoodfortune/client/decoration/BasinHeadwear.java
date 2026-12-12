package top.ctnstudio.ringingoodfortune.client.decoration;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.resource.ModGeoResources;
import top.ctnstudio.ringingoodfortune.registry.ModItems;

public enum BasinHeadwear {
	BASIN("iron_basin", 6, 1.0F),
	BUCKET("iron_bucket", 11, 1.18F);

	public static final ContextKey<BasinHeadwear> WORN = new ContextKey<>(RingInGoodFortune.identifier("basin_headwear"));

	public static void register(RegisterRenderStateModifiersEvent event) {
		event.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
			@Override
			public <T extends Avatar & ClientAvatarEntity> void accept(T avatar, AvatarRenderState state) {
				state.setRenderData(WORN, of(avatar.getItemBySlot(EquipmentSlot.HEAD)));
			}
		});
	}

	private static final float RIM_ABOVE_NECK = 5.0F / 16;
	private final String name;
	private final int height;
	private final float widthScale;
	private FixtureMesh body;
	private FixtureMesh handle;

	BasinHeadwear(String name, int height, float widthScale) {
		this.name = name;
		this.height = height;
		this.widthScale = widthScale;
	}

	public static @Nullable BasinHeadwear of(ItemStack head) {
		if (head.is(ModItems.IRON_BASIN.get())) return BASIN;
		return head.is(Items.BUCKET) ? BUCKET : null;
	}

	public static void reload(ResourceManager resources) {
		for (var headwear : values()) headwear.bake(resources);
	}

	private void bake(ResourceManager resources) {
		var geometry = FixtureMesh.geometry(resources, RingInGoodFortune.identifier("geckolib/models/entity/" + name + ".json"));
		var texture = ModGeoResources.texture(name);
		body = new FixtureMesh(texture);
		body.bake(geometry, "root", 0);
		if (this == BUCKET) {
			handle = new FixtureMesh(texture);
			handle.bake(geometry, "handle", -10);
		}
	}

	void alignRim(PoseStack poses) {
		poses.translate(0, -RIM_ABOVE_NECK - height / 16.0F, 0);
		poses.scale(widthScale, 1, widthScale);
	}

	static void foldHandle(PoseStack poses) {
		poses.translate(0, 10.0F / 16, 0);
		poses.mulPose(Axis.XP.rotationDegrees(90));
	}

	public void render(PoseStack poses, SubmitNodeCollector buffers, int light) {
		alignRim(poses);
		body.draw(poses, buffers, light);
		if (handle != null) {
			foldHandle(poses);
			handle.draw(poses, buffers, light);
		}
	}
}

package top.ctnstudio.ringingoodfortune.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.tags.BlockTags;
import top.ctnstudio.ringingoodfortune.client.render.granular.GranularPass;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Blocks;
import top.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import top.ctnstudio.ringingoodfortune.common.entity.granular.GranularPile;
import top.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;

public final class GranularRenderer extends EntityRenderer<GranularPile> {
	private final BlockRenderDispatcher blocks;

	public GranularRenderer(EntityRendererProvider.Context context) {
		super(context);
		blocks = context.getBlockRenderDispatcher();
	}

	@Override
	public void render(GranularPile pile, float yaw, float partialTick, PoseStack poses, MultiBufferSource buffer, int light) {
		if (pile.units() <= 0) return;
		var client = Minecraft.getInstance();
		var relative = pile.getPosition(partialTick).add(0, pile.grainLift(), 0).subtract(client.gameRenderer.getMainCamera().getPosition());
		var rotation = pile.basinId() >= 0 && pile.level().getEntity(pile.basinId()) instanceof FlyingBasinEntity holder
				? EntityContactBoxes.rotation(holder, partialTick) : pile.grainRotation(partialTick);
		var material = pile.material().is(Blocks.SNOW) ? Blocks.SNOW_BLOCK.defaultBlockState() : pile.material();
		var sprite = blocks.getBlockModel(material).getParticleIcon();
		var shape = pile.sculpture();
		if (shape == null && GranularPass.enqueue(pile.getId(), pile.units(), pile.grainMode(), relative, rotation,
				sprite, light, material.is(BlockTags.SNOW))) return;
		poses.pushPose();
		poses.translate(0, pile.grainLift(), 0);
		poses.mulPose(rotation);
		var vertices = new PileVertices(poses.last(), buffer.getBuffer(RenderType.entityCutout(InventoryMenu.BLOCK_ATLAS)), sprite, light);
		if (shape != null) PileShape.sculpted(vertices, shape);
		else PileShape.draw(vertices, pile.units(), pile.grainMode());
		poses.popPose();
	}

	@Override
	public ResourceLocation getTextureLocation(GranularPile pile) {
		return InventoryMenu.BLOCK_ATLAS;
	}
}

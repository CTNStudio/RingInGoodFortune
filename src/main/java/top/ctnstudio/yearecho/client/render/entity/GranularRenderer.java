package top.ctnstudio.yearecho.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Blocks;
import top.ctnstudio.yearecho.common.entity.firecracker.FlyingBasinEntity;
import top.ctnstudio.yearecho.common.entity.granular.GranularPile;
import top.ctnstudio.yearecho.util.collision.EntityContactBoxes;

public final class GranularRenderer extends EntityRenderer<GranularPile> {
	private final BlockRenderDispatcher blocks;

	public GranularRenderer(EntityRendererProvider.Context context) {
		super(context);
		blocks = context.getBlockRenderDispatcher();
	}

	@Override
	public void render(GranularPile pile, float yaw, float partialTick, PoseStack poses, MultiBufferSource buffer, int light) {
		if (pile.units() <= 0) return;
		var rotation = pile.basinId() >= 0 && pile.level().getEntity(pile.basinId()) instanceof FlyingBasinEntity holder
				? EntityContactBoxes.rotation(holder, partialTick) : pile.grainRotation(partialTick);
		var material = pile.material().is(Blocks.SNOW) ? Blocks.SNOW_BLOCK.defaultBlockState() : pile.material();
		var sprite = blocks.getBlockModel(material).getParticleIcon();
		poses.pushPose();
		poses.mulPose(rotation);
		var vertices = new PileVertices(poses.last(), buffer.getBuffer(RenderType.entityCutout(InventoryMenu.BLOCK_ATLAS)), sprite, light);
		PileShape.draw(vertices, pile.units(), pile.grainMode());
		poses.popPose();
	}

	public static void grain(BlockState material, PoseStack poses, MultiBufferSource buffer, int light, float size) {
		var sprite = Minecraft.getInstance().getBlockRenderer().getBlockModel(material).getParticleIcon();
		var vertices = new PileVertices(poses.last(), buffer.getBuffer(RenderType.entityCutout(InventoryMenu.BLOCK_ATLAS)), sprite, light);
		PileUv.box(vertices,-size/2,-size/2,-size/2,size,size,size);
	}

	@Override
	public ResourceLocation getTextureLocation(GranularPile pile) {
		return InventoryMenu.BLOCK_ATLAS;
	}
}

package io.github.ctnstudio.ringingoodfortune.client;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.firecracker.FirecrackerBlock;
import io.github.ctnstudio.ringingoodfortune.firecracker.FirecrackerBlockEntity;
import io.github.ctnstudio.ringingoodfortune.firecracker.FirecrackerBurstPayload;
import io.github.ctnstudio.ringingoodfortune.firecracker.FirecrackerContent;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class FirecrackerClientRegistration {
    @SubscribeEvent
    public static void registerPayload(RegisterPayloadHandlersEvent event) {
        FirecrackerBurstPayload.register(event,
                (payload, context) -> FirecrackerClient.burst(context.player().level(), payload.position()));
    }

    @SubscribeEvent
    public static void registerDecorations(RegisterItemDecorationsEvent event) {
        event.register(FirecrackerContent.ITEM.get(), (graphics, font, stack, x, y) -> {
            FirecrackerClient.drawBar(graphics, stack, x + 2, y + 13);
            return false;
        });
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(FirecrackerContent.PROJECTILE.get(), ThrownItemRenderer::new);
        event.registerBlockEntityRenderer(FirecrackerContent.BLOCK_ENTITY.get(), context -> new BlockSparks());
    }

    private static final class BlockSparks implements BlockEntityRenderer<FirecrackerBlockEntity> {
        private final Map<FirecrackerBlockEntity, Long> lastSpark = new WeakHashMap<>();

        @Override
        public void render(FirecrackerBlockEntity block, float partialTick, PoseStack pose,
                MultiBufferSource buffers, int light, int overlay) {
            var level = block.getLevel();
            if (level == null || !block.getBlockState().getValue(FirecrackerBlock.LIT)) {
                return;
            }
            long now = level.getGameTime();
            if (now % 3 == 0 && !Long.valueOf(now).equals(lastSpark.put(block, now))) {
                FirecrackerClient.spark(level, Vec3.atLowerCornerOf(block.getBlockPos()).add(0.5, 0.16, 0.10));
            }
        }
    }
}

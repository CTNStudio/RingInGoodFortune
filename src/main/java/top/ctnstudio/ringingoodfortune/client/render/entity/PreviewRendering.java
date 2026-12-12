package top.ctnstudio.ringingoodfortune.client.render.entity;

import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public final class PreviewRendering {
	public static final int VALID_COLOR = 0x70FFFFFF;
	public static final int INVALID_COLOR = 0x70FF5050;

	private PreviewRendering() {
	}

	public static RenderType renderType(RigEntityRenderState state, Identifier texture) {
		return Boolean.TRUE.equals(state.getGeckolibData(RigEntityRenderState.PREVIEW))
				? RenderTypes.entityTranslucent(texture, false)
				: RenderTypes.entityCutout(texture);
	}
}

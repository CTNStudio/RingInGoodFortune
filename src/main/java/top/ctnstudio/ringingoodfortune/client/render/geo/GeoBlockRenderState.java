package top.ctnstudio.ringingoodfortune.client.render.geo;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.util.HashMap;
import java.util.Map;

public class GeoBlockRenderState extends BlockEntityRenderState implements GeoRenderState {
	private final Map<DataTicket<?>, Object> dataMap = new HashMap<>();

	@Override
	public <D> void addGeckolibData(@NonNull DataTicket<D> dataTicket, @NonNull D data) {
		dataMap.put(dataTicket, data);
	}

	@Override
	public boolean hasGeckolibData(@NonNull DataTicket<?> dataTicket) {
		return dataMap.containsKey(dataTicket);
	}

	@SuppressWarnings("UnstableApiUsage")
	@Override
	public @NotNull Map<DataTicket<?>, Object> getDataMap() {
		return dataMap;
	}
}

package top.ctnstudio.ringingoodfortune.client.render.entity;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;

import java.util.HashMap;
import java.util.Map;

public class RigEntityRenderState extends EntityRenderState implements GeoRenderState {
	public static final DataTicket<Double> PIVOT_Y = DataTicket.create("rig_pivot_y", Double.class);
	public static final DataTicket<Quaternionf> ROTATION = DataTicket.create("rig_rotation", Quaternionf.class);
	public static final DataTicket<Double> OFFSET_Z = DataTicket.create("rig_offset_z", Double.class);
	public static final DataTicket<Float> SCALE = DataTicket.create("rig_scale", Float.class);
	public static final DataTicket<Float> SHAKE_X = DataTicket.create("rig_shake_x", Float.class);
	public static final DataTicket<Float> SHAKE_Z = DataTicket.create("rig_shake_z", Float.class);
	public static final DataTicket<Boolean> MODEL_IS_BUCKET = DataTicket.create("rig_model_bucket", Boolean.class);
	public static final DataTicket<Boolean> MODEL_IS_MATCH = DataTicket.create("rig_model_match", Boolean.class);
	public static final DataTicket<Boolean> MODEL_IS_WATER = DataTicket.create("rig_model_water", Boolean.class);
	public static final DataTicket<Integer> POPPED_COUNT = DataTicket.create("rig_popped_count", Integer.class);
	public static final DataTicket<Boolean> PREVIEW = DataTicket.create("rig_preview", Boolean.class);

	private final Map<DataTicket<?>, Object> dataMap = new HashMap<>();

	@Override
	public <D> void addGeckolibData(DataTicket<D> dataTicket, D data) {
		dataMap.put(dataTicket, data);
	}

	@Override
	public boolean hasGeckolibData(DataTicket<?> dataTicket) {
		return dataMap.containsKey(dataTicket);
	}

	@Override
	public @NotNull Map<DataTicket<?>, Object> getDataMap() {
		return dataMap;
	}
}

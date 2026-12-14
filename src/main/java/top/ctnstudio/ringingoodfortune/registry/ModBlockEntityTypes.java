package top.ctnstudio.ringingoodfortune.registry;

import top.ctnstudio.ringingoodfortune.common.decoration.FestivalFixture;
import top.ctnstudio.ringingoodfortune.common.decoration.PaperEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.blockentity.firecracker.FirecrackerBlockEntity;
import top.ctnstudio.ringingoodfortune.common.blockentity.firecracker.FuseWireBlockEntity;
import top.ctnstudio.ringingoodfortune.common.blockentity.geo.GeoPropBlockEntity;

@SuppressWarnings("DataFlowIssue")
public final class ModBlockEntityTypes {
	public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
			DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RingInGoodFortune.MOD_ID);

	public static final RegistryObject<BlockEntityType<FirecrackerBlockEntity>> FIRECRACKER =
			BLOCK_ENTITIES.register("firecracker", () ->
					BlockEntityType.Builder.of(FirecrackerBlockEntity::new,
							ModBlocks.FIRECRACKER.get(),
							ModBlocks.MATCH_CRACKER.get()).build(null));

	public static final RegistryObject<BlockEntityType<GeoPropBlockEntity>> GEO_PROP =
			BLOCK_ENTITIES.register("geo_prop", () ->
					BlockEntityType.Builder.of(GeoPropBlockEntity::new,
							ModBlocks.TWO_STAGE_FIRECRACKER.get(),
							ModBlocks.FESTIVAL_FIREWORK.get(),
							ModBlocks.BIG_FIREWORK.get(),
							ModBlocks.FIRECRACKER_STRING.get(),
							ModBlocks.EXPLOSIVE_BAMBOO.get()).build(null));

	public static final RegistryObject<BlockEntityType<FuseWireBlockEntity>> FUSE_WIRE =
			BLOCK_ENTITIES.register("fuse_wire", () ->
					BlockEntityType.Builder.of(FuseWireBlockEntity::new,
							ModBlocks.FUSE.get(),
							ModBlocks.FAST_FUSE.get(),
							ModBlocks.STRONG_FUSE.get()).build(null));

	public static final RegistryObject<BlockEntityType<PaperEntity>> PAPER =
			BLOCK_ENTITIES.register("paper", () ->
					BlockEntityType.Builder.of(PaperEntity::new,
							ModBlocks.FU.get(), ModBlocks.DIAMOND_PAINTING.get(),
							ModBlocks.QIN_QIONG_PRINT.get(), ModBlocks.YUCHI_GONG_PRINT.get(),
							ModBlocks.VERTICAL_COUPLET.get(),
							ModBlocks.COUPLET_BANNER.get()).build(null));

	public static final RegistryObject<BlockEntityType<FestivalFixture.Display>> FESTIVAL_FIXTURE =
			BLOCK_ENTITIES.register("festival_fixture", () ->
					BlockEntityType.Builder.of(FestivalFixture.Display::new,
							ModBlocks.RED_LANTERN.get(), ModBlocks.FESTIVAL_LANTERN.get(),
							ModBlocks.MEDIUM_RED_LANTERN.get(), ModBlocks.LARGE_RED_LANTERN.get(),
							ModBlocks.MEDIUM_FESTIVAL_LANTERN.get(), ModBlocks.LARGE_FESTIVAL_LANTERN.get(),
							ModBlocks.INCENSE_BURNER.get(),
							ModBlocks.INCENSE.get()).build(null));
}

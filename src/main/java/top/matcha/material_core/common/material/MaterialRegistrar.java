package top.matcha.material_core.common.material;

import lombok.experimental.UtilityClass;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import top.matcha.material_core.MaterialCore;
import top.matcha.material_core.compat.ICheckModLoaded;
import top.matcha.material_core.compat.mekanism.MekanismMaterialCompat;

@UtilityClass
public class MaterialRegistrar {
	public void register(MaterialDefinition material) {
		if (material.typeCount() == 0) {
			MaterialCore.LOGGER.warn("Material {} declares no type, skipping", material.id());
			return;
		}

		for (IMaterialType type : material.types()) {
			try {
				if (type.register(material)) {
					MaterialAssets.tags(material, type);
				}
			} catch (Exception exception) {
				MaterialCore.LOGGER.error("Failed to register {} for material {}", material.id(), type.id(), exception);
			}
		}
	}

	public boolean registerType(MaterialDefinition material, IMaterialType type) {
		IMaterialKind kind = type.kind();

		if (MaterialKinds.ITEM.equals(kind)) {
			registerItem(material, type);
			return true;
		}

		if (MaterialKinds.BLOCK.equals(kind)) {
			registerBlock(material, type);
			return true;
		}

		if (MaterialKinds.FLUID.equals(kind)) {
			registerFluid(material, type);
			return true;
		}

		if (MaterialKinds.SLURRY.equals(kind)) {
			return registerSlurry(material, type);
		}

		throw new IllegalStateException("Material type %s uses custom kind %s, override IMaterialType#register(MaterialDefinition)".formatted(type.id(), kind.id()));
	}

	public void registerItem(MaterialDefinition material, IMaterialType type) {
		ResourceLocation id = material.id(type);

		MaterialRegistration.add(Registries.ITEM, id, () -> {
			return type.createItem(material);
		});
		MaterialAssets.itemModel(material, type);
		MaterialAssets.itemName(id);
	}

	public void registerBlock(MaterialDefinition material, IMaterialType type) {
		ResourceLocation id = material.id(type);
		DeferredHolder<Block, Block> block = DeferredHolder.create(Registries.BLOCK, id);
		// 声明材料时注册表仍冻结，方块在注册事件中构造。
		MaterialRegistration.add(Registries.BLOCK, id, () -> type.createBlock(material, BlockBehaviour.Properties.of()
				.strength(material.getHardness(), material.getResistance())
				.sound(blockSound(material))));
		MaterialRegistration.add(Registries.ITEM, id, () -> new BlockItem(block.get(), new Item.Properties()));

		MaterialAssets.blockAssets(material, type);
		MaterialAssets.blockName(id);
		MaterialAssets.blockLootTable(id);

		// 方块专属标签: 挖掘工具与挖掘等级
		MaterialAssets.blockTag(ResourceLocation.parse("minecraft:mineable/pickaxe"), id);

		ResourceLocation level = material.level().id();

		if (level != null) {
			MaterialAssets.blockTag(level, id);
		}
	}

	public void registerFluid(MaterialDefinition material, IMaterialType type) {
		ResourceLocation id = material.id(type);
		ResourceLocation flowingId = flowingFluidId(id);
		ResourceLocation bucketId = bucketId(id);

		FluidType fluidType = type.createFluidType(material);

		DeferredHolder<Fluid, Fluid> still = DeferredHolder.create(Registries.FLUID, id);
		DeferredHolder<Fluid, Fluid> flowing = DeferredHolder.create(Registries.FLUID, flowingId);
		DeferredHolder<Item, Item> bucket = DeferredHolder.create(Registries.ITEM, bucketId);
		BaseFlowingFluid.Properties properties = new BaseFlowingFluid.Properties(() -> fluidType, still, flowing)
				.bucket(bucket);

		MaterialRegistration.add(NeoForgeRegistries.Keys.FLUID_TYPES, id, () -> fluidType);
		MaterialRegistration.add(Registries.FLUID, id, () -> new BaseFlowingFluid.Source(properties));
		MaterialRegistration.add(Registries.FLUID, flowingId, () -> new BaseFlowingFluid.Flowing(properties));
		MaterialRegistration.add(Registries.ITEM, bucketId, () -> new BucketItem(still.get(), new Item.Properties()
				.craftRemainder(Items.BUCKET)
				.stacksTo(1)));

		MaterialAssets.bucketModel(material, type);
		MaterialAssets.itemName(bucketId);
	}

	public ResourceLocation flowingFluidId(ResourceLocation fluidId) {
		return ResourceLocation.fromNamespaceAndPath(fluidId.getNamespace(), fluidId.getPath() + "_flowing");
	}

	public ResourceLocation bucketId(ResourceLocation fluidId) {
		return ResourceLocation.fromNamespaceAndPath(fluidId.getNamespace(), fluidId.getPath() + "_bucket");
	}

	public boolean registerSlurry(MaterialDefinition material, IMaterialType type) {
		if (!ICheckModLoaded.hasMekanism()) {
			MaterialCore.LOGGER.warn("Material {} declares {} but Mekanism is not loaded, skipping", material.id(), type.id());
			return false;
		}

		MekanismMaterialCompat.register(material, type);
		return true;
	}

	private SoundType blockSound(MaterialDefinition material) {
		SoundType sound = material.getSound();
		return sound == null ? SoundType.METAL : sound;
	}
}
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
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.ForgeRegistries;
import top.matcha.material_core.MaterialCore;
import top.matcha.material_core.compat.ICheckModLoaded;
import top.matcha.material_core.compat.mekanism.MekanismMaterialCompat;

import java.util.concurrent.atomic.AtomicReference;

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
		Block block = type.createBlock(material, BlockBehaviour.Properties.of()
				.strength(material.getHardness(), material.getResistance())
				.sound(blockSound(material)));

		MaterialRegistration.add(Registries.BLOCK, id, () -> {
			return block;
		});
		MaterialRegistration.add(Registries.ITEM, id, () -> {
			return new BlockItem(block, new Item.Properties());
		});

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

		AtomicReference<ForgeFlowingFluid.Source> still = new AtomicReference<>();
		AtomicReference<ForgeFlowingFluid.Flowing> flowing = new AtomicReference<>();
		AtomicReference<Item> bucket = new AtomicReference<>();

		ForgeFlowingFluid.Properties properties = new ForgeFlowingFluid.Properties(() -> {
			return fluidType;
		}, still::get, flowing::get).bucket(bucket::get);

		MaterialRegistration.add(ForgeRegistries.Keys.FLUID_TYPES, id, () -> {
			return fluidType;
		});
		MaterialRegistration.add(Registries.FLUID, id, () -> {
			ForgeFlowingFluid.Source fluid = new ForgeFlowingFluid.Source(properties);
			still.set(fluid);
			return fluid;
		});
		MaterialRegistration.add(Registries.FLUID, flowingId, () -> {
			ForgeFlowingFluid.Flowing fluid = new ForgeFlowingFluid.Flowing(properties);
			flowing.set(fluid);
			return fluid;
		});
		MaterialRegistration.add(Registries.ITEM, bucketId, () -> {
			Item item = new BucketItem(still::get, new Item.Properties()
					.craftRemainder(Items.BUCKET)
					.stacksTo(1));
			bucket.set(item);
			return item;
		});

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
package top.matcha.material_core.client.material;

import lombok.experimental.UtilityClass;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.model.DynamicFluidContainerModel;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import top.matcha.material_core.MaterialCore;
import top.matcha.material_core.api.register.fluid.BasicFluidExtensions;
import top.matcha.material_core.api.register.fluid.BasicFluidType;
import top.matcha.material_core.common.material.IMaterialType;
import top.matcha.material_core.common.material.MaterialDefinition;
import top.matcha.material_core.common.material.MaterialKinds;
import top.matcha.material_core.common.material.MaterialManager;
import top.matcha.material_core.common.material.MaterialRegistrar;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = MaterialCore.MODID, value = Dist.CLIENT)
@UtilityClass
public class MaterialClientColors {
	@SubscribeEvent
	public void onClientExtensions(RegisterClientExtensionsEvent event) {
		// 扩展只在客户端注册，服务端无需加载渲染类。
		for (FluidType fluid : NeoForgeRegistries.FLUID_TYPES) {
			if (fluid instanceof BasicFluidType type) {
				event.registerFluidType(new BasicFluidExtensions(type), type);
			}
		}
	}

	@SubscribeEvent
	public void onItemColors(RegisterColorHandlersEvent.Item event) {
		List<Item> buckets = new ArrayList<>();

		for (MaterialDefinition material : MaterialManager.materials()) {
			int primary = material.primaryColor();
			int secondary = material.secondaryColor();

			for (IMaterialType type : material.types()) {
				// 物品 / 方块物品
				Item item = BuiltInRegistries.ITEM.get(material.id(type));

				if (item != null && item != Items.AIR) {
					int layer1 = type.tintsSecondary() ? secondary : 0xFFFFFFFF;

					event.register((stack, tint) -> {
						return switch (tint) {
							case 0 -> primary;
							case 1 -> layer1;
							default -> 0xFFFFFFFF;
						};
					}, item);
				}

				// 流体桶: 桶里的流体是分开的一层(tint index 1), 使用动态桶模型的着色器
				if (type.kind().equals(MaterialKinds.FLUID)) {
					Item bucket = BuiltInRegistries.ITEM.get(MaterialRegistrar.bucketId(material.id(type)));

					if (bucket != null && bucket != Items.AIR) {
						buckets.add(bucket);
					}
				}
			}
		}

		if (!buckets.isEmpty()) {
			event.register(new DynamicFluidContainerModel.Colors(), buckets.toArray(Item[]::new));
		}
	}

	@SubscribeEvent
	public void onBlockColors(RegisterColorHandlersEvent.Block event) {
		for (MaterialDefinition material : MaterialManager.materials()) {
			int color = material.primaryColor();

			for (IMaterialType type : material.types()) {
				Block block = BuiltInRegistries.BLOCK.get(material.id(type));

				if (block == Blocks.AIR) {
					continue;
				}

				event.register((state, level, pos, tint) -> {
					return color;
				}, block);
			}
		}
	}
}
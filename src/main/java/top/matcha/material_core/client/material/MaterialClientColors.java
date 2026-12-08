package top.matcha.material_core.client.material;

import lombok.experimental.UtilityClass;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.model.DynamicFluidContainerModel;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import top.matcha.material_core.MaterialCore;
import top.matcha.material_core.common.material.IMaterialType;
import top.matcha.material_core.common.material.MaterialDefinition;
import top.matcha.material_core.common.material.MaterialKinds;
import top.matcha.material_core.common.material.MaterialManager;
import top.matcha.material_core.common.material.MaterialRegistrar;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = MaterialCore.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
@UtilityClass
public class MaterialClientColors {
	@SubscribeEvent
	public void onItemColors(RegisterColorHandlersEvent.Item event) {
		List<Item> buckets = new ArrayList<>();

		for (MaterialDefinition material : MaterialManager.materials()) {
			int primary = material.primaryColor();
			int secondary = material.secondaryColor();

			for (IMaterialType type : material.types()) {
				// 物品 / 方块物品
				Item item = ForgeRegistries.ITEMS.getValue(material.id(type));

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

				// 流体桶: 桶里的流体是分开的一层(tint index 1), 用 Forge 自带的实现
				if (type.kind().equals(MaterialKinds.FLUID)) {
					Item bucket = ForgeRegistries.ITEMS.getValue(MaterialRegistrar.bucketId(material.id(type)));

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
				Block block = ForgeRegistries.BLOCKS.getValue(material.id(type));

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
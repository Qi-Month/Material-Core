package top.matcha.material_core.common.material;

import lombok.experimental.UtilityClass;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModLoader;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jetbrains.annotations.Nullable;
import top.matcha.material_core.MaterialCore;
import top.matcha.material_core.common.material.event.RegisterMaterialEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@UtilityClass
public class MaterialManager {
	private final List<MaterialDefinition> MATERIALS = new ArrayList<>();
	private final Map<ResourceLocation, MaterialDefinition> BY_ID = new LinkedHashMap<>();

	private boolean initialized;

	public void bootstrap(IEventBus modBus) {
		modBus.addListener(MaterialManager::onNewRegistry);
		modBus.addListener(MaterialManager::onRegister);
		modBus.addListener(MaterialManager::onBuildCreativeTabContents);
	}

	private void onNewRegistry(NewRegistryEvent event) {
		if (initialized) {
			return;
		}

		initialized = true;

		RegisterMaterialEvent materialEvent = new RegisterMaterialEvent();

		// 所有模组先声明材料，再统一生成注册项。
		ModLoader.postEventWrapContainerInModOrder(materialEvent);

		MaterialKubeJSHook.post(materialEvent);

		for (MaterialDefinition material : materialEvent.getMaterials()) {
			// 材料自己没指定标签页时, 用事件上的默认值
			if (material.getCreativeTab() == null && materialEvent.getCreativeTab() != null) {
				material.setCreativeTab(materialEvent.getCreativeTab());
			}

			accept(material);
		}

		if (MATERIALS.isEmpty()) {
			MaterialCore.LOGGER.info("Nothing to register. If you already defined materials with RegisterMaterialEvent, " +
					"register the listener on your mod event bus, " +
					"since material events are mod bus events");
			return;
		}

		for (MaterialDefinition material : MATERIALS) {
			MaterialRegistrar.register(material);
		}

		MaterialAssets.bake();

		MaterialCore.LOGGER.info("Registered {} materials, {} entries in total", MATERIALS.size(), MaterialRegistration.total());
	}

	private void onRegister(RegisterEvent event) {
		MaterialRegistration.flush(event);
	}

	private void onBuildCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
		ResourceLocation tab = event.getTabKey().location();

		for (MaterialDefinition material : MATERIALS) {
			if (!tab.equals(material.getCreativeTab())) {
				continue;
			}

			// 按声明顺序加入各个类型的物品
			for (IMaterialType type : material.types()) {
				Item item = BuiltInRegistries.ITEM.get(material.id(type));

				if (item != null && item != Items.AIR) {
					event.accept(item);
				}
			}

			// 熔融流体的桶
			Item bucket = material.getBucket();

			if (bucket != null && bucket != Items.AIR) {
				event.accept(bucket);
			}
		}
	}

	private void accept(MaterialDefinition material) {
		ResourceLocation id = material.id();
		MaterialDefinition previous = BY_ID.get(id);

		if (previous != null) {
			MaterialCore.LOGGER.error("Material {} is defined more than once, ignoring the later definition", id);
			return;
		}

		BY_ID.put(id, material);
		MATERIALS.add(material);
	}

	public List<MaterialDefinition> materials() {
		return Collections.unmodifiableList(MATERIALS);
	}

	@Nullable
	public MaterialDefinition get(ResourceLocation id) {
		return BY_ID.get(id);
	}

	public MaterialDefinition require(ResourceLocation id) {
		MaterialDefinition material = BY_ID.get(id);

		if (material == null) {
			throw new IllegalStateException("Material %s does not exist (materials must be defined in RegisterMaterialEvent / MaterialEvents.register)".formatted(id));
		}

		return material;
	}

	public List<MaterialDefinition> materials(String namespace) {
		List<MaterialDefinition> result = new ArrayList<>();

		for (MaterialDefinition material : MATERIALS) {
			if (material.getNamespace().equals(namespace)) {
				result.add(material);
			}
		}

		return result;
	}
}
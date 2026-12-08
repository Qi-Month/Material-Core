package top.matcha.material_core.common.material;

import lombok.experimental.UtilityClass;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoader;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.NewRegistryEvent;
import net.minecraftforge.registries.RegisterEvent;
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

		// 必须走 mod bus: Forge 事件总线(MinecraftForge.EVENT_BUS)是带 startShutdown() 创建的,
		// 要等整个模组加载结束才会 start(), 在那之前 post 会被静默丢弃(不触发监听器也不报错).
		// 见 RegisterMaterialEvent 的类注释.
		ModLoader.get().postEventWrapContainerInModOrder(materialEvent);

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
					"make sure the listener's @Mod.EventBusSubscriber uses bus = Mod.EventBusSubscriber.Bus.MOD, " +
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
				Item item = ForgeRegistries.ITEMS.getValue(material.id(type));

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
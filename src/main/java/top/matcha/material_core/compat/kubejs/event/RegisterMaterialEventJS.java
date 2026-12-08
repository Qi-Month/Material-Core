package top.matcha.material_core.compat.kubejs.event;

import dev.latvian.mods.kubejs.event.StartupEventJS;
import dev.latvian.mods.kubejs.typings.Info;
import dev.latvian.mods.rhino.util.RemapForJS;
import lombok.RequiredArgsConstructor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import org.jetbrains.annotations.Nullable;
import top.matcha.material_core.common.material.IMiningLevel;
import top.matcha.material_core.common.material.MaterialDefinition;
import top.matcha.material_core.common.material.event.RegisterMaterialEvent;

import java.util.List;
import java.util.function.Supplier;

@RequiredArgsConstructor
public class RegisterMaterialEventJS extends StartupEventJS {
	private final RegisterMaterialEvent event;

	@Nullable
	private String namespace;

	@Nullable
	public String getNamespace() {
		return namespace;
	}

	@Info("Sets the default namespace (mod id), afterwards create only needs the material name")
	public RegisterMaterialEventJS setNamespace(@Nullable String namespace) {
		this.namespace = namespace;
		return this;
	}

	@Info("Creates a material, e.g. event.create('chromium')")
	public MaterialDefinition create(String name) {
		applyNamespace();
		return event.register(name);
	}

	@Info("Creates a material with a mining level, e.g. event.create('chromium', MiningLevels.IRON)")
	public MaterialDefinition create(String name, IMiningLevel level) {
		applyNamespace();
		return event.register(name, level);
	}

	@Info("Alias of create(name)")
	public MaterialDefinition register(String name) {
		return create(name);
	}

	@Info("Alias of create(name, level)")
	public MaterialDefinition register(String name, IMiningLevel level) {
		return create(name, level);
	}

	@Info("Sets the creative tab these materials go into, e.g. minecraft:ingredients")
	public RegisterMaterialEventJS setCreativeTab(ResourceLocation tab) {
		event.setCreativeTab(tab);
		return this;
	}

	@Info("Sets the creative tab these materials go into (ResourceKey)")
	@RemapForJS("setCreativeTabKey")
	public RegisterMaterialEventJS setCreativeTab(ResourceKey<CreativeModeTab> tab) {
		event.setCreativeTab(tab);
		return this;
	}

	@Info("Sets the creative tab these materials go into (Supplier<? extends ResourceKey<CreativeModeTab>>)")
	@RemapForJS("setCreativeKeySupplier")
	public RegisterMaterialEventJS setCreativeTab(Supplier<? extends ResourceKey<CreativeModeTab>> tab) {
		event.setCreativeTab(tab.get().location());
		return this;
	}

	public List<MaterialDefinition> getMaterials() {
		return event.getMaterials();
	}

	private void applyNamespace() {
		if (namespace != null && !namespace.isBlank()) {
			event.setNamespace(namespace);
		}
	}
}
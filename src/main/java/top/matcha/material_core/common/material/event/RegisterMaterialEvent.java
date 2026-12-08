package top.matcha.material_core.common.material.event;

import dev.latvian.mods.rhino.util.RemapForJS;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.event.IModBusEvent;
import org.jetbrains.annotations.Nullable;
import top.matcha.material_core.common.material.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

@Getter
@Accessors(fluent = true)
@NoArgsConstructor
public class RegisterMaterialEvent extends Event implements IModBusEvent {
	private final List<MaterialDefinition> materials = new ArrayList<>();
	@Nullable
	@Getter(AccessLevel.NONE)
	private String namespace;

	@Nullable
	public String getNamespace() {
		return namespace;
	}

	public RegisterMaterialEvent setNamespace(@Nullable String namespace) {
		this.namespace = namespace;
		return this;
	}

	@Nullable
	@Getter(AccessLevel.NONE)
	private ResourceLocation creativeTab;

	@Nullable
	public ResourceLocation getCreativeTab() {
		return creativeTab;
	}

	public RegisterMaterialEvent(@Nullable String namespace) {
		this.namespace = namespace;
	}

	public RegisterMaterialEvent setCreativeTab(ResourceLocation tab) {
		creativeTab = tab;
		return this;
	}

	@RemapForJS("setCreativeKeySupplier")
	public RegisterMaterialEvent setCreativeTab(Supplier<? extends ResourceKey<CreativeModeTab>> tab) {
		return setCreativeTab(tab.get().location());
	}

	@RemapForJS("setCreativeKey")
	public RegisterMaterialEvent setCreativeTab(ResourceKey<CreativeModeTab> tab) {
		return setCreativeTab(tab.location());
	}

	public MaterialDefinition register(String name) {
		return register(name, null);
	}

	public MaterialDefinition register(String name, @Nullable IMiningLevel level) {
		MaterialDefinition material = new MaterialDefinition(resolve(name));

		if (level != null) {
			material.level(level);
		}

		materials.add(material);
		return material;
	}

	public List<MaterialDefinition> getMaterials() {
		return Collections.unmodifiableList(materials);
	}

	private ResourceLocation resolve(String name) {
		if (name == null || name.isBlank()) {
			throw new IllegalArgumentException("Material name must not be empty");
		}

		String trimmed = name.trim();

		if (trimmed.indexOf(':') < 0) {
			if (namespace == null || namespace.isBlank()) {
				throw new IllegalArgumentException("Material \"%s\" has no namespace, use modid:name or call setNamespace(modid) first".formatted(trimmed));
			}

			trimmed = namespace + ":" + trimmed;
		}

		ResourceLocation id = ResourceLocation.tryParse(trimmed);

		if (id == null || id.getPath().isBlank()) {
			throw new IllegalArgumentException("Invalid material id: " + name);
		}

		return id;
	}
}
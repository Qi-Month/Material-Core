package top.matcha.material_core.common.material;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import org.jetbrains.annotations.Nullable;

public class MaterialTags {
	public static final String MATERIAL_PLACEHOLDER = "%s";

	public static ResourceLocation resolve(MaterialDefinition material, String template) {
		return ResourceLocation.parse(template.formatted(material.getPath()));
	}

	@Nullable
	public static <T> TagKey<T> key(@Nullable ResourceLocation registry, ResourceLocation tag) {
		if (registry == null) {
			return null;
		}

		return (TagKey<T>) (TagKey<?>) TagKey.create(ResourceKey.createRegistryKey(registry), tag);
	}
}
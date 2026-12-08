package top.matcha.material_core.common.material;

import dev.latvian.mods.rhino.util.RemapForJS;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

@FunctionalInterface
public interface IMiningLevel {
	@Nullable
	ResourceLocation id();

	@Nullable
	default TagKey<Block> tag() {
		ResourceLocation id = id();
		return id == null ? null : TagKey.create(Registries.BLOCK, id);
	}

	default boolean hasTag() {
		return id() != null;
	}

	static IMiningLevel of(ResourceLocation tag) {
		Objects.requireNonNull(tag, "tag");
		return () -> tag;
	}

	@RemapForJS("ofTag")
	static IMiningLevel of(TagKey<Block> tag) {
		Objects.requireNonNull(tag, "tag");
		return tag::location;
	}
}
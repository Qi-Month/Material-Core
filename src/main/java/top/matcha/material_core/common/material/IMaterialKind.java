package top.matcha.material_core.common.material;

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface IMaterialKind {
	String id();

	default List<String> tagDirectories() {
		return List.of();
	}

	@Nullable
	default ResourceLocation tagRegistry() {
		return null;
	}
}
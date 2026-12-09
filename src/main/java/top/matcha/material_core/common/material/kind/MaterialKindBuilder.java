package top.matcha.material_core.common.material.kind;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
public class MaterialKindBuilder {
	private final String id;
	private final List<String> tagDirectories;
	private ResourceLocation tagRegistry;

	public MaterialKindBuilder(String id) {
		this.id = Objects.requireNonNull(id, "id");
		tagDirectories = new ArrayList<>();
	}

	public MaterialKindBuilder tagDirectories(String... directories) {
		tagDirectories.addAll(Arrays.asList(directories));
		return this;
	}

	public MaterialKindBuilder tagRegistry(String registry) {
		tagRegistry = ResourceLocation.parse(registry);
		return this;
	}

	public CustomMaterialKind build() {
		return new CustomMaterialKind(this);
	}
}
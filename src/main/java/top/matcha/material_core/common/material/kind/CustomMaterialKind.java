package top.matcha.material_core.common.material.kind;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.experimental.Accessors;
import net.minecraft.resources.ResourceLocation;
import top.matcha.material_core.common.material.IMaterialKind;

import java.util.List;

@Getter
@Accessors(fluent = true)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CustomMaterialKind implements IMaterialKind {
	@EqualsAndHashCode.Include
	private final String id;
	private final List<String> tagDirectories;
	private final ResourceLocation tagRegistry;

	public CustomMaterialKind(MaterialKindBuilder builder) {
		id = builder.getId();
		tagDirectories = List.copyOf(builder.getTagDirectories());
		tagRegistry = builder.getTagRegistry();
	}

	@Override
	public String toString() {
		return "IMaterialKind[" + id + "]";
	}
}
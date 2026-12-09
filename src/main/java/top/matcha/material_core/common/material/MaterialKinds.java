package top.matcha.material_core.common.material;

import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.Nullable;
import top.matcha.material_core.common.material.kind.MaterialKindBuilder;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@UtilityClass
public class MaterialKinds {
	public final IMaterialKind ITEM = of("item")
			.tagDirectories(MaterialAssets.ITEM_TAG_DIRECTORY)
			.tagRegistry("minecraft:item")
			.build();
	public final IMaterialKind BLOCK = of("block")
			.tagDirectories(MaterialAssets.BLOCK_TAG_DIRECTORY, MaterialAssets.ITEM_TAG_DIRECTORY)
			.tagRegistry("minecraft:item")
			.build();
	public final IMaterialKind FLUID = of("fluid")
			.tagDirectories(MaterialAssets.FLUID_TAG_DIRECTORY)
			.tagRegistry("minecraft:fluid")
			.build();
	public final IMaterialKind SLURRY = of("slurry")
			.tagDirectories(MaterialAssets.SLURRY_TAG_DIRECTORY)
			.tagRegistry("mekanism:chemical")
			.build();

	private final List<IMaterialKind> VALUES;
	private final Map<String, IMaterialKind> BY_ID;

	static {
		VALUES = List.of(ITEM, BLOCK, FLUID, SLURRY);

		Map<String, IMaterialKind> byId = new LinkedHashMap<>();

		for (IMaterialKind kind : VALUES) {
			byId.put(kind.id(), kind);
		}

		BY_ID = Map.copyOf(byId);
	}

	public List<IMaterialKind> values() {
		return VALUES;
	}

	@Nullable
	public IMaterialKind byId(String id) {
		return BY_ID.get(id);
	}

	public MaterialKindBuilder of(String id) {
		return new MaterialKindBuilder(id);
	}
}
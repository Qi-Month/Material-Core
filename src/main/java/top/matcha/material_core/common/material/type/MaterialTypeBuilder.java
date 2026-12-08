package top.matcha.material_core.common.material.type;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.fluids.FluidType;
import top.matcha.material_core.common.material.IMaterialKind;
import top.matcha.material_core.common.material.IMaterialType;
import top.matcha.material_core.common.material.MaterialDefinition;
import top.matcha.material_core.common.material.MaterialTags;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;

@Getter
@Setter
@Accessors(chain = true, fluent = true)
public class MaterialTypeBuilder {
	private final IMaterialKind kind;
	private final String id;
	private final List<String> layers = new ArrayList<>();
	private final List<String> commonTags = new ArrayList<>();
	private final List<String> specificTags = new ArrayList<>();
	private String namePattern;
	private String overlay;
	private String texture;
	@Setter(AccessLevel.NONE)
	private ResourceLocation slurryTexture;
	private boolean tintsSecondary;

	private Function<MaterialDefinition, Item> itemFactory;
	private BiFunction<MaterialDefinition, BlockBehaviour.Properties, Block> blockFactory;
	private Function<MaterialDefinition, FluidType> fluidTypeFactory;

	public MaterialTypeBuilder(IMaterialKind kind, String id) {
		this.kind = Objects.requireNonNull(kind, "kind");
		this.id = Objects.requireNonNull(id, "id");
		namePattern = "%s_" + id;
		tintsSecondary = true;
	}

	public MaterialTypeBuilder layers(String... layers) {
		this.layers.addAll(Arrays.asList(layers));
		return this;
	}

	public MaterialTypeBuilder tags(String... tags) {
		for (String tag : tags) {
			if (tag.contains(MaterialTags.MATERIAL_PLACEHOLDER)) {
				specificTags.add(tag);
			} else {
				commonTags.add(tag);
			}
		}

		return this;
	}

	public MaterialTypeBuilder commonTags(String... tags) {
		commonTags.addAll(Arrays.asList(tags));
		return this;
	}

	public MaterialTypeBuilder specificTags(String... tags) {
		specificTags.addAll(Arrays.asList(tags));
		return this;
	}

	public MaterialTypeBuilder slurryTexture(String texture) {
		slurryTexture = ResourceLocation.parse(texture);
		return this;
	}

	public MaterialTypeBuilder noSecondaryTint() {
		return tintsSecondary(false);
	}

	public List<String> layers() {
		return layers;
	}

	public List<String> commonTags() {
		return commonTags;
	}

	public List<String> specificTags() {
		return specificTags;
	}

	public ResourceLocation slurryTexture() {
		return slurryTexture;
	}

	public boolean tintsSecondary() {
		return tintsSecondary;
	}

	public IMaterialType build() {
		return new BuiltinMaterialType(this);
	}
}
package top.matcha.material_core.common.material.type;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.experimental.Accessors;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.fluids.FluidType;
import top.matcha.material_core.common.material.IMaterialKind;
import top.matcha.material_core.common.material.IMaterialType;
import top.matcha.material_core.common.material.MaterialDefinition;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

@Getter
@Accessors(fluent = true)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class BuiltinMaterialType implements IMaterialType {
	@EqualsAndHashCode.Include
	private final String id;
	private final IMaterialKind kind;
	private final String namePattern;
	private final List<String> layers;
	private final List<String> commonTags;
	private final List<String> specificTags;
	private final String overlay;
	private final String texture;
	private final ResourceLocation slurryTexture;
	private final boolean tintsSecondary;
	private final Function<MaterialDefinition, Item> itemFactory;
	private final BiFunction<MaterialDefinition, BlockBehaviour.Properties, Block> blockFactory;
	private final Function<MaterialDefinition, FluidType> fluidTypeFactory;

	public BuiltinMaterialType(MaterialTypeBuilder builder) {
		id = builder.id();
		kind = builder.kind();
		namePattern = builder.namePattern();
		layers = List.copyOf(builder.layers());
		commonTags = List.copyOf(builder.commonTags());
		specificTags = List.copyOf(builder.specificTags());
		overlay = builder.overlay();
		texture = builder.texture();
		slurryTexture = builder.slurryTexture();
		tintsSecondary = builder.tintsSecondary();
		itemFactory = builder.itemFactory();
		blockFactory = builder.blockFactory();
		fluidTypeFactory = builder.fluidTypeFactory();
	}

	@Override
	public Item createItem(MaterialDefinition material) {
		return itemFactory == null ? IMaterialType.super.createItem(material) : itemFactory.apply(material);
	}

	@Override
	public Block createBlock(MaterialDefinition material, BlockBehaviour.Properties properties) {
		return blockFactory == null ? IMaterialType.super.createBlock(material, properties) : blockFactory.apply(material, properties);
	}

	@Override
	public FluidType createFluidType(MaterialDefinition material) {
		return fluidTypeFactory == null ? IMaterialType.super.createFluidType(material) : fluidTypeFactory.apply(material);
	}

	@Override
	public String toString() {
		return "IMaterialType[" + id + "]";
	}
}
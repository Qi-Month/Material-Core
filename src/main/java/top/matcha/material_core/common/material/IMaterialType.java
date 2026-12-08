package top.matcha.material_core.common.material;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.Nullable;
import top.matcha.material_core.common.fluid.type.MoltenType;

import java.util.ArrayList;
import java.util.List;

public interface IMaterialType {
	String id();

	IMaterialKind kind();

	default String namePattern() {
		return "%s_" + id();
	}

	default List<String> layers() {
		return List.of();
	}

	@Nullable
	default String overlay() {
		return null;
	}

	default boolean hasOverlay() {
		return overlay() != null;
	}

	@Nullable
	default String texture() {
		return null;
	}

	@Nullable
	default ResourceLocation slurryTexture() {
		return null;
	}

	default List<String> commonTags() {
		return List.of();
	}

	default List<String> specificTags() {
		return List.of();
	}

	default List<String> tags() {
		List<String> tags = new ArrayList<>(commonTags());
		tags.addAll(specificTags());
		return tags;
	}

	default boolean tintsSecondary() {
		return true;
	}

	default ResourceLocation id(MaterialDefinition material) {
		return ResourceLocation.fromNamespaceAndPath(material.getNamespace(), namePattern().formatted(material.getPath()));
	}

	default Item createItem(MaterialDefinition material) {
		return new Item(new Item.Properties());
	}

	default Block createBlock(MaterialDefinition material, BlockBehaviour.Properties properties) {
		return new Block(properties);
	}

	default FluidType createFluidType(MaterialDefinition material) {
		return new MoltenType(
				FluidType.Properties.create(),
				material.primaryColor(),
				material.moltenStill(),
				material.moltenFlowing()
		);
	}

	default boolean register(MaterialDefinition material) {
		return MaterialRegistrar.registerType(material, this);
	}
}
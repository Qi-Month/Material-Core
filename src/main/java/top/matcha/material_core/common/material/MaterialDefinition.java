package top.matcha.material_core.common.material;

import dev.latvian.mods.rhino.util.RemapForJS;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;
import top.matcha.material_core.MaterialCore;

import java.util.*;

@Accessors(fluent = true, chain = true)
@RequiredArgsConstructor
public class MaterialDefinition {
	@Getter
	private final ResourceLocation id;
	private final Map<String, IMaterialType> types = new LinkedHashMap<>();
	private final Map<String, Boolean> overlays = new LinkedHashMap<>();
	private final Map<String, ResourceLocation> models = new LinkedHashMap<>();
	private final Map<String, List<ResourceLocation>> typeTextures = new LinkedHashMap<>();
	@Getter
	private int primaryColor = 0xFFFFFFFF;
	@Getter
	private int secondaryColor = 0xFFFFFFFF;

	private boolean metal;
	@Getter
	private IMiningLevel level = MiningLevels.STONE;
	private float hardness = 5.0F;
	private float resistance = 5.0F;

	private String textureNamespace;
	@Nullable
	private SoundType sound;
	@Getter
	@Nullable
	private ResourceLocation moltenStill;
	@Getter
	@Nullable
	private ResourceLocation moltenFlowing;
	@Nullable
	private ResourceLocation creativeTab;

	@Nullable
	public ResourceLocation getCreativeTab() {
		return creativeTab;
	}

	public String getNamespace() {
		return id.getNamespace();
	}

	public String getPath() {
		return id.getPath();
	}

	public MaterialDefinition color(int color) {
		return color(color, color);
	}

	public MaterialDefinition color(int primary, int secondary) {
		primaryColor = withAlpha(primary);
		secondaryColor = withAlpha(secondary);
		return this;
	}

	public MaterialDefinition isMetal() {
		metal = true;
		return this;
	}

	public MaterialDefinition level(IMiningLevel level) {
		this.level = level == null ? MiningLevels.NONE : level;
		return this;
	}

	public float getHardness() {
		return hardness;
	}

	public MaterialDefinition setHardness(float hardness) {
		this.hardness = hardness;
		return this;
	}

	public float getResistance() {
		return resistance;
	}

	public MaterialDefinition setResistance(float resistance) {
		this.resistance = resistance;
		return this;
	}

	@Nullable
	public SoundType getSound() {
		return sound;
	}

	public MaterialDefinition setSound(@Nullable SoundType sound) {
		this.sound = sound;
		return this;
	}

	public MaterialDefinition destroy(float hardness, float resistance) {
		return setHardness(hardness).setResistance(resistance);
	}

	public MaterialDefinition textures(String namespace) {
		textureNamespace = namespace;
		return this;
	}

	public MaterialDefinition setCreativeTab(ResourceLocation tab) {
		creativeTab = tab;
		return this;
	}

	@RemapForJS("setCreativeTabKey")
	public MaterialDefinition setCreativeTab(ResourceKey<CreativeModeTab> tab) {
		setCreativeTab(tab.location());
		return this;
	}

	public MaterialDefinition fluidTextures(ResourceLocation still, ResourceLocation flowing) {
		moltenStill = still;
		moltenFlowing = flowing;
		return this;
	}

	public MaterialDefinition ingot() {
		return type(MaterialTypes.INGOT, true);
	}

	public MaterialDefinition ingot(boolean overlay) {
		return type(MaterialTypes.INGOT, overlay);
	}

	public MaterialDefinition ingotWithTexture(ResourceLocation texture) {
		return type(MaterialTypes.INGOT, false)
				.texture(MaterialTypes.INGOT, texture);
	}

	public MaterialDefinition ingotWithModel(ResourceLocation model) {
		return type(MaterialTypes.INGOT, false)
				.model(MaterialTypes.INGOT, model);
	}

	public MaterialDefinition plate() {
		return type(MaterialTypes.PLATE, true);
	}

	public MaterialDefinition plate(boolean overlay) {
		return type(MaterialTypes.PLATE, overlay);
	}

	public MaterialDefinition plateWithTexture(ResourceLocation texture) {
		return type(MaterialTypes.PLATE, false)
				.texture(MaterialTypes.PLATE, texture);
	}

	public MaterialDefinition plateWithModel(ResourceLocation model) {
		return type(MaterialTypes.PLATE, false)
				.model(MaterialTypes.PLATE, model);
	}

	public MaterialDefinition nugget() {
		return type(MaterialTypes.NUGGET, true);
	}

	public MaterialDefinition nugget(boolean overlay) {
		return type(MaterialTypes.NUGGET, overlay);
	}

	public MaterialDefinition nuggetWithTexture(ResourceLocation texture) {
		return type(MaterialTypes.NUGGET, false)
				.texture(MaterialTypes.NUGGET, texture);
	}

	public MaterialDefinition nuggetWithModel(ResourceLocation model) {
		return type(MaterialTypes.NUGGET, false)
				.model(MaterialTypes.NUGGET, model);
	}

	public MaterialDefinition dust() {
		return type(MaterialTypes.DUST, true);
	}

	public MaterialDefinition dust(boolean overlay) {
		return type(MaterialTypes.DUST, overlay);
	}

	public MaterialDefinition dustWithTexture(ResourceLocation texture) {
		return type(MaterialTypes.DUST, false)
				.texture(MaterialTypes.DUST, texture);
	}

	public MaterialDefinition dustWithModel(ResourceLocation model) {
		return type(MaterialTypes.DUST, false)
				.model(MaterialTypes.DUST, model);
	}

	public MaterialDefinition rod() {
		return type(MaterialTypes.ROD, true);
	}

	public MaterialDefinition rod(boolean overlay) {
		return type(MaterialTypes.ROD, overlay);
	}

	public MaterialDefinition rodWithTexture(ResourceLocation texture) {
		return type(MaterialTypes.ROD, false)
				.texture(MaterialTypes.ROD, texture);
	}

	public MaterialDefinition rodWithModel(ResourceLocation model) {
		return type(MaterialTypes.ROD, false)
				.model(MaterialTypes.ROD, model);
	}

	public MaterialDefinition gear() {
		return type(MaterialTypes.GEAR, true);
	}

	public MaterialDefinition gear(boolean overlay) {
		return type(MaterialTypes.GEAR, overlay);
	}

	public MaterialDefinition gearWithTexture(ResourceLocation texture) {
		return type(MaterialTypes.GEAR, false)
				.texture(MaterialTypes.GEAR, texture);
	}

	public MaterialDefinition gearWithModel(ResourceLocation model) {
		return type(MaterialTypes.GEAR, false)
				.model(MaterialTypes.GEAR, model);
	}

	public MaterialDefinition wire() {
		return type(MaterialTypes.WIRE, true);
	}

	public MaterialDefinition wire(boolean overlay) {
		return type(MaterialTypes.WIRE, overlay);
	}

	public MaterialDefinition wireWithTexture(ResourceLocation texture) {
		return type(MaterialTypes.WIRE, false)
				.texture(MaterialTypes.WIRE, texture);
	}

	public MaterialDefinition wireWithModel(ResourceLocation model) {
		return type(MaterialTypes.WIRE, false)
				.model(MaterialTypes.WIRE, model);
	}

	public MaterialDefinition prism() {
		return type(MaterialTypes.PRISM, true);
	}

	public MaterialDefinition prism(boolean overlay) {
		return type(MaterialTypes.PRISM, overlay);
	}

	public MaterialDefinition prismWithTexture(ResourceLocation texture) {
		return type(MaterialTypes.PRISM, false)
				.texture(MaterialTypes.PRISM, texture);
	}

	public MaterialDefinition prismWithModel(ResourceLocation model) {
		return type(MaterialTypes.PRISM, false)
				.model(MaterialTypes.PRISM, model);
	}

	public MaterialDefinition rawOre() {
		return type(MaterialTypes.RAW_ORE, true);
	}

	public MaterialDefinition rawOreWithTexture(ResourceLocation texture) {
		return type(MaterialTypes.RAW_ORE, false)
				.texture(MaterialTypes.RAW_ORE, texture);
	}

	public MaterialDefinition rawOreWithModel(ResourceLocation model) {
		return type(MaterialTypes.RAW_ORE, true)
				.model(MaterialTypes.RAW_ORE, model);
	}

	public MaterialDefinition dirty() {
		return type(MaterialTypes.DIRTY_DUST, false);
	}

	public MaterialDefinition dirtyWithTexture(ResourceLocation texture) {
		return type(MaterialTypes.DIRTY_DUST, false)
				.texture(MaterialTypes.DIRTY_DUST, texture);
	}

	public MaterialDefinition dirtyWithModel(ResourceLocation model) {
		return type(MaterialTypes.DIRTY_DUST, false)
				.model(MaterialTypes.DIRTY_DUST, model);
	}

	public MaterialDefinition clump() {
		return type(MaterialTypes.CLUMP, false);
	}

	public MaterialDefinition clumpWithTexture(ResourceLocation texture) {
		return type(MaterialTypes.CLUMP, false)
				.texture(MaterialTypes.CLUMP, texture);
	}

	public MaterialDefinition clumpWithModel(ResourceLocation model) {
		return type(MaterialTypes.CLUMP, false)
				.model(MaterialTypes.CLUMP, model);
	}

	public MaterialDefinition shard() {
		return type(MaterialTypes.SHARD, false);
	}

	public MaterialDefinition shardWithTexture(ResourceLocation texture) {
		return type(MaterialTypes.SHARD, false)
				.texture(MaterialTypes.SHARD, texture);
	}

	public MaterialDefinition shardWithModel(ResourceLocation model) {
		return type(MaterialTypes.SHARD, false)
				.model(MaterialTypes.SHARD, model);
	}

	public MaterialDefinition crystal() {
		return type(MaterialTypes.CRYSTAL, false);
	}

	public MaterialDefinition crystalWithTexture(ResourceLocation texture) {
		return type(MaterialTypes.CRYSTAL, false)
				.texture(MaterialTypes.CRYSTAL, texture);
	}

	public MaterialDefinition crystalWithModel(ResourceLocation model) {
		return type(MaterialTypes.CRYSTAL, false)
				.model(MaterialTypes.CRYSTAL, model);
	}

	public MaterialDefinition slurry() {
		return type(MaterialTypes.SLURRY, false);
	}

	public MaterialDefinition dirtySlurry() {
		return type(MaterialTypes.DIRTY_SLURRY, false);
	}

	public MaterialDefinition block() {
		return type(MaterialTypes.BLOCK, true);
	}

	public MaterialDefinition blockWithTexture(ResourceLocation texture) {
		return type(MaterialTypes.BLOCK, true)
				.texture(MaterialTypes.BLOCK, texture);
	}

	public MaterialDefinition blockWithModel(ResourceLocation model) {
		return type(MaterialTypes.BLOCK, true)
				.model(MaterialTypes.BLOCK, model);
	}

	public MaterialDefinition rawBlock() {
		return type(MaterialTypes.RAW_BLOCK, true);
	}

	public MaterialDefinition rawBlockWithTexture(ResourceLocation texture) {
		return type(MaterialTypes.RAW_BLOCK, true)
				.texture(MaterialTypes.RAW_BLOCK, texture);
	}

	public MaterialDefinition rawBlockWithModel(ResourceLocation model) {
		return type(MaterialTypes.RAW_BLOCK, true)
				.model(MaterialTypes.RAW_BLOCK, model);
	}

	public MaterialDefinition molten() {
		return type(MaterialTypes.MOLTEN, false);
	}

	public MaterialDefinition type(IMaterialType type) {
		return type(type, true);
	}

	public MaterialDefinition type(IMaterialType type, boolean overlay) {
		types.put(type.id(), type);
		overlays.put(type.id(), overlay && type.hasOverlay());
		return this;
	}

	public MaterialDefinition model(IMaterialType type, ResourceLocation model) {
		models.put(type.id(), model);
		return this;
	}

	public MaterialDefinition textures(IMaterialType type, ResourceLocation... textures) {
		typeTextures.put(type.id(), List.of(textures));
		return this;
	}

	public MaterialDefinition texture(IMaterialType type, ResourceLocation texture) {
		return textures(type, texture);
	}

	public List<ResourceLocation> typeTextures(IMaterialType type) {
		return typeTextures.getOrDefault(type.id(), List.of());
	}

	public Collection<IMaterialType> types() {
		return Collections.unmodifiableCollection(types.values());
	}

	public int typeCount() {
		return types.size();
	}

	public boolean has(IMaterialType type) {
		return types.containsKey(type.id());
	}

	public boolean overlay(IMaterialType type) {
		return Boolean.TRUE.equals(overlays.get(type.id()));
	}

	@Nullable
	public ResourceLocation model(IMaterialType type) {
		return models.get(type.id());
	}

	public ResourceLocation id(IMaterialType type) {
		return type.id(this);
	}

	@Nullable
	public <T> TagKey<T> getCommonTag(IMaterialType type) {
		ResourceLocation tag = getCommonTagId(type);

		return tag == null ? null : MaterialTags.key(type.kind().tagRegistry(), tag);
	}

	@Nullable
	public <T> TagKey<T> getSpecificTag(IMaterialType type) {
		ResourceLocation tag = getSpecificTagId(type);

		return tag == null ? null : MaterialTags.key(type.kind().tagRegistry(), tag);
	}

	@Nullable
	public ResourceLocation getCommonTagId(IMaterialType type) {
		List<String> tags = type.commonTags();

		return tags.isEmpty() ? null : MaterialTags.resolve(this, tags.get(0));
	}

	@Nullable
	public ResourceLocation getSpecificTagId(IMaterialType type) {
		List<String> tags = type.specificTags();

		return tags.isEmpty() ? null : MaterialTags.resolve(this, tags.get(0));
	}

	public boolean isMetallic() {
		return metal;
	}

	public String textureNamespace() {
		return textureNamespace == null ? MaterialCore.MODID : textureNamespace;
	}

	public Item getItem(IMaterialType type) {
		return BuiltInRegistries.ITEM.getOptional(id(type)).orElse(null);
	}

	public Block getBlock(IMaterialType type) {
		return BuiltInRegistries.BLOCK.getOptional(id(type)).orElse(null);
	}

	public Fluid getFluid(IMaterialType type) {
		return BuiltInRegistries.FLUID.getOptional(id(type)).orElse(null);
	}

	public Fluid getFluid() {
		return getMolten();
	}

	public Fluid getMolten() {
		return getFluid(MaterialTypes.MOLTEN);
	}

	public Item getBucket() {
		return BuiltInRegistries.ITEM.getOptional(MaterialRegistrar.bucketId(id(MaterialTypes.MOLTEN))).orElse(null);
	}

	public Item getIngot() {
		return getItem(MaterialTypes.INGOT);
	}

	public Item getPlate() {
		return getItem(MaterialTypes.PLATE);
	}

	public Item getNugget() {
		return getItem(MaterialTypes.NUGGET);
	}

	public Item getDust() {
		return getItem(MaterialTypes.DUST);
	}

	public Item getRod() {
		return getItem(MaterialTypes.ROD);
	}

	public Item getGear() {
		return getItem(MaterialTypes.GEAR);
	}

	public Item getWire() {
		return getItem(MaterialTypes.WIRE);
	}

	public Item getPrism() {
		return getItem(MaterialTypes.PRISM);
	}

	public Item getRawOre() {
		return getItem(MaterialTypes.RAW_ORE);
	}

	public Item getDirtyDust() {
		return getItem(MaterialTypes.DIRTY_DUST);
	}

	public Item getClump() {
		return getItem(MaterialTypes.CLUMP);
	}

	public Item getShard() {
		return getItem(MaterialTypes.SHARD);
	}

	public Item getCrystal() {
		return getItem(MaterialTypes.CRYSTAL);
	}

	public Block getBlock() {
		return getBlock(MaterialTypes.BLOCK);
	}

	public Item getBlockItem() {
		return getItem(MaterialTypes.BLOCK);
	}

	public Block getRawBlock() {
		return getBlock(MaterialTypes.RAW_BLOCK);
	}

	public Item getRawBlockItem() {
		return getItem(MaterialTypes.RAW_BLOCK);
	}

	@Override
	public String toString() {
		return "Material[" + id + "]";
	}

	private static int withAlpha(int color) {
		return (color & 0xFF000000) == 0 ? color | 0xFF000000 : color;
	}
}
package top.matcha.material_core.common.material;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.experimental.UtilityClass;
import net.minecraft.SharedConstants;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@UtilityClass
public class MaterialAssets {
	public final String ITEM_TAG_DIRECTORY = "tags/item";
	public final String BLOCK_TAG_DIRECTORY = "tags/block";
	public final String FLUID_TAG_DIRECTORY = "tags/fluid";
	public final String SLURRY_TAG_DIRECTORY = "tags/mekanism/chemical";

	private final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

	private final Map<ResourceLocation, byte[]> ASSETS = new LinkedHashMap<>();
	private final Map<ResourceLocation, byte[]> DATA = new LinkedHashMap<>();
	private final Map<String, Map<ResourceLocation, Set<ResourceLocation>>> TAGS = new LinkedHashMap<>();
	private final Map<String, Map<String, String>> LANG = new LinkedHashMap<>();

	public final String PACK_META = createPackMeta(PackType.CLIENT_RESOURCES);

	public String createPackMeta(PackType type) {
		JsonObject pack = new JsonObject();
		pack.addProperty("pack_format", SharedConstants.getCurrentVersion().getPackVersion(type));

		JsonObject description = new JsonObject();
		description.addProperty("translate", "resourcePack.material_core.material");
		description.addProperty("fallback", "Material Core materials");

		pack.add("description", description);

		JsonObject root = new JsonObject();
		root.add("pack", pack);

		return GSON.toJson(root);
	}

	public Map<ResourceLocation, byte[]> files(PackType type) {
		return type == PackType.CLIENT_RESOURCES ? ASSETS : DATA;
	}

	public boolean isEmpty(PackType type) {
		return files(type).isEmpty();
	}

	public void itemModel(MaterialDefinition material, IMaterialType type) {
		ResourceLocation itemId = material.id(type);
		ResourceLocation custom = material.model(type);

		// 指定了自定义模型: 直接 parent 过去(贴图由该模型决定)
		if (custom != null) {
			JsonObject customModel = new JsonObject();
			customModel.addProperty("parent", custom.toString());
			assets(itemModelId(itemId), customModel);
			return;
		}

		JsonObject textures = new JsonObject();
		List<ResourceLocation> overrides = material.typeTextures(type);

		if (overrides.isEmpty()) {
			// 默认: 按类型声明的层生成, 亮层按材料设置决定
			List<String> layers = type.layers();

			for (int i = 0; i < layers.size(); i++) {
				textures.addProperty("layer" + i, itemTexture(material, layers.get(i)).toString());
			}

			if (type.overlay() != null && material.overlay(type)) {
				textures.addProperty("layer" + layers.size(), itemTexture(material, type.overlay()).toString());
			}
		} else {
			// 材料直接给定了贴图: 有几张就是几层(不再补默认的副色 / 亮层)
			for (int i = 0; i < overrides.size(); i++) {
				textures.addProperty("layer" + i, overrides.get(i).toString());
			}
		}

		JsonObject model = new JsonObject();
		model.addProperty("parent", "minecraft:item/generated");
		model.add("textures", textures);

		assets(itemModelId(itemId), model);
	}

	public void blockLootTable(ResourceLocation blockId) {
		JsonObject entry = new JsonObject();
		entry.addProperty("type", "minecraft:item");
		entry.addProperty("name", blockId.toString());

		JsonArray entries = new JsonArray();
		entries.add(entry);

		JsonObject condition = new JsonObject();
		condition.addProperty("condition", "minecraft:survives_explosion");

		JsonArray conditions = new JsonArray();
		conditions.add(condition);

		JsonObject pool = new JsonObject();
		pool.addProperty("rolls", 1.0);
		pool.addProperty("bonus_rolls", 0.0);
		pool.add("conditions", conditions);
		pool.add("entries", entries);

		JsonArray pools = new JsonArray();
		pools.add(pool);

		JsonObject json = new JsonObject();
		json.addProperty("type", "minecraft:block");
		json.add("pools", pools);

		data(ResourceLocation.fromNamespaceAndPath(blockId.getNamespace(), "loot_table/blocks/" + blockId.getPath() + ".json"), json);
	}

	public void itemName(ResourceLocation itemId) {
		name("item." + itemId.getNamespace() + "." + itemId.getPath(), itemId);
	}

	public void blockName(ResourceLocation blockId) {
		name("block." + blockId.getNamespace() + "." + blockId.getPath(), blockId);
	}

	private void name(String key, ResourceLocation id) {
		LANG.computeIfAbsent(id.getNamespace(), (namespace) -> {
			return new LinkedHashMap<>();
		}).putIfAbsent(key, defaultName(id.getPath()));
	}

	public String defaultName(String path) {
		StringBuilder builder = new StringBuilder();

		for (String word : path.split("_")) {
			if (word.isEmpty()) {
				continue;
			}

			if (!builder.isEmpty()) {
				builder.append(' ');
			}

			builder.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
		}

		return builder.toString();
	}

	private void bakeLang() {
		LANG.forEach((namespace, entries) -> {
			JsonObject json = new JsonObject();
			entries.forEach(json::addProperty);
			assets(ResourceLocation.fromNamespaceAndPath(namespace, "lang/en_us.json"), json);
		});
	}

	public void blockAssets(MaterialDefinition material, IMaterialType type) {
		ResourceLocation blockId = material.id(type);
		ResourceLocation custom = material.model(type);
		ResourceLocation modelId = custom != null
				? custom
				: ResourceLocation.fromNamespaceAndPath(blockId.getNamespace(), "block/" + blockId.getPath());

		// 方块状态
		JsonObject variant = new JsonObject();
		variant.addProperty("model", modelId.toString());

		JsonObject variants = new JsonObject();
		variants.add("", variant);

		JsonObject state = new JsonObject();
		state.add("variants", variants);
		assets(blockStateId(blockId), state);

		// 方块模型(仅在使用默认彩色贴图时生成)
		if (custom == null) {
			assets(blockModelId(blockId), cubeModel(material, type));
		}

		// 方块物品模型
		JsonObject item = new JsonObject();
		item.addProperty("parent", modelId.toString());
		assets(itemModelId(blockId), item);
	}

	public void bucketModel(MaterialDefinition material, IMaterialType type) {
		ResourceLocation fluidId = material.id(type);
		ResourceLocation bucketId = MaterialRegistrar.bucketId(fluidId);

		JsonObject model = new JsonObject();
		model.addProperty("parent", "neoforge:item/bucket_drip");
		model.addProperty("loader", "neoforge:fluid_container");
		model.addProperty("fluid", fluidId.toString());

		assets(itemModelId(bucketId), model);
	}

	public void tags(MaterialDefinition material, IMaterialType type) {
		List<String> directories = type.kind().tagDirectories();

		if (directories.isEmpty()) {
			return;
		}

		ResourceLocation id = material.id(type);

		for (String raw : type.tags()) {
			ResourceLocation tag = MaterialTags.resolve(material, raw);

			for (String directory : directories) {
				tag(directory, tag, id);
			}
		}

		if (material.isMetallic()) {
			ResourceLocation metals = ResourceLocation.fromNamespaceAndPath(material.getNamespace(), "metals");

			for (String directory : directories) {
				tag(directory, metals, id);
			}
		}
	}

	public void bake() {
		TAGS.forEach(MaterialAssets::bakeTags);
		bakeLang();
	}

	public void tag(String directory, ResourceLocation tag, ResourceLocation value) {
		TAGS.computeIfAbsent(directory, (key) -> {
					return new LinkedHashMap<>();
				})
				.computeIfAbsent(tag, (key) -> {
					return new LinkedHashSet<>();
				})
				.add(value);
	}

	public void itemTag(ResourceLocation tag, ResourceLocation value) {
		tag(ITEM_TAG_DIRECTORY, tag, value);
	}

	public void blockTag(ResourceLocation tag, ResourceLocation value) {
		tag(BLOCK_TAG_DIRECTORY, tag, value);
	}

	public void fluidTag(ResourceLocation tag, ResourceLocation value) {
		tag(FLUID_TAG_DIRECTORY, tag, value);
	}

	public void slurryTag(ResourceLocation tag, ResourceLocation value) {
		tag(SLURRY_TAG_DIRECTORY, tag, value);
	}

	private void bakeTags(String directory, Map<ResourceLocation, Set<ResourceLocation>> tags) {
		for (Map.Entry<ResourceLocation, Set<ResourceLocation>> entry : tags.entrySet()) {
			ResourceLocation tag = entry.getKey();

			JsonArray values = new JsonArray();

			for (ResourceLocation value : entry.getValue()) {
				values.add(value.toString());
			}

			JsonObject json = new JsonObject();
			json.addProperty("replace", false);
			json.add("values", values);

			data(ResourceLocation.fromNamespaceAndPath(tag.getNamespace(), directory + "/" + tag.getPath() + ".json"), json);
		}
	}

	private JsonObject cubeModel(MaterialDefinition material, IMaterialType type) {
		List<ResourceLocation> overrides = material.typeTextures(type);
		ResourceLocation texture;

		if (overrides.isEmpty()) {
			String path = type.texture() == null ? "block/material/color/storage_blocks" : type.texture();
			texture = ResourceLocation.fromNamespaceAndPath(material.textureNamespace(), path);
		} else {
			// 材料覆盖了该类型的贴图
			texture = overrides.get(0);
		}

		JsonObject textures = new JsonObject();
		textures.addProperty("particle", "#all");
		textures.addProperty("all", texture.toString());

		JsonArray elements = new JsonArray();
		elements.add(cubeElement());

		JsonObject model = new JsonObject();
		model.addProperty("parent", "minecraft:block/block");
		model.add("textures", textures);
		model.add("elements", elements);

		return model;
	}

	private JsonObject cubeElement() {
		JsonObject element = new JsonObject();

		JsonArray from = new JsonArray();
		from.add(0);
		from.add(0);
		from.add(0);
		element.add("from", from);

		JsonArray to = new JsonArray();
		to.add(16);
		to.add(16);
		to.add(16);
		element.add("to", to);

		JsonObject faces = new JsonObject();

		for (String face : new String[] {"down", "up", "north", "south", "west", "east"}) {
			JsonObject faceJson = new JsonObject();

			JsonArray uv = new JsonArray();
			uv.add(0);
			uv.add(0);
			uv.add(16);
			uv.add(16);
			faceJson.add("uv", uv);

			faceJson.addProperty("texture", "#all");
			faceJson.addProperty("cullface", face);
			faceJson.addProperty("tintindex", 0);
			faces.add(face, faceJson);
		}

		element.add("faces", faces);
		return element;
	}

	private ResourceLocation itemTexture(MaterialDefinition material, String layer) {
		return ResourceLocation.fromNamespaceAndPath(material.textureNamespace(), "item/material/color/" + layer);
	}

	private ResourceLocation itemModelId(ResourceLocation id) {
		return ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "models/item/" + id.getPath() + ".json");
	}

	private ResourceLocation blockStateId(ResourceLocation id) {
		return ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "blockstates/" + id.getPath() + ".json");
	}

	private ResourceLocation blockModelId(ResourceLocation id) {
		return ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "models/block/" + id.getPath() + ".json");
	}

	private void assets(ResourceLocation path, JsonObject json) {
		ASSETS.put(path, GSON.toJson(json).getBytes(StandardCharsets.UTF_8));
	}

	private void data(ResourceLocation path, JsonObject json) {
		DATA.put(path, GSON.toJson(json).getBytes(StandardCharsets.UTF_8));
	}
}
package top.matcha.material_core.common.material;

import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.Nullable;
import top.matcha.material_core.common.material.type.MaterialTypeBuilder;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@UtilityClass
public class MaterialTypes {
	public final IMaterialType INGOT = item("ingot")
			.namePattern("%s_ingot")
			.layers("ingot/ingot", "ingot/ingot_secondary")
			.overlay("ingot/ingot_overlay")
			.commonTags("c:ingots")
			.specificTags("c:ingots/%s")
			.build();

	public final IMaterialType PLATE = item("plate")
			.namePattern("%s_plate")
			.layers("plate/plate", "plate/plate_secondary")
			.overlay("plate/plate_overlay")
			.commonTags("c:plates")
			.specificTags("c:plates/%s")
			.build();

	public final IMaterialType NUGGET = item("nugget")
			.namePattern("%s_nugget")
			.layers("nugget/nugget", "nugget/nugget_secondary")
			.overlay("nugget/nugget_overlay")
			.commonTags("c:nuggets")
			.specificTags("c:nuggets/%s")
			.build();

	public final IMaterialType DUST = item("dust")
			.namePattern("%s_dust")
			.layers("dust/dust", "dust/dust_secondary")
			.overlay("dust/dust_overlay")
			.commonTags("c:dusts")
			.specificTags("c:dusts/%s")
			.build();

	public final IMaterialType ROD = item("rod")
			.namePattern("%s_rod")
			.layers("rod/rod", "rod/rod_secondary")
			.overlay("rod/rod_overlay")
			.commonTags("c:rods")
			.specificTags("c:rods/%s")
			.build();

	public final IMaterialType GEAR = item("gear")
			.namePattern("%s_gear")
			.layers("gear/gear", "gear/gear_secondary")
			.overlay("gear/gear_overlay")
			.commonTags("c:gears")
			.specificTags("c:gears/%s")
			.build();

	public final IMaterialType WIRE = item("wire")
			.namePattern("%s_wire")
			.layers("wire/wire", "wire/wire_secondary")
			.overlay("wire/wire_overlay")
			.commonTags("c:wires")
			.specificTags("c:wires/%s")
			.build();

	public final IMaterialType PRISM = item("prism")
			.namePattern("%s_prism")
			.layers("prism/prism", "prism/prism_secondary")
			.overlay("prism/prism_overlay")
			.commonTags("c:prisms")
			.specificTags("c:prisms/%s")
			.build();

	public final IMaterialType RAW_ORE = item("raw_ore")
			.namePattern("raw_%s")
			.layers("raw_ore")
			.commonTags("c:raw_materials")
			.specificTags("c:raw_materials/%s")
			.build();

	public final IMaterialType DIRTY_DUST = item("dirty")
			.namePattern("dirty_%s_dust")
			.layers("dirty/0", "dirty/1")
			.noSecondaryTint()
			.commonTags("mekanism:dirty_dusts")
			.specificTags("mekanism:dirty_dusts/%s")
			.build();

	public final IMaterialType CLUMP = item("clump")
			.namePattern("%s_clump")
			.layers("clump")
			.commonTags("mekanism:clumps")
			.specificTags("mekanism:clumps/%s")
			.build();

	public final IMaterialType SHARD = item("shard")
			.namePattern("%s_shard")
			.layers("shard")
			.commonTags("mekanism:shards")
			.specificTags("mekanism:shards/%s")
			.build();

	public final IMaterialType CRYSTAL = item("crystal")
			.namePattern("%s_crystal")
			.layers("crystal")
			.commonTags("mekanism:crystals")
			.specificTags("mekanism:crystals/%s")
			.build();

	public final IMaterialType BLOCK = block("block")
			.namePattern("%s_block")
			.texture("block/material/color/storage_blocks")
			.commonTags("c:storage_blocks")
			.specificTags("c:storage_blocks/%s")
			.build();

	public final IMaterialType RAW_BLOCK = block("raw_block")
			.namePattern("raw_%s_block")
			.texture("block/material/color/storage_blocks")
			.commonTags("c:storage_blocks")
			.specificTags("c:storage_blocks/raw_%s")
			.build();

	public final IMaterialType MOLTEN = fluid("molten")
			.namePattern("molten_%s")
			.commonTags("c:molten_materials")
			.specificTags("c:molten_%s", "tconstruct:molten_%s")
			.build();

	public final IMaterialType SLURRY = slurry("slurry")
			.namePattern("%s_slurry")
			.slurryTexture("mekanism:slurry/clean")
			.commonTags("mekanism:clean")
			.specificTags("mekanism:clean/%s")
			.build();

	public final IMaterialType DIRTY_SLURRY = slurry("dirty_slurry")
			.namePattern("dirty_%s_slurry")
			.slurryTexture("mekanism:slurry/dirty")
			.commonTags("mekanism:dirty")
			.specificTags("mekanism:dirty/%s")
			.build();

	private final List<IMaterialType> VALUES;
	private final Map<String, IMaterialType> BY_ID;

	static {
		VALUES = List.of(
				INGOT, PLATE, NUGGET, DUST, ROD, GEAR, WIRE, PRISM, RAW_ORE,
				DIRTY_DUST, CLUMP, SHARD, CRYSTAL,
				BLOCK, RAW_BLOCK,
				MOLTEN,
				SLURRY, DIRTY_SLURRY
		);

		Map<String, IMaterialType> byId = new LinkedHashMap<>();

		for (IMaterialType type : VALUES) {
			byId.put(type.id(), type);
		}

		BY_ID = Map.copyOf(byId);
	}

	public List<IMaterialType> values() {
		return VALUES;
	}

	@Nullable
	public IMaterialType byId(String id) {
		return BY_ID.get(id);
	}

	public MaterialTypeBuilder item(String id) {
		return of(MaterialKinds.ITEM, id);
	}

	public MaterialTypeBuilder block(String id) {
		return of(MaterialKinds.BLOCK, id);
	}

	public MaterialTypeBuilder fluid(String id) {
		return of(MaterialKinds.FLUID, id);
	}

	public MaterialTypeBuilder slurry(String id) {
		return of(MaterialKinds.SLURRY, id);
	}

	public MaterialTypeBuilder of(IMaterialKind kind, String id) {
		return new MaterialTypeBuilder(kind, id);
	}
}
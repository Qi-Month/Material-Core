package top.matcha.material_core.common.material;

import lombok.experimental.UtilityClass;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@UtilityClass
public class MiningLevels {
	public final IMiningLevel NONE = () -> null;

	public final IMiningLevel WOODEN = IMiningLevel.of(Tags.Blocks.NEEDS_WOOD_TOOL);
	public final IMiningLevel STONE = IMiningLevel.of(BlockTags.NEEDS_STONE_TOOL);
	public final IMiningLevel GOLD = IMiningLevel.of(Tags.Blocks.NEEDS_GOLD_TOOL);
	public final IMiningLevel IRON = IMiningLevel.of(BlockTags.NEEDS_IRON_TOOL);
	public final IMiningLevel DIAMOND = IMiningLevel.of(BlockTags.NEEDS_DIAMOND_TOOL);
	public final IMiningLevel NETHER = IMiningLevel.of(Tags.Blocks.NEEDS_NETHERITE_TOOL);
	public final IMiningLevel WOOD = WOODEN;
	public final IMiningLevel GOLDEN = GOLD;
	public final IMiningLevel NETHERITE = NETHER;

	private final List<IMiningLevel> VALUES;
	private final Map<String, IMiningLevel> BY_NAME;

	static {
		VALUES = List.of(NONE, WOODEN, STONE, GOLD, IRON, DIAMOND, NETHER);

		Map<String, IMiningLevel> names = new LinkedHashMap<>();
		names.put("none", NONE);
		names.put("wood", WOODEN);
		names.put("wooden", WOODEN);
		names.put("stone", STONE);
		names.put("gold", GOLD);
		names.put("golden", GOLD);
		names.put("iron", IRON);
		names.put("diamond", DIAMOND);
		names.put("nether", NETHER);
		names.put("netherite", NETHER);
		BY_NAME = Map.copyOf(names);
	}

	public List<IMiningLevel> values() {
		return VALUES;
	}

	public IMiningLevel byName(@Nullable String name) {
		if (name == null || name.isBlank()) {
			return NONE;
		}

		IMiningLevel level = BY_NAME.get(name.trim().toLowerCase(Locale.ROOT));

		if (level == null) {
			throw new IllegalArgumentException("Unknown mining level: %s (available: %s)".formatted(name, String.join(", ", BY_NAME.keySet())));
		}

		return level;
	}
}
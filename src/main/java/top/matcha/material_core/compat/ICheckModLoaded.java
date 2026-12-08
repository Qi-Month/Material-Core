package top.matcha.material_core.compat;

import net.minecraftforge.fml.ModList;

public interface ICheckModLoaded {
	static boolean hasMod(String modid) {
		return ModList.get().isLoaded(modid);
	}

	static boolean hasCreate() {
		return hasMod("create");
	}

	static boolean hasTCon() {
		return hasMod("tconstruct");
	}

	static boolean hasKubeJS() {
		return hasMod("kubejs");
	}

	static boolean hasJade() {
		return hasMod("jade");
	}

	static boolean hasJei() {
		return hasMod("jei");
	}

	static boolean hasCurios() {
		return hasMod("curios");
	}

	static boolean hasPatchouli() {
		return hasMod("patchouli");
	}

	static boolean hasIE() {
		return hasMod("immersiveengineering");
	}

	static boolean hasMekanism() {
		return hasMod("mekanism");
	}

	static boolean hasAdAstra() {
		return hasMod("ad_astra");
	}

	static boolean hasFTBQuests() {
		return hasMod("ftbquests");
	}
}
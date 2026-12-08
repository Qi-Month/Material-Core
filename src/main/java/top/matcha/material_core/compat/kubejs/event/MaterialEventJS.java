package top.matcha.material_core.compat.kubejs.event;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventHandler;

/**
 * <pre>{@code
 * MaterialEvents.register((event) => {
 *     event.setCreativeTab("minecraft:ingredients")
 *     event.setNamespace("material_core")
 *
 *     event.create("chromium")
 *         .color(0xEBE3E4, 0xB2ACAD)
 *         .isMetal()
 *         .ingot()
 *         .dust()
 * })
 * }</pre>
 */
public class MaterialEventJS {
	private static final EventGroup GROUP;
	public static final EventHandler REGISTER_EVENT;

	static {
		GROUP = EventGroup.of("MaterialEvents");

		REGISTER_EVENT = GROUP.startup("register", () -> {
			return RegisterMaterialEventJS.class;
		});
	}

	public static void init() {
		GROUP.register();
	}
}
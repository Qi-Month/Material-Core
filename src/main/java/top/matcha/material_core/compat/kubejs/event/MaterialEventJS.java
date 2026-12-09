package top.matcha.material_core.compat.kubejs.event;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventHandler;

public class MaterialEventJS {
	public static final EventGroup GROUP;
	public static final EventHandler REGISTER_EVENT;

	static {
		GROUP = EventGroup.of("MaterialEvents");

		REGISTER_EVENT = GROUP.startup("register", () -> {
			return RegisterMaterialEventJS.class;
		});
	}
}
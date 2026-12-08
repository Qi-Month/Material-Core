package top.matcha.material_core.compat.kubejs;

import dev.latvian.mods.kubejs.event.EventHandler;
import dev.latvian.mods.kubejs.script.ScriptType;
import lombok.experimental.UtilityClass;
import top.matcha.material_core.common.material.event.RegisterMaterialEvent;
import top.matcha.material_core.compat.kubejs.event.MaterialEventJS;
import top.matcha.material_core.compat.kubejs.event.RegisterMaterialEventJS;

@UtilityClass
public class MaterialKubeJSBridge {
	public void post(RegisterMaterialEvent event) {
		EventHandler handler = MaterialEventJS.REGISTER_EVENT;

		if (!handler.hasListeners()) {
			return;
		}

		handler.post(ScriptType.STARTUP, new RegisterMaterialEventJS(event));
	}
}
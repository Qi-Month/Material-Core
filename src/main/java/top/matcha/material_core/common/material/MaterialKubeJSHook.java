package top.matcha.material_core.common.material;

import lombok.experimental.UtilityClass;
import top.matcha.material_core.common.material.event.RegisterMaterialEvent;
import top.matcha.material_core.compat.ICheckModLoaded;
import top.matcha.material_core.compat.kubejs.MaterialKubeJSBridge;

@UtilityClass
public class MaterialKubeJSHook {
	public void post(RegisterMaterialEvent event) {
		if (!ICheckModLoaded.hasKubeJS()) {
			return;
		}

		postToKubeJS(event);
	}

	private void postToKubeJS(RegisterMaterialEvent event) {
		MaterialKubeJSBridge.post(event);
	}
}
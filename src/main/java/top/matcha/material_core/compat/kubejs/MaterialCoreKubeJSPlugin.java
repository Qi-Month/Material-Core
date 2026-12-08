package top.matcha.material_core.compat.kubejs;

import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.script.BindingRegistry;
import top.matcha.material_core.MaterialCore;

public class MaterialCoreKubeJSPlugin implements KubeJSPlugin {
	@Override
	public void registerBindings(BindingRegistry event) {
		event.add("MaterialCore", MaterialCore.class);
	}
}
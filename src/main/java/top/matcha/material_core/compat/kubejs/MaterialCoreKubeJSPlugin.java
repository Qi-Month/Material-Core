package top.matcha.material_core.compat.kubejs;

import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.script.BindingRegistry;
import top.matcha.material_core.MaterialCore;
import top.matcha.material_core.common.material.IMaterialKind;
import top.matcha.material_core.common.material.IMaterialType;
import top.matcha.material_core.common.material.IMiningLevel;
import top.matcha.material_core.common.material.MaterialDefinition;
import top.matcha.material_core.common.material.MaterialKinds;
import top.matcha.material_core.common.material.MaterialManager;
import top.matcha.material_core.common.material.MaterialTypes;
import top.matcha.material_core.common.material.MiningLevels;
import top.matcha.material_core.common.material.event.RegisterMaterialEvent;
import top.matcha.material_core.compat.kubejs.event.MaterialEventJS;

public class MaterialCoreKubeJSPlugin implements KubeJSPlugin {
	@Override
	public void registerEvents(EventGroupRegistry registry) {
		registry.register(MaterialEventJS.GROUP);
	}

	@Override
	public void registerBindings(BindingRegistry event) {
		event.add("MaterialCore", MaterialCore.class);

		event.add("MaterialDefinition", MaterialDefinition.class);
		event.add("IMaterialType", IMaterialType.class);
		event.add("MaterialTypes", MaterialTypes.class);
		event.add("IMaterialKind", IMaterialKind.class);
		event.add("MaterialKinds", MaterialKinds.class);
		event.add("IMiningLevel", IMiningLevel.class);
		event.add("MiningLevels", MiningLevels.class);
		event.add("MaterialManager", MaterialManager.class);
		event.add("RegisterMaterialEvent", RegisterMaterialEvent.class);
	}
}
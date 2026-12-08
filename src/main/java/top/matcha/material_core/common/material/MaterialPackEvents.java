package top.matcha.material_core.common.material;

import lombok.experimental.UtilityClass;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import top.matcha.material_core.MaterialCore;

@EventBusSubscriber(modid = MaterialCore.MODID)
@UtilityClass
public class MaterialPackEvents {
	@SubscribeEvent
	public void onAddPackFinders(AddPackFindersEvent event) {
		event.addRepositorySource(new MaterialPackSource(event.getPackType()));
	}
}
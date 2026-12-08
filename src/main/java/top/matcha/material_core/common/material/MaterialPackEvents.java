package top.matcha.material_core.common.material;

import lombok.experimental.UtilityClass;
import net.minecraft.server.packs.PackType;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import top.matcha.material_core.MaterialCore;

@Mod.EventBusSubscriber(modid = MaterialCore.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
@UtilityClass
public class MaterialPackEvents {
	@SubscribeEvent
	public void onAddPackFinders(AddPackFindersEvent event) {
		PackType type = event.getPackType();

		if (!type.equals(PackType.CLIENT_RESOURCES) && !type.equals(PackType.SERVER_DATA)) {
			return;
		}

		if (MaterialAssets.isEmpty(type)) {
			return;
		}

		event.addRepositorySource(new MaterialPackSource(type));
	}
}
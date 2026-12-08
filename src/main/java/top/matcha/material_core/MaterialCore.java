package top.matcha.material_core;

import dev.latvian.mods.rhino.util.HideFromJS;
import mekanism.common.Mekanism;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import top.matcha.material_core.common.material.MaterialManager;

@Mod(MaterialCore.MODID)
public class MaterialCore {
	public static final String MODID = "material_core";
	public static final String NAME = "Material Core";
	public static final Logger LOGGER = LogManager.getLogger(NAME);

	public MaterialCore(FMLJavaModLoadingContext context) {
		IEventBus bus = context.getModEventBus();

		MaterialManager.bootstrap(bus);
	}

	public static ResourceLocation loadResource(String path) {
		return ResourceLocation.fromNamespaceAndPath(MODID, path);
	}

	@HideFromJS
	public static ResourceLocation loadMekanism(String path) {
		return Mekanism.rl(path);
	}
}
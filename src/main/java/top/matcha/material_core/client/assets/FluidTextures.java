package top.matcha.material_core.client.assets;

import net.minecraft.resources.ResourceLocation;
import top.matcha.material_core.MaterialCore;

public class FluidTextures {
	public static final ResourceLocation MOLTEN_FLOW;
	public static final ResourceLocation MOLTEN_STILL;

	static {
		MOLTEN_FLOW = MaterialCore.loadResource("fluid/molten/flow");
		MOLTEN_STILL = MaterialCore.loadResource("fluid/molten/still");
	}
}
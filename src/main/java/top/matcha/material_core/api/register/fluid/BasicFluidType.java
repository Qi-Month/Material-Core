package top.matcha.material_core.api.register.fluid;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidType;


public abstract class BasicFluidType extends FluidType {
	public BasicFluidType(Properties properties) {
		super(properties);
	}

	public abstract ResourceLocation getFlowingTexture();

	public abstract ResourceLocation getStillTexture();

	public int getTintColor() {
		return 0xFFFFFFFF;
	}
}
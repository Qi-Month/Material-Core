package top.matcha.material_core.api.register.fluid;

import lombok.AllArgsConstructor;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;

@AllArgsConstructor
public class BasicFluidExtensions implements IClientFluidTypeExtensions {
	public BasicFluidType type;

	@Override
	public ResourceLocation getFlowingTexture() {
		return type.getFlowingTexture();
	}

	@Override
	public ResourceLocation getStillTexture() {
		return type.getStillTexture();
	}

	@Override
	public int getTintColor() {
		return type.getTintColor();
	}
}
package top.matcha.material_core.common.fluid.type;

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import top.matcha.material_core.api.register.fluid.BasicFluidType;
import top.matcha.material_core.client.assets.FluidTextures;

public class MoltenType extends BasicFluidType {
	private final int color;

	@Nullable
	private final ResourceLocation still;
	@Nullable
	private final ResourceLocation flowing;

	public MoltenType(Properties properties, int color) {
		this(properties, color, null, null);
	}

	public MoltenType(Properties properties, int color, @Nullable ResourceLocation still, @Nullable ResourceLocation flowing) {
		super(properties.lightLevel(10)
				.temperature(1300)
				.viscosity(6000));
		this.color = color;
		this.still = still;
		this.flowing = flowing;
	}

	@Override
	public int getTintColor() {
		return color | 0xFF000000;
	}

	@Override
	public ResourceLocation getStillTexture() {
		return still == null ? FluidTextures.MOLTEN_STILL : still;
	}

	@Override
	public ResourceLocation getFlowingTexture() {
		return flowing == null ? FluidTextures.MOLTEN_FLOW : flowing;
	}
}
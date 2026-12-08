package top.matcha.material_core.compat.mekanism;

import lombok.experimental.UtilityClass;
import mekanism.api.MekanismAPI;
import mekanism.api.chemical.slurry.Slurry;
import mekanism.api.chemical.slurry.SlurryBuilder;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import top.matcha.material_core.MaterialCore;
import top.matcha.material_core.common.material.*;

@UtilityClass
public class MekanismMaterialCompat {
	public final ResourceLocation DEFAULT_SLURRY_TEXTURE = MaterialCore.loadMekanism("slurry/clean");

	public void register(MaterialDefinition material, IMaterialType type) {
		ResourceLocation id = material.id(type);
		ResourceLocation texture = type.slurryTexture();
		int tint = material.primaryColor() & 0xFFFFFF;

		SlurryBuilder builder = SlurryBuilder.builder(texture == null ? DEFAULT_SLURRY_TEXTURE : texture)
				.tint(tint);

		MaterialRegistration.add(MekanismAPI.SLURRY_REGISTRY_NAME, id, () -> {
			return new Slurry(builder);
		});
	}

	@Nullable
	public Slurry getSlurry(MaterialDefinition material, IMaterialType type) {
		return MekanismAPI.slurryRegistry().getValue(material.id(type));
	}

	@Nullable
	public Slurry getSlurry(MaterialDefinition material) {
		return getSlurry(material, MaterialTypes.SLURRY);
	}

	@Nullable
	public Slurry getDirtySlurry(MaterialDefinition material) {
		return getSlurry(material, MaterialTypes.DIRTY_SLURRY);
	}
}
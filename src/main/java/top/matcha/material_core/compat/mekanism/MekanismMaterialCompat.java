package top.matcha.material_core.compat.mekanism;

import lombok.experimental.UtilityClass;
import mekanism.api.MekanismAPI;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalBuilder;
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

		ChemicalBuilder builder = ChemicalBuilder.builder(texture == null ? DEFAULT_SLURRY_TEXTURE : texture)
				.tint(tint);

		MaterialRegistration.add(MekanismAPI.CHEMICAL_REGISTRY_NAME, id, () -> {
			return new Chemical(builder);
		});
	}

	@Nullable
	public Chemical getSlurry(MaterialDefinition material, IMaterialType type) {
		return MekanismAPI.CHEMICAL_REGISTRY.getOptional(material.id(type)).orElse(null);
	}

	@Nullable
	public Chemical getSlurry(MaterialDefinition material) {
		return getSlurry(material, MaterialTypes.SLURRY);
	}

	@Nullable
	public Chemical getDirtySlurry(MaterialDefinition material) {
		return getSlurry(material, MaterialTypes.DIRTY_SLURRY);
	}
}
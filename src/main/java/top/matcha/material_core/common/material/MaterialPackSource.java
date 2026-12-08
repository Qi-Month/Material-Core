package top.matcha.material_core.common.material;

import lombok.AllArgsConstructor;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import org.jetbrains.annotations.NotNull;
import top.matcha.material_core.MaterialCore;

import java.util.Optional;
import java.util.function.Consumer;

@AllArgsConstructor
public class MaterialPackSource implements RepositorySource, Pack.ResourcesSupplier {
	private final PackType type;

	@Override
	public void loadPacks(@NotNull Consumer<Pack> onLoad) {
		if (MaterialAssets.isEmpty(type)) {
			return;
		}

		String id = MaterialCore.MODID + "_materials_" + type.getDirectory();

		PackLocationInfo location = new PackLocationInfo(id, Component.translatable("resourcePack.material_core.material"),
				PackSource.BUILT_IN, Optional.empty());
		Pack pack = Pack.readMetaAndCreate(location, this, type, new PackSelectionConfig(true, Pack.Position.BOTTOM, false));

		if (pack != null) {
			onLoad.accept(pack);
		} else {
			MaterialCore.LOGGER.error("Failed to create the material resource pack {}", id);
		}
	}

	@Override
	public @NotNull PackResources openPrimary(@NotNull PackLocationInfo location) {
		return new MaterialPack(location, type, MaterialAssets.files(type));
	}

	@Override
	public @NotNull PackResources openFull(@NotNull PackLocationInfo location, Pack.@NotNull Metadata metadata) {
		return openPrimary(location);
	}
}
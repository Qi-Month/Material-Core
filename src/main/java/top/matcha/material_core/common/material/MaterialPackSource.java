package top.matcha.material_core.common.material;

import lombok.AllArgsConstructor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import org.jetbrains.annotations.NotNull;
import top.matcha.material_core.MaterialCore;

import java.util.Map;
import java.util.function.Consumer;

@AllArgsConstructor
public class MaterialPackSource implements RepositorySource {
	private final PackType type;

	@Override
	public void loadPacks(@NotNull Consumer<Pack> onLoad) {
		Map<ResourceLocation, byte[]> files = MaterialAssets.files(type);

		if (files.isEmpty()) {
			return;
		}

		String id = MaterialCore.MODID + "_materials_" + type.getDirectory();

		Pack pack = Pack.readMetaAndCreate(
				id,
				Component.translatable("resourcePack.material_core.material"),
				true,
				(name) -> new MaterialPack(name, type, files),
				type,
				Pack.Position.BOTTOM,
				PackSource.BUILT_IN
		);

		if (pack != null) {
			onLoad.accept(pack);
		} else {
			MaterialCore.LOGGER.error("Failed to create the material resource pack {}", id);
		}
	}
}
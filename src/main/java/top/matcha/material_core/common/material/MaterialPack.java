package top.matcha.material_core.common.material;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.AbstractPackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.IoSupplier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public class MaterialPack extends AbstractPackResources {
	private final PackType type;
	private final Map<ResourceLocation, byte[]> files;

	public MaterialPack(PackLocationInfo location, PackType type, Map<ResourceLocation, byte[]> files) {
		super(location);
		this.type = type;
		this.files = files;
	}

	@Override
	public boolean isHidden() {
		return true;
	}

	@Nullable
	@Override
	public IoSupplier<InputStream> getRootResource(String... elements) {
		if (elements.length == 1 && PACK_META.equals(elements[0])) {
			byte[] meta = MaterialAssets.createPackMeta(type).getBytes(StandardCharsets.UTF_8);
			return () -> new ByteArrayInputStream(meta);
		}

		return null;
	}

	@Nullable
	@Override
	public IoSupplier<InputStream> getResource(@NotNull PackType type, @NotNull ResourceLocation location) {
		if (type != this.type) {
			return null;
		}

		byte[] bytes = files.get(location);
		return bytes == null ? null : () -> {
			return new ByteArrayInputStream(bytes);
		};
	}

	@Override
	public void listResources(@NotNull PackType packType, @NotNull String namespace, @NotNull String path, @NotNull ResourceOutput output) {
		if (packType != type) {
			return;
		}

		for (Map.Entry<ResourceLocation, byte[]> entry : files.entrySet()) {
			ResourceLocation location = entry.getKey();

			if (!location.getNamespace().equals(namespace)) {
				continue;
			}

			String file = location.getPath();

			if (!path.isEmpty() && !file.startsWith(path + "/")) {
				continue;
			}

			output.accept(location, () -> {
				return new ByteArrayInputStream(entry.getValue());
			});
		}
	}

	@Override
	public @NotNull Set<String> getNamespaces(@NotNull PackType packType) {
		if (packType != type) {
			return Set.of();
		}

		Set<String> namespaces = new LinkedHashSet<>();

		for (ResourceLocation location : files.keySet()) {
			namespaces.add(location.getNamespace());
		}

		return namespaces;
	}

	@Override
	public void close() {
	}
}
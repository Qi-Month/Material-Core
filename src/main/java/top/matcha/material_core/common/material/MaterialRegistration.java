package top.matcha.material_core.common.material;

import lombok.experimental.UtilityClass;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.RegisterEvent;
import top.matcha.material_core.MaterialCore;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

@UtilityClass
public class MaterialRegistration {
	private final Map<ResourceKey<? extends Registry<?>>, List<MaterialRegistrationEntry<?>>> PENDING = new LinkedHashMap<>();
	private final Set<ResourceKey<? extends Registry<?>>> FLUSHED = new LinkedHashSet<>();

	public <T> void add(ResourceKey<? extends Registry<T>> key, ResourceLocation id, Supplier<? extends T> supplier) {
		if (FLUSHED.contains(key)) {
			MaterialCore.LOGGER.error("The {} registry event has already finished, {} can no longer be registered (materials must be defined in RegisterMaterialEvent)", key.location(), id);
			return;
		}

		PENDING.computeIfAbsent(key, (resource) -> {
			return new ArrayList<>();
		}).add(new MaterialRegistrationEntry<>(id, supplier));
	}

	public boolean isEmpty() {
		return PENDING.isEmpty();
	}

	public int size(ResourceKey<? extends Registry<?>> key) {
		List<MaterialRegistrationEntry<?>> entries = PENDING.get(key);
		return entries == null ? 0 : entries.size();
	}

	public int total() {
		int total = 0;

		for (List<MaterialRegistrationEntry<?>> entries : PENDING.values()) {
			total += entries.size();
		}

		return total;
	}

	public void flush(RegisterEvent event) {
		FLUSHED.add(event.getRegistryKey());

		List<MaterialRegistrationEntry<?>> entries = PENDING.remove(event.getRegistryKey());

		if (entries == null || entries.isEmpty()) {
			return;
		}

		for (MaterialRegistrationEntry<?> entry : entries) {
			register(event, entry);
		}
	}

	private void register(RegisterEvent event, MaterialRegistrationEntry<?> entry) {
		event.register((ResourceKey) event.getRegistryKey(), entry.id(), (Supplier) entry.supplier());
	}
}
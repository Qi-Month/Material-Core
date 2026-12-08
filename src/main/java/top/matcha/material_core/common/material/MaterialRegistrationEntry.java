package top.matcha.material_core.common.material;

import net.minecraft.resources.ResourceLocation;

import java.util.function.Supplier;

public record MaterialRegistrationEntry<T>(ResourceLocation id, Supplier<? extends T> supplier) {
}
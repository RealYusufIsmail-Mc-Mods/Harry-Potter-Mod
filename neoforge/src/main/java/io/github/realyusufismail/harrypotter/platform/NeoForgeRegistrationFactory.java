package io.github.realyusufismail.harrypotter.platform;

import io.github.realyusufismail.harrypotter.platform.registry.RegistrationProvider;
import io.github.realyusufismail.harrypotter.platform.registry.RegistryObject;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

public class NeoForgeRegistrationFactory implements RegistrationProvider.Factory {
    private static final List<DeferredRegister<?>> REGISTERS = new ArrayList<>();

    public static void register(IEventBus modBus) {
        REGISTERS.forEach(register -> register.register(modBus));
    }

    @Override
    public <T> RegistrationProvider<T> create(ResourceKey<? extends Registry<T>> registryKey, String modId) {
        DeferredRegister<T> register = DeferredRegister.create(registryKey, modId);
        REGISTERS.add(register);
        return new Provider<>(register);
    }

    private static class Provider<T> implements RegistrationProvider<T> {
        private final DeferredRegister<T> register;
        private final List<RegistryObject<T>> entries = new ArrayList<>();

        private Provider(DeferredRegister<T> register) {
            this.register = register;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <I extends T> RegistryObject<I> register(String name, Supplier<? extends I> supplier) {
            DeferredHolder<T, I> holder = register.register(name, supplier);
            RegistryObject<I> object = new RegistryObject<>() {
                @Override
                public ResourceKey<I> getResourceKey() {
                    return (ResourceKey<I>) holder.getKey();
                }

                @Override
                public I get() {
                    return holder.get();
                }

                @Override
                public Holder<I> asHolder() {
                    return (Holder<I>) holder;
                }
            };
            entries.add((RegistryObject<T>) object);
            return object;
        }

        @Override
        public Collection<RegistryObject<T>> getEntries() {
            return Collections.unmodifiableList(entries);
        }
    }
}

package io.github.realyusufismail.harrypotter.capabilities;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import io.github.realyusufismail.harrypotter.HarryPotterMod;

import java.util.Optional;

public final class SavedFields {
    private SavedFields() {
    }

    public static <A> MapCodec<A> field(String data, String name, Codec<A> codec, A fallback) {
        return logged(data, name, codec).lenientOptionalFieldOf(name, fallback);
    }

    public static <A> MapCodec<Optional<A>> field(String data, String name, Codec<A> codec) {
        return logged(data, name, codec).lenientOptionalFieldOf(name);
    }

    private static <A> Codec<A> logged(String data, String name, Codec<A> codec) {
        return codec.mapResult(new Codec.ResultFunction<A>() {
            @Override
            public <T> DataResult<Pair<A, T>> apply(DynamicOps<T> ops, T input, DataResult<Pair<A, T>> result) {
                if (result.error().isPresent()) {
                    HarryPotterMod.LOGGER.warn("Could not read {} of {}, using the default. It held {}",
                            name, data, input);
                }
                return result;
            }

            @Override
            public <T> DataResult<T> coApply(DynamicOps<T> ops, A input, DataResult<T> result) {
                return result;
            }
        });
    }
}

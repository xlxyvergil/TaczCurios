package com.xlxyvergil.tcc.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;

/**
 * 赤毒转换配方的序列化器（1.21.1：{@link MapCodec} + {@link StreamCodec}）。
 * {@code time} 缺省 40，且强制 &gt;= 1；{@code kuva} 必须 &gt;= 1。
 */
public class KuvaConversionRecipeSerializer implements RecipeSerializer<KuvaConversionRecipe> {

    private static final Codec<Integer> POSITIVE_INT = Codec.intRange(1, Integer.MAX_VALUE);

    private final MapCodec<KuvaConversionRecipe> codec;
    private final StreamCodec<RegistryFriendlyByteBuf, KuvaConversionRecipe> streamCodec;

    public KuvaConversionRecipeSerializer() {
        this.codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
                        Ingredient.MAP_CODEC_NONEMPTY.fieldOf("ingredient")
                                .forGetter(KuvaConversionRecipe::ingredient),
                        POSITIVE_INT.fieldOf("kuva").forGetter(KuvaConversionRecipe::kuva),
                        POSITIVE_INT.optionalFieldOf("time", 40).forGetter(KuvaConversionRecipe::time))
                .apply(instance, KuvaConversionRecipe::new));
        this.streamCodec = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, KuvaConversionRecipe::ingredient,
                ByteBufCodecs.VAR_INT, KuvaConversionRecipe::kuva,
                ByteBufCodecs.VAR_INT, KuvaConversionRecipe::time,
                KuvaConversionRecipe::new);
    }

    @Override
    public MapCodec<KuvaConversionRecipe> codec() {
        return this.codec;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, KuvaConversionRecipe> streamCodec() {
        return this.streamCodec;
    }
}

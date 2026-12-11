package com.xlxyvergil.tcc.recipe;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * 商店商品条目的序列化器（1.20.1 形态：fromJson / fromNetwork / toNetwork）。
 *
 * <p>数据包字段：</p>
 * <pre>{@code
 * {
 *   "type": "tcc:shop_entry",
 *   "item": "tcc:prophecy_pact",          // 商品物品 id（必填）
 *   "variant": "prophecy_pact",           // 可选：变体 id（不带命名空间，按 tcc: 解析）
 *   "currency": "minecraft:netherite_scrap", // 货币物品 id（必填）
 *   "price": 2,                           // 单价（必填，正整数）
 *   "order": 0                            // 可选：目录排序号（默认 0，同号按配方 id 字典序）
 * }
 * }</pre>
 */
public class ShopEntryRecipeSerializer implements RecipeSerializer<ShopEntryRecipe> {

    @Override
    public ShopEntryRecipe fromJson(ResourceLocation id, JsonObject json) {
        Item item = readItem(id, json, "item", true);
        Item currency = readItem(id, json, "currency", true);
        String variant = GsonHelper.getAsString(json, "variant", null);
        int price = GsonHelper.getAsInt(json, "price", 0);
        if (price <= 0) {
            throw new IllegalArgumentException("Shop entry " + id + " needs a positive price, was " + price);
        }
        int order = GsonHelper.getAsInt(json, "order", 0);
        return new ShopEntryRecipe(id, item, variant, currency, price, order);
    }

    @Override
    public ShopEntryRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
        Item item = ForgeRegistries.ITEMS.getValue(buf.readResourceLocation());
        String variant = buf.readBoolean() ? buf.readUtf() : null;
        Item currency = ForgeRegistries.ITEMS.getValue(buf.readResourceLocation());
        int price = buf.readVarInt();
        int order = buf.readVarInt();
        if (item == null || item == Items.AIR || currency == null || currency == Items.AIR) {
            throw new IllegalArgumentException("Shop entry " + id + " references an unregistered item");
        }
        return new ShopEntryRecipe(id, item, variant, currency, price, order);
    }

    @Override
    public void toNetwork(FriendlyByteBuf buf, ShopEntryRecipe recipe) {
        buf.writeResourceLocation(ForgeRegistries.ITEMS.getKey(recipe.item()));
        boolean hasVariant = recipe.variantId() != null;
        buf.writeBoolean(hasVariant);
        if (hasVariant) {
            buf.writeUtf(recipe.variantId());
        }
        buf.writeResourceLocation(ForgeRegistries.ITEMS.getKey(recipe.currency()));
        buf.writeVarInt(recipe.price());
        buf.writeVarInt(recipe.order());
    }

    /** 读一个物品 id；缺失或未注册时抛异常（数据包写错就应该在加载日志里显眼）。 */
    private static Item readItem(ResourceLocation id, JsonObject json, String key, boolean required) {
        String raw = GsonHelper.getAsString(json, key, null);
        if (raw == null) {
            if (required) {
                throw new IllegalArgumentException("Shop entry " + id + " is missing '" + key + "'");
            }
            return Items.AIR;
        }
        ResourceLocation itemId = ResourceLocation.tryParse(raw);
        Item item = itemId == null ? null : ForgeRegistries.ITEMS.getValue(itemId);
        if (item == null || item == Items.AIR) {
            throw new IllegalArgumentException("Shop entry " + id + " references unknown item '" + raw + "'");
        }
        return item;
    }
}

package com.xlxyvergil.tcc.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.item.crafting.RecipeManager;
import org.jetbrains.annotations.Nullable;

/**
 * 客户端配方表来源：赤毒转换表随原版配方同步下来，客户端直接从当前世界的
 * {@link ClientLevel#getRecipeManager()} 读取。
 *
 * <p>单独放在客户端包：服务端永远不会加载这个类，公共代码只通过
 * {@link com.xlxyvergil.tcc.datapack.KuvaConversionManager#registerClientSource} 拿到它。
 */
public final class ClientRecipeSource {

    private ClientRecipeSource() {
    }

    @Nullable
    public static RecipeManager recipes() {
        ClientLevel level = Minecraft.getInstance().level;
        return level == null ? null : level.getRecipeManager();
    }
}

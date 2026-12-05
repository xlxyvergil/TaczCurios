package com.xlxyvergil.tcc.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.item.crafting.RecipeManager;

import javax.annotation.Nullable;

/**
 * 客户端配方表来源：赤毒转换表随原版配方同步下发，客户端直接从当前世界的
 * {@link ClientLevel#getRecipeManager()} 读取，不自己维护镜像。
 *
 * <p>单独放在客户端包：专用服务器永远不会加载这个类，公共代码只通过
 * {@link com.xlxyvergil.tcc.datapack.KuvaConversionManager#registerClientSource} 拿到它。</p>
 *
 * <p>返回 {@code null} 表示还没进入世界（主菜单 / 正在连接），调用方按「查不到转换」处理。</p>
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

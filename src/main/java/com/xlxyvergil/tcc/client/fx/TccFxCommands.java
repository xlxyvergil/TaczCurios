package com.xlxyvergil.tcc.client.fx;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.xlxyvergil.tcc.Tcc;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 客户端特效命令：{@code /tcc fx reload}（照 xlvb /xlvb fx reload）。
 *
 * <p>清 FXHelper 的 .fx 缓存并停掉全部活动工作台效果 —— 下一拍 clientTick
 * 用新资源重建。配合 {@code /photon_editor} 调参导出后使用，改参数不用重启游戏。</p>
 *
 * <p>恢复某个效果的默认参数：删掉 {@code ldlib/assets/tcc/fx/<name>.fx} 与
 * {@code ldlib/projects/fxproj/<name>.fxproj}，再 reload（启动时会自动补生成）。</p>
 */
@Mod.EventBusSubscriber(modid = Tcc.MODID, value = Dist.CLIENT)
public final class TccFxCommands {

    private TccFxCommands() {
    }

    @SubscribeEvent
    public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("tcc")
                .then(Commands.literal("fx")
                        .then(Commands.literal("reload").executes(ctx -> {
                            int cleared = WorkbenchPhotonEffects.reload();
                            // .fx 走 ResourceManager.open：资源管理器也要重载，否则读到旧文件
                            Minecraft.getInstance().reloadResourcePacks();
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                    "已清空 " + cleared + " 条 FX 缓存并重载资源；工作台效果下一拍重建。"), true);
                            return cleared;
                        })));
        event.getDispatcher().register(root);
    }
}

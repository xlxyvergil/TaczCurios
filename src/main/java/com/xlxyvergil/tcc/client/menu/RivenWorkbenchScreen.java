package com.xlxyvergil.tcc.client.menu;

import com.xlxyvergil.tcc.items.curios.riven.RivenAffix;
import com.xlxyvergil.tcc.items.curios.riven.RivenCostUtil;
import com.xlxyvergil.tcc.items.curios.riven.RivenData;
import com.xlxyvergil.tcc.items.curios.riven.RivenModifiers;
import com.xlxyvergil.tcc.menu.RivenWorkbenchMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

/**
 * 裂隙工作台界面（纯色绘制，不依赖贴图）。
 */
public class RivenWorkbenchScreen extends AbstractContainerScreen<RivenWorkbenchMenu> {

    private static final int WIDTH = 176;
    private static final int HEIGHT = 318;

    /** 本帧刷新按钮是否可用；由 {@link #render} 在绘制前算好，绘制/点击共用。 */
    private boolean rerollAvailable;

    public RivenWorkbenchScreen(RivenWorkbenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = WIDTH;
        this.imageHeight = HEIGHT;
        this.inventoryLabelY = 320;
    }

    /** 锁定数达到当前词条数时不能再刷新（服务端也会拒绝并退费）。 */
    private boolean canReroll() {
        RivenData data = this.menu.rivenData();
        return data != null && data.lockCount() < data.affixes().size();
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(this.leftPos, this.topPos, this.leftPos + WIDTH, this.topPos + HEIGHT, 0xFF1B1B1B);
        graphics.fill(this.leftPos, this.topPos, this.leftPos + WIDTH, this.topPos + 2, 0xFF5A4A7A);
        graphics.fill(this.leftPos + 8, this.topPos + 42, this.leftPos + 168, this.topPos + 112, 0xFF101010);
        graphics.fill(this.leftPos + 28, this.topPos + 18, this.leftPos + 94, this.topPos + 36, 0xFF3A2A5A);
        graphics.fill(this.leftPos + 98, this.topPos + 18, this.leftPos + 164, this.topPos + 36, 0xFF3A2A5A);
        if (!this.rerollAvailable) {
            graphics.fill(this.leftPos + 98, this.topPos + 18, this.leftPos + 164, this.topPos + 36, 0xFF262626);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, 8, 6, 0xFFFFFF, false);
        RivenData data = this.menu.rivenData();
        if (data == null) {
            graphics.drawString(this.font, Component.translatable("gui.tcc.riven_workbench.empty"),
                    8, 70, 0x777777, false);
        } else {
            List<RivenAffix> affixes = data.affixes();
            com.xlxyvergil.tcc.util.FusionData fusion =
                    com.xlxyvergil.tcc.util.FusionData.from(this.menu.getSlot(0).getItem());
            // 显示顺序：减益排最后、增益按幅度降序；index 是存储下标，锁位仍按它来。
            int[] order = data.displayOrder();
            for (int row = 0; row < order.length; row++) {
                int index = order[row];
                RivenAffix affix = affixes.get(index);
                int y = 44 + row * 16;
                double shown = RivenModifiers.actualValue(affix, fusion);
                int color = shown >= 0.0D ? 0x55FF55 : 0xFF5555;
                graphics.drawString(this.font, data.isLocked(index) ? "\u25a0" : "\u25a1", 10, y, 0xAAAAAA, false);
                graphics.drawString(this.font, Component.translatable("riven.affix." + affix.id()),
                        26, y, color, false);
                String amount = (shown >= 0.0D ? "+" : "-") + RivenModifiers.formatAmount(affix, shown);
                graphics.drawString(this.font, amount, 164 - this.font.width(amount), y, color, false);
            }
            graphics.drawString(this.font, Component.translatable("gui.tcc.riven_workbench.rolls", data.rolls()),
                    8, 114, 0x999999, false);
        }
        String reveal = Component.translatable("gui.tcc.riven_workbench.reveal").getString();
        graphics.drawString(this.font, reveal, 61 - this.font.width(reveal) / 2 + 8, 24, 0xFFFFFF, false);
        String reroll = Component.translatable("gui.tcc.riven_workbench.reroll").getString();
        graphics.drawString(this.font, reroll, 131 - this.font.width(reroll) / 2 + 8, 24,
                this.rerollAvailable ? 0xFFFFFF : 0x555555, false);
        String cost = Component.translatable("gui.tcc.riven_workbench.cost", this.menu.rerollCost()).getString();
        graphics.drawString(this.font, cost, 88 - this.font.width(cost) / 2, 108, 0xFFAA00, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && this.minecraft != null && this.minecraft.gameMode != null) {
            double x = mouseX - this.leftPos;
            double y = mouseY - this.topPos;
            if (x >= 28 && x < 94 && y >= 18 && y < 36) {
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId,
                        RivenWorkbenchMenu.BUTTON_REVEAL);
                return true;
            }
            if (x >= 98 && x < 164 && y >= 18 && y < 36) {
                if (this.canReroll()) {
                    this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId,
                            RivenWorkbenchMenu.BUTTON_REROLL);
                }
                return true;
            }
            RivenData data = this.menu.rivenData();
            if (data != null && x >= 8 && x < 24) {
                int[] order = data.displayOrder();
                for (int row = 0; row < order.length; row++) {
                    int rowY = 42 + row * 16;
                    if (y >= rowY && y < rowY + 16) {
                        // 点第 row 行 = 锁 displayOrder()[row] 对应的存储下标。
                        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId,
                                RivenWorkbenchMenu.BUTTON_LOCK_BASE + order[row]);
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.rerollAvailable = this.canReroll();
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        int x = mouseX - this.leftPos;
        int y = mouseY - this.topPos;
        if (x >= 28 && x < 94 && y >= 18 && y < 36) {
            graphics.renderTooltip(this.font,
                    Component.translatable("gui.tcc.riven_workbench.reveal.tip", RivenCostUtil.REVEAL_COST),
                    mouseX, mouseY);
        } else if (x >= 98 && x < 164 && y >= 18 && y < 36) {
            graphics.renderTooltip(this.font,
                    Component.translatable("gui.tcc.riven_workbench.reroll.tip", this.menu.rerollCost()),
                    mouseX, mouseY);
        }
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderTooltip(graphics, mouseX, mouseY);
    }
}

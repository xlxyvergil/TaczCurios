package com.xlxyvergil.tcc.client.menu;

import com.xlxyvergil.tcc.menu.KuvaSiphonMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;

import java.util.List;
import net.minecraft.world.entity.player.Inventory;

/**
 * 赤毒汲取器界面。
 */
public class KuvaSiphonScreen extends AbstractContainerScreen<KuvaSiphonMenu> {

    private static final int WIDTH = 176;
    private static final int HEIGHT = 238;

    public KuvaSiphonScreen(KuvaSiphonMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = WIDTH;
        this.imageHeight = HEIGHT;
        this.inventoryLabelY = 240;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(this.leftPos, this.topPos, this.leftPos + WIDTH, this.topPos + HEIGHT, 0xFF1B1B1B);
        graphics.fill(this.leftPos, this.topPos, this.leftPos + WIDTH, this.topPos + 2, 0xFF7A2A3A);
        graphics.fill(this.leftPos + 8, this.topPos + 44, this.leftPos + 170, this.topPos + 158, 0xFF101010);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, 8, 6, 0xFFFFFF, false);
        for (int i = 0; i < 9; i++) {
            int x = 8 + i * 18;
            int total = this.menu.total(i);
            int progress = this.menu.progress(i);
            graphics.fill(x, 36, x + 16, 39, 0xFF333333);
            if (total > 0) {
                int width = Math.min(16, progress * 16 / Math.max(1, total));
                graphics.fill(x, 36, x + width, 39, 0xFFB3123C);
            }
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        int x = mouseX - this.leftPos;
        int y = mouseY - this.topPos;
        for (int i = 0; i < 9; i++) {
            int bx = 8 + i * 18;
            if (x >= bx && x < bx + 16 && y >= 36 && y < 40) {
                graphics.renderComponentTooltip(this.font, List.of(Component.translatable("gui.tcc.kuva_siphon.progress",
                                this.menu.progress(i), this.menu.total(i))), mouseX, mouseY);
                break;
            }
        }
    }
}

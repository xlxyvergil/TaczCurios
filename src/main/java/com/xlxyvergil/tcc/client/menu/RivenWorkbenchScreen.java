package com.xlxyvergil.tcc.client.menu;

import com.xlxyvergil.tcc.blocks.RivenWorkbenchBlockEntity;
import com.xlxyvergil.tcc.items.curios.riven.RivenAffix;
import com.xlxyvergil.tcc.items.curios.riven.RivenCostUtil;
import com.xlxyvergil.tcc.items.curios.riven.RivenData;
import com.xlxyvergil.tcc.items.curios.riven.RivenModifiers;
import com.xlxyvergil.tcc.menu.RivenWorkbenchMenu;
import com.xlxyvergil.tcc.registries.TccItems;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Locale;

/**
 * 裂罅工作台界面（纯色绘制，不依赖贴图）。
 *
 * <p>176×224 单栏布局：9 格转换材料（y=6）+ 9 条进度条（y=24..28）→ 词条面板（内区 10..166 / 31..77）→
 * 裂罅输入格（46,84）+ 揭示/循环按钮（67..131 / 83..101），两者同顶同底、整对水平居中 →
 * 「已循环」居中 y=104 → 「赤毒」y=115 /「消耗赤毒」y=124 两行 → 玩家物品栏。
 */
public class RivenWorkbenchScreen extends AbstractContainerScreen<RivenWorkbenchMenu> {

    private static final int WIDTH = 176;
    private static final int HEIGHT = 224;

    /** 面板与文本配色，常量值与商店 TeshinShopScreen 保持一致。 */
    private static final int COLOR_PANEL = 0xF0181818;
    private static final int COLOR_FRAME = 0xFF3A3A3A;
    private static final int COLOR_LIST = 0xFF1A1A1A;
    /** 词条行三态背景与每行底部 1px 分隔线，取自商店列表。 */
    private static final int COLOR_ROW = 0xFF2A2A2A;
    private static final int COLOR_ROW_HOVER = 0xFF343434;
    private static final int COLOR_ROW_LOCKED = 0xFF2E4A78;
    private static final int COLOR_ROW_LINE = 0xFF1A1A1A;
    /** 扁平槽位框：暗底 + 单一亮灰 1px 边框。 */
    private static final int COLOR_SLOT_BORDER = 0xFF4A4A4A;
    private static final int COLOR_SLOT_CONTAINER_BG = 0xFF1E1E1E;
    private static final int COLOR_SLOT_PLAYER_BG = 0xFF2A2A2A;
    /** 主文字 / 次要文字 / 强调数值 / 警告数值。 */
    private static final int COLOR_TEXT = 0xFFFFFFFF;
    private static final int COLOR_TEXT_DIM = 0xFF9A9A9A;
    private static final int COLOR_ACCENT_VALUE = 0xFFFFC84A;
    private static final int COLOR_TEXT_WARN = 0xFFFF5555;
    /** 按钮：可用（常态/悬停）与禁用两套 1px 边框 + 内缩填充，取自商店的扁平按钮。 */
    private static final int COLOR_BUTTON = 0xFF2E2E2E;
    private static final int COLOR_BUTTON_HOVER = 0xFF3A3A3A;
    private static final int COLOR_BUTTON_BORDER = 0xFF8B8B8B;
    private static final int COLOR_BUTTON_OFF = 0xFF1B1B1B;
    private static final int COLOR_BUTTON_BORDER_OFF = 0xFF555555;
    private static final int COLOR_BUTTON_TEXT_OFF = 0xFF8A8A8A;
    /** 玩家背包区「物品栏」标签。 */
    private static final int COLOR_LABEL = 0xFF9A9A9A;
    /** 转换进度条：边框 / 底槽 / 绿色填充（取自原赤毒汲取器）。 */
    private static final int COLOR_BAR_FRAME = 0xFF3A3A3A;
    private static final int COLOR_BAR_TRACK = 0xFF1A1A1A;
    private static final int COLOR_BAR_FILL = 0xFF55C855;

    /** 界面内所有非槽位文字统一 0.8 缩放。 */
    private static final float TEXT_SCALE = 0.8f;

    /** {@link #formatCompact} 的单位序列：K / M / B 逐级除以 1000。 */
    private static final char[] COMPACT_UNITS = {'K', 'M', 'B'};

    /** 词条列表第一行的顶端与行高；行背景、文字、悬停与点击共用这两个值。 */
    private static final int ROW_TOP = 32;
    private static final int ROW_HEIGHT = 11;
    private static final int MAX_ROWS = 4;
    /** 词条面板内区：x 10..166、y 31..77；外框各向外 1px（x 9..167、y 30..78）。 */
    private static final int ROW_PANEL_LEFT = 10;
    private static final int ROW_PANEL_RIGHT = 166;
    private static final int ROW_PANEL_TOP = 31;
    private static final int ROW_PANEL_BOTTOM = 77;
    /**
     * 词条行背景与行底分隔线的绘制区：x 11..165，左右各内缩 1px。
     *
     * <p>纵向本来就有 1px 空隙（内区顶 31 → 首行 32、末行止于 76 → 内区底 77、行间另有 1px 分隔线），
     * 横向取同样的 1px 后行填充不再贴住面板边框。悬停/点击仍按 10..166 判定，边缘照旧可点。
     */
    private static final int ROW_FILL_LEFT = 11;
    private static final int ROW_FILL_RIGHT = 165;
    /** 词条行文字：名称起点 x=16，数值右对齐到 x=160（均为 0.8 缩放后的屏幕坐标）。 */
    private static final int ROW_NAME_X = 16;
    private static final int ROW_VALUE_RIGHT = 160;
    private static final int ROW_TEXT_OFFSET_Y = 2;

    /** 单按钮：x 67..131（宽 64）、y 83..101（高 18），与左侧输入格的 18×18 框同顶同底；文字基线 y=88。 */
    private static final int BUTTON_X = 67;
    private static final int BUTTON_Y = 83;
    private static final int BUTTON_WIDTH = 64;
    private static final int BUTTON_HEIGHT = 18;
    private static final int BUTTON_CENTER_X = BUTTON_X + BUTTON_WIDTH / 2;
    private static final int BUTTON_TEXT_Y = BUTTON_Y + 5;

    /** 三种状态行/标签的基线：已循环 104、赤毒 115、消耗赤毒 124，三者都整行居中于 x=88。 */
    private static final int STATUS_CENTER_X = 88;
    private static final int ROLLS_LINE_Y = 104;
    private static final int KUVA_LINE_Y = 115;
    private static final int COST_LINE_Y = 124;

    /** 转换材料 9 格与进度条：格 y=6（x = 8 + i*18），进度条 y=24..28（宽 16、高 4）。 */
    private static final int PROGRESS_X = 8;
    private static final int PROGRESS_Y = 24;
    private static final int PROGRESS_SPACING = 18;
    private static final int PROGRESS_WIDTH = 16;
    private static final int PROGRESS_HEIGHT = 4;
    private static final int PROGRESS_FILL_WIDTH = PROGRESS_WIDTH - 2;
    private static final int PROGRESS_FILL_HEIGHT = PROGRESS_HEIGHT - 2;

    /** 词条列表空态提示：水平居中于面板中心 x=88，y=54。 */
    private static final int HINT_CENTER_X = 88;
    private static final int HINT_Y = 54;

    /** 「物品栏」标签基线：y=136，玩家背包首行（y=145）上方。 */
    private static final int INVENTORY_LABEL_Y = 136;

    /** 本帧按钮语义与可用性；由 {@link #render} 在绘制前算好，绘制/点击共用。 */
    private boolean buttonReroll;
    private boolean buttonAvailable;

    /** 本帧鼠标悬停的词条行（-1 表示没有命中），由 {@link #render} 每帧重算。 */
    private int hoveredRow = -1;

    public RivenWorkbenchScreen(RivenWorkbenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = WIDTH;
        this.imageHeight = HEIGHT;
        this.inventoryLabelY = INVENTORY_LABEL_Y;
    }

    /**
     * 每帧按输入格（容器槽 0）的物品决定唯一按钮的语义与可用性：
     * 空 → 揭示（禁用）；未揭秘裂罅 → 揭示（赤毒足够才可用）；
     * 已揭示裂罅 → 循环（可锁定词条尚存且赤毒足够本次消耗）；其它物品 → 揭示（禁用）。
     */
    private void updateButton() {
        ItemStack input = this.menu.getSlot(RivenWorkbenchMenu.INPUT_SLOT).getItem();
        if (input.is(TccItems.RIVEN)) {
            this.buttonReroll = true;
            this.buttonAvailable = this.menu.lockCount() <= RivenCostUtil.maxLocks()
                    && this.menu.lockCount() < this.menu.affixCount()
                    && this.menu.kuvaLong() >= this.menu.rerollCost();
            return;
        }
        this.buttonReroll = false;
        this.buttonAvailable = input.is(TccItems.RIVEN_UNIDENTIFIED)
                && this.menu.kuvaLong() >= RivenCostUtil.REVEAL_COST;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x0 = this.leftPos;
        int y0 = this.topPos;
        int x1 = x0 + WIDTH;
        int y1 = y0 + HEIGHT;
        // 底板 + 1px 外框
        graphics.fill(x0, y0, x1, y1, COLOR_PANEL);
        graphics.fill(x0, y0, x1, y0 + 1, COLOR_FRAME);
        graphics.fill(x0, y1 - 1, x1, y1, COLOR_FRAME);
        graphics.fill(x0, y0 + 1, x0 + 1, y1 - 1, COLOR_FRAME);
        graphics.fill(x1 - 1, y0 + 1, x1, y1 - 1, COLOR_FRAME);
        // 无标题带：面板自身从 y=0 起始，首行内容直接是 y=6 的 9 格转换材料。
        // 词条列表面板（带边框）：外框 9..167 / 30..78，内区 10..166 / 31..77；
        // 每行的三态背景 + 底部 1px 分隔线只画在 11..165，横向与纵向都留出 1px。
        graphics.fill(x0 + ROW_PANEL_LEFT - 1, y0 + ROW_PANEL_TOP - 1,
                x0 + ROW_PANEL_RIGHT + 1, y0 + ROW_PANEL_BOTTOM + 1, COLOR_FRAME);
        graphics.fill(x0 + ROW_PANEL_LEFT, y0 + ROW_PANEL_TOP,
                x0 + ROW_PANEL_RIGHT, y0 + ROW_PANEL_BOTTOM, COLOR_LIST);
        RivenData data = this.menu.rivenData();
        if (data != null) {
            int[] order = data.displayOrder();
            for (int row = 0; row < order.length && row < MAX_ROWS; row++) {
                int rowTop = y0 + ROW_TOP + row * ROW_HEIGHT;
                // 末行按面板内区底边裁掉 1px，保证 11px 行高不越过内框。
                int rowBottom = Math.min(rowTop + ROW_HEIGHT, y0 + ROW_PANEL_BOTTOM);
                // 已锁定 > 悬停 > 普通，与商店列表的三态优先级一致。
                int background = data.isLocked(order[row])
                        ? COLOR_ROW_LOCKED
                        : (row == this.hoveredRow ? COLOR_ROW_HOVER : COLOR_ROW);
                graphics.fill(x0 + ROW_FILL_LEFT, rowTop, x0 + ROW_FILL_RIGHT, rowBottom - 1, background);
                graphics.fill(x0 + ROW_FILL_LEFT, rowBottom - 1, x0 + ROW_FILL_RIGHT, rowBottom,
                        COLOR_ROW_LINE);
            }
        }
        // 单按钮：可用/不可用两套底色，悬停只对可用态提亮。
        drawButton(graphics, x0 + BUTTON_X, y0 + BUTTON_Y, this.buttonAvailable,
                isOverButton(mouseX, mouseY));
        drawSlotFrames(graphics);
        drawProgressBars(graphics);
    }

    private boolean isOverButton(double mouseX, double mouseY) {
        int x = (int) (mouseX - this.leftPos);
        int y = (int) (mouseY - this.topPos);
        return x >= BUTTON_X && x < BUTTON_X + BUTTON_WIDTH
                && y >= BUTTON_Y && y < BUTTON_Y + BUTTON_HEIGHT;
    }

    /** 扁平18×18槽位框：16×16 暗底 + 1px 亮灰边框。 */
    private void drawSlotFrames(GuiGraphics graphics) {
        for (Slot slot : this.menu.slots) {
            boolean container = slot.index < RivenWorkbenchMenu.CONTAINER_SLOTS;
            int background = container ? COLOR_SLOT_CONTAINER_BG : COLOR_SLOT_PLAYER_BG;
            int x = this.leftPos + slot.x;
            int y = this.topPos + slot.y;
            graphics.fill(x - 1, y - 1, x + 17, y + 17, COLOR_SLOT_BORDER);
            graphics.fill(x, y, x + 16, y + 16, background);
        }
    }

    /** 9 条转换进度条：每条 16×4，内有 14×2 绿填充，从左往右。 */
    private void drawProgressBars(GuiGraphics graphics) {
        for (int i = 0; i < RivenWorkbenchBlockEntity.INPUT_COUNT; i++) {
            int x = this.leftPos + PROGRESS_X + i * PROGRESS_SPACING;
            int y = this.topPos + PROGRESS_Y;
            graphics.fill(x, y, x + PROGRESS_WIDTH, y + PROGRESS_HEIGHT, COLOR_BAR_FRAME);
            graphics.fill(x + 1, y + 1, x + 1 + PROGRESS_FILL_WIDTH, y + 1 + PROGRESS_FILL_HEIGHT,
                    COLOR_BAR_TRACK);
            int total = this.menu.total(i);
            if (total <= 0) {
                continue;
            }
            int done = Math.max(0, Math.min(this.menu.progress(i), total));
            int filled = (int) Math.round((double) PROGRESS_FILL_WIDTH * done / total);
            if (filled > 0) {
                graphics.fill(x + 1, y + 1, x + 1 + filled, y + 1 + PROGRESS_FILL_HEIGHT, COLOR_BAR_FILL);
            }
        }
    }

    /**
     * 鼠标所在的词条行（-1 表示没有命中）。
     *
     * <p>行起点与行高与 {@link #renderBg} 的行背景、{@link #mouseClicked} 的锁定判定共用：
     * 第 i 行占 32 + i*11 起的 11px。
     */
    private int rowAt(double mouseX, double mouseY) {
        RivenData data = this.menu.rivenData();
        if (data == null) {
            return -1;
        }
        int x = (int) (mouseX - this.leftPos);
        int y = (int) (mouseY - this.topPos);
        if (x < ROW_PANEL_LEFT || x >= ROW_PANEL_RIGHT
                || y < ROW_TOP || y >= ROW_TOP + MAX_ROWS * ROW_HEIGHT) {
            return -1;
        }
        int row = (y - ROW_TOP) / ROW_HEIGHT;
        return row < data.affixes().size() && row < MAX_ROWS ? row : -1;
    }

    /** 扁平按钮：1px 外框 + 内缩 1px 的填充，无 3D 斜面；禁用态边框与文字一并变暗。 */
    private void drawButton(GuiGraphics graphics, int x, int y, boolean available, boolean hovered) {
        int border = available ? COLOR_BUTTON_BORDER : COLOR_BUTTON_BORDER_OFF;
        int fill = !available ? COLOR_BUTTON_OFF : (hovered ? COLOR_BUTTON_HOVER : COLOR_BUTTON);
        graphics.fill(x, y, x + BUTTON_WIDTH, y + BUTTON_HEIGHT, border);
        graphics.fill(x + 1, y + 1, x + BUTTON_WIDTH - 1, y + BUTTON_HEIGHT - 1, fill);
    }

    /** 0.8 缩放绘制一段文字，(x, y) 是缩放前坐标（即文字左上角的屏幕位置）。 */
    private void drawScaledString(GuiGraphics graphics, String text, int x, int y, int color) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(TEXT_SCALE, TEXT_SCALE, 1f);
        graphics.drawString(this.font, text, 0, 0, color, false);
        graphics.pose().popPose();
    }

    /** 一段「标签 + 数值」按 0.8 缩放后的宽度，用于整行居中。 */
    private int segmentWidth(String label, String value) {
        return Math.round((this.font.width(label) + this.font.width(value)) * TEXT_SCALE);
    }

    /**
     * 一行「标签 + 数值」：标签灰、数值按类型着色，整段共用 0.8 缩放。
     *
     * <p>每段独立 {@code pushPose/translate/scale/drawString/popPose}。
     */
    private void drawStatusSegment(GuiGraphics graphics, String label, String value, int x, int y,
                                   int valueColor) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(TEXT_SCALE, TEXT_SCALE, 1f);
        graphics.drawString(this.font, label, 0, 0, COLOR_TEXT_DIM, false);
        graphics.drawString(this.font, value, this.font.width(label), 0, valueColor, false);
        graphics.pose().popPose();
    }

    /**
     * 三行状态：「已循环」y=104、「赤毒」y=115、「消耗赤毒」y=124，三者都按 0.8 缩放后的整行宽度居中于 88。
     * 赤毒不足时消耗一行的数值用红色，其余用金色。
     */
    private void drawStatusLines(GuiGraphics graphics) {
        String rollsLabel = Component.translatable("gui.tcc.riven_workbench.rolls.label").getString();
        String rollsValue = Long.toString(this.menu.rolls());
        drawStatusSegment(graphics, rollsLabel, rollsValue,
                STATUS_CENTER_X - segmentWidth(rollsLabel, rollsValue) / 2, ROLLS_LINE_Y, COLOR_TEXT);

        String kuvaLabel = Component.translatable("gui.tcc.kuva_total.label").getString();
        String kuvaValue = formatCompact(this.menu.kuvaLong());
        drawStatusSegment(graphics, kuvaLabel, kuvaValue,
                STATUS_CENTER_X - segmentWidth(kuvaLabel, kuvaValue) / 2, KUVA_LINE_Y, COLOR_ACCENT_VALUE);

        String costLabel = Component.translatable("gui.tcc.riven_workbench.cost.label").getString();
        String costValue = formatCompact(this.menu.rerollCost());
        int costColor = this.menu.kuvaLong() < this.menu.rerollCost()
                ? COLOR_TEXT_WARN
                : COLOR_ACCENT_VALUE;
        drawStatusSegment(graphics, costLabel, costValue,
                STATUS_CENTER_X - segmentWidth(costLabel, costValue) / 2, COST_LINE_Y, costColor);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        // 无标题：标题带与标题文字已删除，界面内容从 y=6 的转换格开始。
        // 没有已揭示裂罅（空槽或未揭秘裂罅）时显示空态提示，否则逐行绘制词条。
        RivenData data = this.menu.rivenData();
        if (data == null) {
            // 空态提示：整句按 0.8 缩放后水平居中于 x=88，y=54。
            String hint = Component.translatable("gui.tcc.riven_workbench.empty").getString();
            drawScaledString(graphics, hint,
                    HINT_CENTER_X - Math.round(this.font.width(hint) * TEXT_SCALE / 2f),
                    HINT_Y, COLOR_TEXT_DIM);
        } else {
            List<RivenAffix> affixes = data.affixes();
            com.xlxyvergil.tcc.util.FusionData fusion =
                    com.xlxyvergil.tcc.util.FusionData.from(this.menu.getSlot(0).getItem());
            // 显示顺序：有益在前、有害垫底；index 是存储下标，锁位仍按它来。
            int[] order = data.displayOrder();
            for (int row = 0; row < order.length && row < MAX_ROWS; row++) {
                int index = order[row];
                RivenAffix affix = affixes.get(index);
                int y = ROW_TOP + row * ROW_HEIGHT + ROW_TEXT_OFFSET_Y;
                double shown = RivenModifiers.actualValue(affix, fusion);
                int color = data.isBeneficial(index) ? 0x55FF55 : 0xFF5555;
                // 名称从 ROW_NAME_X=16 起排；数值按 0.8 缩放后的宽度右对齐到 ROW_VALUE_RIGHT=160。
                String name = Component.translatable("riven.affix." + affix.id()).getString();
                drawScaledString(graphics, name, ROW_NAME_X, y, color);
                String amount = RivenModifiers.formatAmount(affix, shown);
                drawScaledString(graphics, amount,
                        ROW_VALUE_RIGHT - Math.round(this.font.width(amount) * TEXT_SCALE), y, color);
            }
        }
        // 单按钮文字：揭示 / 循环由输入格物品决定，0.8 缩放后水平居中于 67..131（中心 99）。
        String buttonLabel = Component.translatable(this.buttonReroll
                ? "gui.tcc.riven_workbench.reroll"
                : "gui.tcc.riven_workbench.reveal").getString();
        drawScaledString(graphics, buttonLabel,
                BUTTON_CENTER_X - Math.round(this.font.width(buttonLabel) * TEXT_SCALE / 2f),
                BUTTON_TEXT_Y, this.buttonAvailable ? COLOR_TEXT : COLOR_BUTTON_TEXT_OFF);
        // 「已循环」→「赤毒」→「消耗赤毒」三行，任何输入状态下都显示。
        drawStatusLines(graphics);
        // 玩家背包 3×9 首行（y=145）上方的「物品栏」标签 (8,136)。
        drawScaledString(graphics, Component.translatable("container.inventory").getString(),
                8, INVENTORY_LABEL_Y, COLOR_LABEL);
    }

    /**
     * 千分位缩写：{@code 999 → "999"}、{@code 1234 → "1.2K"}、{@code 15300000 → "15.3M"}。
     *
     * <p>单位只看绝对值量级（≥10^9 → B，≥10^6 → M，≥10^3 → K），绝不进位：
     * {@code 999999 → "999.9K"}、{@code 999999999 → "999.9M"}。保留 1 位小数时向下截断，
     * 整数不带小数点（{@code 2000 → "2K"}）；符号始终在数字之前（{@code -1234 → "-1.2K"}）。
     */
    public static String formatCompact(long value) {
        long magnitude = Math.abs(value);
        long divisor;
        int unit;
        if (magnitude >= 1_000_000_000L) {
            divisor = 1_000_000_000L;
            unit = 2;
        } else if (magnitude >= 1_000_000L) {
            divisor = 1_000_000L;
            unit = 1;
        } else if (magnitude >= 1_000L) {
            divisor = 1_000L;
            unit = 0;
        } else {
            return Long.toString(value);
        }
        // 先做 double 除法再放大 10 倍：Long.MAX_VALUE 也不会溢出。
        double scaled = (double) value / divisor;
        double truncated = Math.floor(Math.abs(scaled) * 10.0) / 10.0;
        String number = truncated == Math.floor(truncated)
                ? Long.toString((long) truncated)
                : String.format(Locale.ROOT, "%.1f", truncated);
        return (scaled < 0 ? "-" : "") + number + COMPACT_UNITS[unit];
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && this.minecraft != null && this.minecraft.gameMode != null) {
            double x = mouseX - this.leftPos;
            double y = mouseY - this.topPos;
            if (x >= BUTTON_X && x < BUTTON_X + BUTTON_WIDTH
                    && y >= BUTTON_Y && y < BUTTON_Y + BUTTON_HEIGHT) {
                // 不可用时只吞事件，不发包；服务端仍会复验状态与赤毒。
                if (this.buttonAvailable) {
                    this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId,
                            this.buttonReroll ? RivenWorkbenchMenu.BUTTON_REROLL : RivenWorkbenchMenu.BUTTON_REVEAL);
                }
                return true;
            }
            RivenData data = this.menu.rivenData();
            if (data != null) {
                int row = this.rowAt(mouseX, mouseY);
                if (row >= 0) {
                    // 整行可点：点第 row 行 = 锁 displayOrder()[row] 对应的存储下标。
                    // 已锁定的行始终可点（解锁）；未锁定行在锁定数达到配置上限后不再发包。
                    int index = data.displayOrder()[row];
                    if (data.isLocked(index) || this.menu.lockCount() < RivenCostUtil.maxLocks()) {
                        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId,
                                RivenWorkbenchMenu.BUTTON_LOCK_BASE + index);
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.updateButton();
        this.hoveredRow = this.rowAt(mouseX, mouseY);
        // 1.21 起 renderBackground 由 AbstractContainerScreen#render 统一调用（带模糊/背景层参数），
        // 这里不再显式调用，避免重复绘制。
        super.render(graphics, mouseX, mouseY, partialTick);
        // 按钮 tooltip 不绘制；这里只保留物品 tooltip。
        // 原版只在自己的 render 里调用 renderTooltip，这里必须显式补上，否则物品 tooltip 永远不显示。
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        if (this.hoveredSlot != null && this.hoveredSlot.hasItem()) {
            ItemStack stack = this.hoveredSlot.getItem();
            graphics.renderTooltip(this.font, this.getTooltipFromContainerItem(stack),
                    stack.getTooltipImage(), stack, mouseX, mouseY);
            return;
        }
        super.renderTooltip(graphics, mouseX, mouseY);
    }
}

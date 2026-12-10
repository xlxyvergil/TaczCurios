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
 * <p>176×190 双栏布局：9 格转换材料（y=6）+ 9 条进度条（y=24..28），左侧词条面板（外框 7..103 / 30..78，
 * 行填充 11..99）与右侧状态面板（外框 107..168 / 30..78），裂罅输入格（64,84）+ 揭示/循环按钮
 * （85..112 / 83..100），两者同顶同底、整对水平居中，玩家物品栏首行 y=113。
 * 状态面板三组「标签在上、数值在下」，0.6 缩放、各自水平居中于 x=138：
 * 已循环（33/40）、赤毒（48/55）、消耗赤毒（63/70）。</p>
 *
 * <p>本类只允许在物理客户端加载：由 {@code client.TccClientSetup} 在 {@code FMLClientSetupEvent}
 * 里通过 {@code MenuScreens.register} 引用，服务端类不静态引用本类。</p>
 */
public class RivenWorkbenchScreen extends AbstractContainerScreen<RivenWorkbenchMenu> {

    private static final int WIDTH = 176;
    private static final int HEIGHT = 190;

    /** 面板与文本配色：赤毒（Kuva）深红主题，暖黑底 + 红色描边与强调。 */
    private static final int COLOR_PANEL_TOP = 0xF0241619;
    private static final int COLOR_PANEL_BOTTOM = 0xF0150C10;
    private static final int COLOR_FRAME = 0xFF4A3238;
    private static final int COLOR_ACCENT = 0xFFC8323C;
    private static final int COLOR_ACCENT_BRIGHT = 0xFFE05560;
    private static final int COLOR_LIST = 0xFF1A1014;
    /** 词条行三态背景与每行底部 1px 分隔线。 */
    private static final int COLOR_ROW = 0xFF2A1C20;
    private static final int COLOR_ROW_HOVER = 0xFF3A262C;
    private static final int COLOR_ROW_LOCKED = 0xFF5A2028;
    private static final int COLOR_ROW_LINE = 0xFF1A1014;
    /** 扁平槽位框：暗底 + 暖灰 1px 边框。 */
    private static final int COLOR_SLOT_BORDER = 0xFF5A4248;
    private static final int COLOR_SLOT_CONTAINER_BG = 0xFF241820;
    private static final int COLOR_SLOT_PLAYER_BG = 0xFF2E2028;
    /** 主文字 / 次要文字 / 强调数值 / 警告数值。 */
    private static final int COLOR_TEXT = 0xFFFFFFFF;
    private static final int COLOR_TEXT_DIM = 0xFFA89098;
    private static final int COLOR_ACCENT_VALUE = 0xFFFFC84A;
    private static final int COLOR_TEXT_WARN = 0xFFFF5555;
    /** 按钮：可用（常态/悬停）红色描边，禁用灰。 */
    private static final int COLOR_BUTTON = 0xFF3A2028;
    private static final int COLOR_BUTTON_HOVER = 0xFF4E2A32;
    private static final int COLOR_BUTTON_BORDER = 0xFFC8323C;
    private static final int COLOR_BUTTON_OFF = 0xFF20181C;
    private static final int COLOR_BUTTON_BORDER_OFF = 0xFF55484C;
    private static final int COLOR_BUTTON_TEXT_OFF = 0xFF8A7A80;
    /** 玩家背包区「物品栏」标签。 */
    private static final int COLOR_LABEL = 0xFFA89098;
    /** 转换进度条：暗红底槽 + 赤毒红渐变填充 + 亮色前沿。 */
    private static final int COLOR_BAR_TRACK = 0xFF3A2228;
    private static final int COLOR_BAR_FILL_TOP = 0xFFE05560;
    private static final int COLOR_BAR_FILL_BOTTOM = 0xFFA02830;
    private static final int COLOR_BAR_TIP = 0xFFFFB0A0;

    /** 界面内词条 / 按钮 / 标签文字统一 0.8 缩放；状态面板三组用 0.6。 */
    private static final float TEXT_SCALE = 0.8f;
    private static final float STATUS_TEXT_SCALE = 0.6f;

    /** {@link #formatCompact} 的单位序列：K / M / B 逐级除以 1000。 */
    private static final char[] COMPACT_UNITS = {'K', 'M', 'B'};

    /** 词条列表第一行的顶端与行高；行背景、文字、悬停与点击共用这两个值。 */
    private static final int ROW_TOP = 32;
    private static final int ROW_HEIGHT = 11;
    private static final int MAX_ROWS = 4;
    /** 词条面板内区：x 8..102、y 31..77；外框各向外 1px（x 7..103、y 30..78）。 */
    private static final int ROW_PANEL_LEFT = 8;
    private static final int ROW_PANEL_RIGHT = 103;
    private static final int ROW_PANEL_TOP = 31;
    private static final int ROW_PANEL_BOTTOM = 78;
    /**
     * 词条行背景与行底分隔线的绘制区：x 11..99（宽 88），左右各内缩 3px。
     * 纵向本来就有 1px 空隙（内区顶 31、首行 32、行间另有 1px 分隔线），横向留同样的边距后
     * 行填充不再贴住面板边框；悬停/点击按 8..103 判定，边缘照旧可点。
     */
    private static final int ROW_FILL_LEFT = 11;
    private static final int ROW_FILL_RIGHT = 99;
    /** 词条行文字在行内水平居中的中心 x（填充区 11..99）。 */
    private static final int ROW_CENTER_X = (ROW_FILL_LEFT + ROW_FILL_RIGHT) / 2;
    private static final int ROW_TEXT_OFFSET_Y = 2;

    /** 单按钮：x 85..112（宽 28）、y 83..100（高 18），与左侧输入格的 18×18 框同顶同底；文字顶端 y=86。 */
    private static final int BUTTON_X = 85;
    private static final int BUTTON_Y = 83;
    private static final int BUTTON_WIDTH = 28;
    private static final int BUTTON_HEIGHT = 18;
    private static final int BUTTON_CENTER_X = BUTTON_X + BUTTON_WIDTH / 2;
    // 文字墨迹高 6.5（8px 字身 × 0.8），按钮内框 84..100 共 16，垂直居中后墨迹顶 88.75，取 89。
    private static final int BUTTON_TEXT_Y = BUTTON_Y + 6;

    /** 状态面板内区：x 108..167、y 31..77；外框各向外 1px（x 107..168、y 30..78）。 */
    private static final int STATUS_PANEL_LEFT = 108;
    private static final int STATUS_PANEL_RIGHT = 168;
    private static final int STATUS_PANEL_TOP = 31;
    private static final int STATUS_PANEL_BOTTOM = 78;
    /** 状态面板三组：中心 x=138，「标签 / 数值」两行顶端依次为 33/40、48/55、63/70（行距 15）。 */
    private static final int STATUS_CENTER_X = 138;
    private static final int ROLLS_LABEL_Y = 33;
    private static final int ROLLS_VALUE_Y = 40;
    private static final int KUVA_LABEL_Y = 48;
    private static final int KUVA_VALUE_Y = 55;
    private static final int COST_LABEL_Y = 63;
    private static final int COST_VALUE_Y = 70;

    /** 转换材料 9 格与进度条：格 y=6（x = 8 + i*18），进度条 y=25..28（宽 16、高 3）。
     * 上下留白均为 2px：槽框底 23、条 25..27、模块框顶 30。 */
    private static final int PROGRESS_X = 8;
    private static final int PROGRESS_Y = 25;
    private static final int PROGRESS_SPACING = 18;
    private static final int PROGRESS_WIDTH = 16;
    private static final int PROGRESS_HEIGHT = 3;

    /** 词条列表空态提示：水平居中于词条面板中心 x=55，y=54。 */
    private static final int HINT_CENTER_X = (ROW_PANEL_LEFT + ROW_PANEL_RIGHT) / 2;
    private static final int HINT_Y = 54;

    /** 「物品栏」标签基线：y=104，玩家背包首行（y=113）上方。 */
    private static final int INVENTORY_LABEL_Y = 104;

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
     * 空槽为揭示（禁用），未揭秘裂罅为揭示（赤毒足够才可用），
     * 已揭示裂罅为循环（可锁定词条尚存且赤毒足够本次消耗），其它物品为揭示（禁用）。
     */
    /** 创造模式玩家循环免费。 */
    private boolean isFreeCost() {
        return this.minecraft != null && this.minecraft.player != null && this.minecraft.player.isCreative();
    }

    private void updateButton() {
        ItemStack input = this.menu.getSlot(RivenWorkbenchMenu.INPUT_SLOT).getItem();
        boolean free = this.isFreeCost();
        if (input.is(TccItems.RIVEN.get())) {
            this.buttonReroll = true;
            this.buttonAvailable = this.menu.lockCount() <= RivenCostUtil.maxLocks()
                    && this.menu.lockCount() < this.menu.affixCount()
                    && (free || this.menu.kuvaLong() >= this.menu.rerollCost());
            return;
        }
        // 揭示不消耗赤毒，有未揭秘裂罅即可用。
        this.buttonReroll = false;
        this.buttonAvailable = input.is(TccItems.RIVEN_UNIDENTIFIED.get());
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x0 = this.leftPos;
        int y0 = this.topPos;
        int x1 = x0 + WIDTH;
        int y1 = y0 + HEIGHT;
        // 暖黑渐变底板 + 1px 外框
        graphics.fillGradient(x0, y0, x1, y1, COLOR_PANEL_TOP, COLOR_PANEL_BOTTOM);
        graphics.fill(x0, y0, x1, y0 + 1, COLOR_FRAME);
        graphics.fill(x0, y1 - 1, x1, y1, COLOR_FRAME);
        graphics.fill(x0, y0 + 1, x0 + 1, y1 - 1, COLOR_FRAME);
        graphics.fill(x1 - 1, y0 + 1, x1, y1 - 1, COLOR_FRAME);
        // 顶部一条赤毒强调线 + 四角 L 形饰角，点出 Kuva 主题
        graphics.fill(x0 + 1, y0 + 1, x1 - 1, y0 + 2, COLOR_ACCENT);
        drawCornerAccents(graphics, x0, y0, x1, y1);
        // 左侧词条面板（带边框）：外框 7..103 / 30..78，内区 8..102 / 31..77。
        drawInsetPanel(graphics, x0 + ROW_PANEL_LEFT, y0 + ROW_PANEL_TOP,
                x0 + ROW_PANEL_RIGHT, y0 + ROW_PANEL_BOTTOM);
        // 右侧状态面板：与词条面板同边框/填充色。
        drawInsetPanel(graphics, x0 + STATUS_PANEL_LEFT, y0 + STATUS_PANEL_TOP,
                x0 + STATUS_PANEL_RIGHT, y0 + STATUS_PANEL_BOTTOM);
        // 三组状态之间的两条暗分隔线（已循环 / 赤毒 / 消耗）
        graphics.fill(x0 + STATUS_PANEL_LEFT + 3, y0 + 45, x0 + STATUS_PANEL_RIGHT - 3, y0 + 46, COLOR_FRAME);
        graphics.fill(x0 + STATUS_PANEL_LEFT + 3, y0 + 60, x0 + STATUS_PANEL_RIGHT - 3, y0 + 61, COLOR_FRAME);
        RivenData data = this.menu.rivenData();
        if (data != null) {
            int[] order = data.displayOrder();
            for (int row = 0; row < order.length && row < MAX_ROWS; row++) {
                int rowTop = y0 + ROW_TOP + row * ROW_HEIGHT;
                int rowBottom = Math.min(rowTop + ROW_HEIGHT, y0 + ROW_PANEL_BOTTOM);
                boolean locked = data.isLocked(order[row]);
                int background = locked ? COLOR_ROW_LOCKED
                        : (row == this.hoveredRow ? COLOR_ROW_HOVER : COLOR_ROW);
                graphics.fill(x0 + ROW_FILL_LEFT, rowTop, x0 + ROW_FILL_RIGHT, rowBottom - 1, background);
                graphics.fill(x0 + ROW_FILL_LEFT, rowBottom - 1, x0 + ROW_FILL_RIGHT, rowBottom,
                        COLOR_ROW_LINE);
                // 锁定行左缘一条亮红竖条 + 简易锁形标记，未锁定悬停行左缘淡条
                if (locked) {
                    graphics.fill(x0 + ROW_FILL_LEFT, rowTop, x0 + ROW_FILL_LEFT + 2, rowBottom - 1,
                            COLOR_ACCENT_BRIGHT);
                    drawLockGlyph(graphics, x0 + ROW_FILL_LEFT + 3, rowTop + 3, COLOR_ACCENT_BRIGHT);
                } else if (row == this.hoveredRow) {
                    graphics.fill(x0 + ROW_FILL_LEFT, rowTop, x0 + ROW_FILL_LEFT + 1, rowBottom - 1,
                            COLOR_ACCENT);
                }
            }
        }
        drawButton(graphics, x0 + BUTTON_X, y0 + BUTTON_Y, this.buttonAvailable,
                isOverButton(mouseX, mouseY));
        drawSlotFrames(graphics);
        drawProgressBars(graphics);
    }

    /** 内嵌面板：1px 外框 + 暗底 + 顶部一条强调细线。 */
    private void drawInsetPanel(GuiGraphics graphics, int left, int top, int right, int bottom) {
        graphics.fill(left - 1, top - 1, right + 1, bottom + 1, COLOR_FRAME);
        graphics.fill(left, top, right, bottom, COLOR_LIST);
        graphics.fill(left, top, right, top + 1, COLOR_ACCENT);
    }

    /** 面板四角的 L 形红色饰角（各 5px 臂长、1px 粗）。 */
    private void drawCornerAccents(GuiGraphics graphics, int x0, int y0, int x1, int y1) {
        int arm = 5;
        int c = COLOR_ACCENT_BRIGHT;
        graphics.fill(x0, y0, x0 + arm, y0 + 1, c);
        graphics.fill(x0, y0, x0 + 1, y0 + arm, c);
        graphics.fill(x1 - arm, y0, x1, y0 + 1, c);
        graphics.fill(x1 - 1, y0, x1, y0 + arm, c);
        graphics.fill(x0, y1 - 1, x0 + arm, y1, c);
        graphics.fill(x0, y1 - arm, x0 + 1, y1, c);
        graphics.fill(x1 - arm, y1 - 1, x1, y1, c);
        graphics.fill(x1 - 1, y1 - arm, x1, y1, c);
    }

    /** 3×4 像素的简易锁形标记：上方开口锁环 + 下方实心锁体。 */
    private void drawLockGlyph(GuiGraphics graphics, int x, int y, int color) {
        graphics.fill(x, y, x + 1, y + 1, color);
        graphics.fill(x + 2, y, x + 3, y + 1, color);
        graphics.fill(x, y + 1, x + 3, y + 4, color);
    }

    private boolean isOverButton(double mouseX, double mouseY) {
        int x = (int) (mouseX - this.leftPos);
        int y = (int) (mouseY - this.topPos);
        return x >= BUTTON_X && x < BUTTON_X + BUTTON_WIDTH
                && y >= BUTTON_Y && y < BUTTON_Y + BUTTON_HEIGHT;
    }

    /** 扁平 18×18 槽位框：16×16 暗底 + 1px 暖灰边框；裂罅输入格用红色描边突出。 */
    private void drawSlotFrames(GuiGraphics graphics) {
        for (Slot slot : this.menu.slots) {
            boolean container = slot.index < RivenWorkbenchMenu.CONTAINER_SLOTS;
            int background = container ? COLOR_SLOT_CONTAINER_BG : COLOR_SLOT_PLAYER_BG;
            int border = slot.index == RivenWorkbenchMenu.INPUT_SLOT ? COLOR_ACCENT : COLOR_SLOT_BORDER;
            int x = this.leftPos + slot.x;
            int y = this.topPos + slot.y;
            graphics.fill(x - 1, y - 1, x + 17, y + 17, border);
            graphics.fill(x, y, x + 16, y + 16, background);
            // 底缘一条更暗的内线，制造轻微内凹感
            graphics.fill(x, y + 15, x + 16, y + 16, 0xFF140C10);
        }
    }

    /** 9 条转换进度条：暗红底槽 + 赤毒红渐变填充 + 1px 亮色前沿。 */
    private void drawProgressBars(GuiGraphics graphics) {
        for (int i = 0; i < RivenWorkbenchBlockEntity.INPUT_COUNT; i++) {
            int x = this.leftPos + PROGRESS_X + i * PROGRESS_SPACING;
            int y = this.topPos + PROGRESS_Y;
            int bottom = y + PROGRESS_HEIGHT;
            graphics.fill(x, y, x + PROGRESS_WIDTH, bottom, COLOR_BAR_TRACK);
            int total = this.menu.total(i);
            if (total <= 0) {
                continue;
            }
            int done = Math.max(0, Math.min(this.menu.progress(i), total));
            int filled = (int) (PROGRESS_WIDTH * (double) done / total);
            if (filled > 0) {
                graphics.fillGradient(x, y, x + filled, bottom, COLOR_BAR_FILL_TOP, COLOR_BAR_FILL_BOTTOM);
                // 进度前沿一条亮色，读起来像能量在往前推
                graphics.fill(x + filled - 1, y, x + filled, bottom, COLOR_BAR_TIP);
            }
        }
    }

    /**
     * 鼠标所在的词条行（-1 表示没有命中）。
     * 行起点与行高与 {@link #renderBg} 的行背景、{@link #mouseClicked} 的锁定判定共用：第 i 行占 32 + i*11 起的 11px。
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

    /** 扁平按钮：1px 外框 + 内缩填充；可用态红描边，悬停提亮并在底缘加一条辉光线。 */
    private void drawButton(GuiGraphics graphics, int x, int y, boolean available, boolean hovered) {
        int border = available ? COLOR_BUTTON_BORDER : COLOR_BUTTON_BORDER_OFF;
        int fill = !available ? COLOR_BUTTON_OFF : (hovered ? COLOR_BUTTON_HOVER : COLOR_BUTTON);
        graphics.fill(x, y, x + BUTTON_WIDTH, y + BUTTON_HEIGHT, border);
        graphics.fill(x + 1, y + 1, x + BUTTON_WIDTH - 1, y + BUTTON_HEIGHT - 1, fill);
        if (available) {
            // 顶缘高光 + 底缘辉光，悬停时更亮
            graphics.fill(x + 1, y + 1, x + BUTTON_WIDTH - 1, y + 2,
                    hovered ? COLOR_ACCENT_BRIGHT : COLOR_ACCENT);
            graphics.fill(x + 1, y + BUTTON_HEIGHT - 2, x + BUTTON_WIDTH - 1, y + BUTTON_HEIGHT - 1,
                    hovered ? COLOR_ACCENT_BRIGHT : 0xFF7A2028);
        }
    }

    /** 按给定缩放绘制一段文字，(x, y) 是缩放后的屏幕左上角。 */
    private void drawScaledString(GuiGraphics graphics, String text, int x, int y, float scale, int color) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(scale, scale, 1f);
        graphics.drawString(this.font, text, 0, 0, color, false);
        graphics.pose().popPose();
    }

    /**
     * 按给定缩放绘制一段水平居中的文本，(centerX, y) 是中心与缩放后的屏幕顶端。
     * 与 {@link #drawCenteredString} 同理，偏移量取字体单位的半宽。
     */
    private void drawCenteredComponent(GuiGraphics graphics, Component text, int centerX, int y, float scale,
                                       int color) {
        graphics.pose().pushPose();
        graphics.pose().translate(centerX, y, 0);
        graphics.pose().scale(scale, scale, 1f);
        graphics.drawString(this.font, text, -this.font.width(text) / 2, 0, color, false);
        graphics.pose().popPose();
    }

    /**
     * 按给定缩放绘制一段水平居中的文字，(centerX, y) 是中心与缩放后的屏幕顶端。
     * 平移发生在缩放之前，所以偏移量要用字体单位的半宽 {@code width/2}；写成 {@code width*scale/2}
     * 会让缩放后的位移变成 {@code width*scale²/2}，文字整体偏右（按钮文字、状态面板都会因此不居中）。
     */
    private void drawCenteredString(GuiGraphics graphics, String text, int centerX, int y, float scale,
                                    int color) {
        graphics.pose().pushPose();
        graphics.pose().translate(centerX, y, 0);
        graphics.pose().scale(scale, scale, 1f);
        graphics.drawString(this.font, text, -this.font.width(text) / 2, 0, color, false);
        graphics.pose().popPose();
    }

    /**
     * 右侧状态面板：三组「标签在上、数值在下」，均 0.6 缩放、各自水平居中于 x=138。
     * 数值依次为白（已循环）/ 金（赤毒）/ 金（消耗赤毒，赤毒不足时转红）。
     */
    private void drawStatusPanel(GuiGraphics graphics) {
        String rollsLabel = Component.translatable("gui.tcc.riven_workbench.rolls.label").getString();
        drawCenteredString(graphics, rollsLabel, STATUS_CENTER_X, ROLLS_LABEL_Y, STATUS_TEXT_SCALE,
                COLOR_TEXT_DIM);
        drawCenteredString(graphics, Long.toString(this.menu.rolls()), STATUS_CENTER_X, ROLLS_VALUE_Y,
                STATUS_TEXT_SCALE, COLOR_TEXT);

        String kuvaLabel = Component.translatable("gui.tcc.kuva_total.label").getString();
        drawCenteredString(graphics, kuvaLabel, STATUS_CENTER_X, KUVA_LABEL_Y, STATUS_TEXT_SCALE,
                COLOR_TEXT_DIM);
        drawCenteredString(graphics, formatCompact(this.menu.kuvaLong()), STATUS_CENTER_X, KUVA_VALUE_Y,
                STATUS_TEXT_SCALE, COLOR_ACCENT_VALUE);

        String costLabel = Component.translatable("gui.tcc.riven_workbench.cost.label").getString();
        ItemStack costInput = this.menu.getSlot(RivenWorkbenchMenu.INPUT_SLOT).getItem();
        int shownCost = this.isFreeCost() || !costInput.is(TccItems.RIVEN.get())
                ? 0
                : this.menu.rerollCost();
        int costColor = this.menu.kuvaLong() < shownCost ? COLOR_TEXT_WARN : COLOR_ACCENT_VALUE;
        drawCenteredString(graphics, costLabel, STATUS_CENTER_X, COST_LABEL_Y, STATUS_TEXT_SCALE,
                COLOR_TEXT_DIM);
        drawCenteredString(graphics, formatCompact(shownCost), STATUS_CENTER_X, COST_VALUE_Y,
                STATUS_TEXT_SCALE, costColor);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        // 无标题：标题带与标题文字已删除，界面内容从 y=6 的转换格开始。
        // 没有已揭示裂罅（空槽或未揭秘裂罅）时显示空态提示，否则逐行绘制词条。
        RivenData data = this.menu.rivenData();
        if (data == null) {
            // 空态提示：整句按 0.8 缩放后水平居中于词条面板中心 x=55，y=54。
            String hint = Component.translatable("gui.tcc.riven_workbench.empty").getString();
            drawCenteredString(graphics, hint, HINT_CENTER_X, HINT_Y, TEXT_SCALE, COLOR_TEXT_DIM);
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
                // 整行复用 tooltip 的格式化：数值在前、属性名在后，与饰品 tooltip 同一套翻译键。
                drawCenteredComponent(graphics, RivenModifiers.formatTooltipLine(affix, shown,
                        Component.translatable("riven.affix." + affix.id())), ROW_CENTER_X, y, TEXT_SCALE,
                        color);
            }
        }
        // 单按钮文字：揭示 / 循环由输入格物品决定，0.8 缩放后水平居中于 85..112（中心 99）。
        String buttonLabel = Component.translatable(this.buttonReroll
                ? "gui.tcc.riven_workbench.reroll"
                : "gui.tcc.riven_workbench.reveal").getString();
        drawCenteredString(graphics, buttonLabel, BUTTON_CENTER_X, BUTTON_TEXT_Y, TEXT_SCALE,
                this.buttonAvailable ? COLOR_TEXT : COLOR_BUTTON_TEXT_OFF);
        // 右侧状态面板三组，任何输入状态下都显示。
        drawStatusPanel(graphics);
        // 玩家背包 3×9 首行（y=113）上方的「物品栏」标签 (8,104)。
        drawScaledString(graphics, Component.translatable("container.inventory").getString(),
                8, INVENTORY_LABEL_Y, TEXT_SCALE, COLOR_LABEL);
    }

    /**
     * 千分位缩写：{@code 999 得 999}、{@code 1234 得 1.2K}、{@code 15300000 得 15.3M}。
     * 单位只看绝对值量级（≥10^9 为 B，≥10^6 为 M，≥10^3 为 K），绝不进位：
     * {@code 999999 得 999.9K}、{@code 999999999 得 999.9M}。保留 1 位小数时向下截断，
     * 整数不带小数点（{@code 2000 得 2K}），符号始终在数字之前（{@code -1234 得 -1.2K}）。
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
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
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

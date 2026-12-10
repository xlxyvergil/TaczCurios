package com.xlxyvergil.tcc.client.renderer;

import java.util.Map;
import java.util.WeakHashMap;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.xlxyvergil.tcc.Tcc;
import com.xlxyvergil.tcc.blocks.RivenWorkbenchBlock;
import com.xlxyvergil.tcc.blocks.RivenWorkbenchBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

import org.joml.Matrix4f;

/**
 * 方块上方悬浮自旋的核心立方体 + 环绕能量卫星 + 基座能量光柱。
 *
 * <p>核心本体：两个对角顶点分别朝上、朝下，绕竖直对角轴自转，并随时间轻微上下浮动。
 * 泰辛台用淡蓝动画贴图，裂罅台用淡红动画贴图（{@code .png.mcmeta} 逐帧脉动）。</p>
 *
 * <p>环绕卫星：三颗小立方体沿倾斜轨道绕核心公转，各自反向自转，颜色与主题一致。
 * 光柱：两片交叉的半透明竖直四边形从基座托起核心，透明度随时间呼吸。所有层都用同一个
 * {@code entityTranslucent}（写深度、背面不剔除），避免加色混合闪白 / 多层 alpha 遮挡错乱。</p>
 *
 * <p>裂罅工作台转换中（{@code active}）：自转 4 倍、核心染红、卫星公转加速、光柱更亮。</p>
 *
 * <p>1.21.1 顶点写入 API：{@link VertexConsumer#addVertex} 起头，链 {@code setColor} /
 * {@code setUv} / {@code setOverlay} / {@code setLight} / {@code setNormal}，无 {@code endVertex()}；
 * 渲染包围盒由渲染器提供（{@link #getRenderBoundingBox}）。</p>
 *
 * @param <T> 该渲染器服务的方块实体类型
 */
public class SpinningCoreRenderer<T extends BlockEntity> implements BlockEntityRenderer<T> {

    public static final ResourceLocation RIVEN_CORE =
            ResourceLocation.fromNamespaceAndPath(Tcc.MODID, "textures/block/riven_workbench_core.png");
    public static final ResourceLocation TESHIN_CORE =
            ResourceLocation.fromNamespaceAndPath(Tcc.MODID, "textures/block/teshin_workbench_core.png");

    /** 核心半边长（格）。 */
    private static final float HALF = 0.1875F;
    /** 核心中心基准高度，与粒子流的 {@code CORE_CENTER_Y} 对齐。 */
    private static final float CENTER_Y = 1.10F;
    /** 上下浮动幅度（格），粒子流对准基准高度，±0.045 的浮动不会让光柱断掉。 */
    private static final float BOB_AMP = 0.045F;
    private static final float DEGREES_PER_TICK = 1.6F;
    private static final float DIAGONAL_TILT = -54.7356F;
    private static final int FULL_LIGHT = 0xF000F0;
    private static final int ALPHA = 217;

    private static final float CONVERTING_SPIN_MULTIPLIER = 4.0F;
    private static final int CONVERTING_RED = 255;
    private static final int CONVERTING_GREEN = 120;
    private static final int CONVERTING_BLUE = 108;

    /** 卫星轨道半径与半边长。 */
    private static final float ORBIT_RADIUS = 0.36F;
    private static final float SATELLITE_HALF = 0.05F;
    private static final float SATELLITE_SCALE = SATELLITE_HALF / HALF;
    /** 光柱半宽与底端高度（基座顶面之上）。 */
    private static final float PILLAR_HALF_W = 0.055F;
    private static final float PILLAR_BOTTOM = 0.56F;

    private static final float[][] CORNERS = {
            {-HALF, -HALF, -HALF}, {HALF, -HALF, -HALF}, {HALF, HALF, -HALF}, {-HALF, HALF, -HALF},
            {-HALF, -HALF, HALF}, {HALF, -HALF, HALF}, {HALF, HALF, HALF}, {-HALF, HALF, HALF}
    };
    private static final int[][] FACES = {
            {4, 5, 6, 7}, {1, 0, 3, 2}, {5, 1, 2, 6}, {0, 4, 7, 3}, {7, 6, 2, 3}, {0, 1, 5, 4}
    };
    private static final float[][] NORMALS = {
            {0, 0, 1}, {0, 0, -1}, {1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}
    };
    private static final float[][] UVS = {{0, 1}, {1, 1}, {1, 0}, {0, 0}};

    private final ResourceLocation texture;
    private final float spinDirection;
    /** 主题色（卫星 / 光柱）：裂罅红、泰辛蓝。 */
    private final boolean riven;

    private final Map<BlockEntity, SpinState> spinStates = new WeakHashMap<>();

    public SpinningCoreRenderer(BlockEntityRendererProvider.Context context, ResourceLocation texture,
                                float spinDirection) {
        this.texture = texture;
        this.spinDirection = spinDirection;
        this.riven = RIVEN_CORE.equals(texture);
    }

    /** 1.21.1 的渲染包围盒由渲染器提供：核心略高于方块顶面，放宽包裹盒避免部分视角被裁掉。 */
    @Override
    public AABB getRenderBoundingBox(T blockEntity) {
        double extra = blockEntity instanceof com.xlxyvergil.tcc.blocks.WorkbenchCoreBlockEntity ? 1.7D : 1.6D;
        return new AABB(blockEntity.getBlockPos()).inflate(0.5D).expandTowards(0.0D, extra, 0.0D);
    }

    @Override
    public void render(T blockEntity, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        Level level = blockEntity.getLevel();
        long gameTime = level == null ? 0L : level.getGameTime();
        boolean converting = isConverting(blockEntity);
        float speed = DEGREES_PER_TICK * (converting ? CONVERTING_SPIN_MULTIPLIER : 1.0F);
        float angle = this.nextAngle(blockEntity, gameTime, partialTick, speed);

        float t = gameTime + partialTick;
        float bob = (float) Math.sin(t * 0.06D) * BOB_AMP;
        float coreY = CENTER_Y + bob;

        int themeR = riven ? 255 : 120;
        int themeG = riven ? 110 : 200;
        int themeB = riven ? 90 : 255;

        // ── 能量光柱：两片交叉四边形，从基座托到核心底部，透明度呼吸 ──
        float pillarTop = coreY - HALF * 0.85F;
        int pillarAlpha = (int) (70 + 30 * Math.sin(t * 0.11D)) + (converting ? 45 : 0);
        pose.pushPose();
        pose.translate(0.5D, 0.0D, 0.5D);
        VertexConsumer pillar = buffers.getBuffer(RenderType.entityTranslucent(this.texture));
        drawPillarQuad(pose, pillar, true, pillarTop, themeR, themeG, themeB, pillarAlpha, overlay);
        drawPillarQuad(pose, pillar, false, pillarTop, themeR, themeG, themeB, pillarAlpha, overlay);
        pose.popPose();

        // ── 核心本体 ──
        pose.pushPose();
        pose.translate(0.5D, coreY, 0.5D);
        pose.mulPose(Axis.YP.rotationDegrees(angle));
        pose.mulPose(Axis.XP.rotationDegrees(DIAGONAL_TILT));
        pose.mulPose(Axis.YP.rotationDegrees(45.0F));
        if (converting) {
            renderCube(pose, buffers.getBuffer(RenderType.entityTranslucent(this.texture)),
                    1.0F, CONVERTING_RED, CONVERTING_GREEN, CONVERTING_BLUE, 235, overlay);
        } else {
            renderCube(pose, buffers.getBuffer(RenderType.entityTranslucent(this.texture)),
                    1.0F, 255, 255, 255, ALPHA, overlay);
        }
        pose.popPose();

        // ── 三颗环绕卫星：倾斜轨道公转 + 自身反向自转 ──
        float orbitSpeed = converting ? 6.0F : 3.0F;
        for (int i = 0; i < 3; i++) {
            double orbit = Math.toRadians(t * orbitSpeed * this.spinDirection + i * 120.0D);
            float sx = (float) Math.cos(orbit) * ORBIT_RADIUS;
            float sz = (float) Math.sin(orbit) * ORBIT_RADIUS;
            float sy = (float) Math.sin(t * 0.09D + i * 2.1D) * 0.10F;
            pose.pushPose();
            pose.translate(0.5D + sx, coreY + sy, 0.5D + sz);
            pose.mulPose(Axis.YP.rotationDegrees(-angle * 2.0F + i * 60.0F));
            pose.mulPose(Axis.XP.rotationDegrees(35.0F));
            renderCube(pose, buffers.getBuffer(RenderType.entityTranslucent(this.texture)),
                    SATELLITE_SCALE, themeR, themeG, themeB, 220, overlay);
            pose.popPose();
        }
    }

    /** 光柱的一片四边形：{@code alongX} 决定它在 X 方向还是 Z 方向展开（两片交叉成十字）。 */
    private static void drawPillarQuad(PoseStack pose, VertexConsumer consumer, boolean alongX,
                                       float top, int r, int g, int b, int alpha, int overlay) {
        Matrix4f matrix = pose.last().pose();
        float w = PILLAR_HALF_W;
        float y0 = PILLAR_BOTTOM;
        float[][] verts = alongX
                ? new float[][]{{-w, y0, 0}, {w, y0, 0}, {w, top, 0}, {-w, top, 0}}
                : new float[][]{{0, y0, -w}, {0, y0, w}, {0, top, w}, {0, top, -w}};
        float[] normal = alongX ? new float[]{0, 0, 1} : new float[]{1, 0, 0};
        for (int i = 0; i < 4; i++) {
            consumer.addVertex(matrix, verts[i][0], verts[i][1], verts[i][2])
                    .setColor(r, g, b, alpha)
                    .setUv(UVS[i][0], UVS[i][1])
                    .setOverlay(overlay)
                    .setLight(FULL_LIGHT)
                    .setNormal(pose.last(), normal[0], normal[1], normal[2]);
        }
    }

    private static void renderCube(PoseStack pose, VertexConsumer consumer, float scale,
                                   int red, int green, int blue, int alpha, int overlay) {
        Matrix4f matrix = pose.last().pose();
        for (int face = 0; face < FACES.length; face++) {
            float[] normal = NORMALS[face];
            for (int corner = 0; corner < 4; corner++) {
                float[] offset = CORNERS[FACES[face][corner]];
                consumer.addVertex(matrix, offset[0] * scale, offset[1] * scale, offset[2] * scale)
                        .setColor(red, green, blue, alpha)
                        .setUv(UVS[corner][0], UVS[corner][1])
                        .setOverlay(overlay)
                        .setLight(FULL_LIGHT)
                        .setNormal(pose.last(), normal[0], normal[1], normal[2]);
            }
        }
    }

    private float nextAngle(BlockEntity blockEntity, long gameTime, float partialTick, float speed) {
        SpinState state = this.spinStates.get(blockEntity);
        if (state == null) {
            state = new SpinState(gameTime, gameTime * DEGREES_PER_TICK * this.spinDirection);
            this.spinStates.put(blockEntity, state);
        }
        if (state.tick != gameTime) {
            state.angle += (gameTime - state.tick) * speed * this.spinDirection;
            state.tick = gameTime;
        }
        return state.angle + partialTick * speed * this.spinDirection;
    }

    private static boolean isConverting(BlockEntity blockEntity) {
        return blockEntity instanceof RivenWorkbenchBlockEntity
                && blockEntity.getBlockState().getValue(RivenWorkbenchBlock.ACTIVE);
    }

    private static final class SpinState {
        private long tick;
        private float angle;

        private SpinState(long tick, float angle) {
            this.tick = tick;
            this.angle = angle;
        }
    }
}
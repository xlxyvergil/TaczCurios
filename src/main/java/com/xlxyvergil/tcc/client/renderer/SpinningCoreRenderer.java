package com.xlxyvergil.tcc.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.xlxyvergil.tcc.Tcc;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import org.joml.Matrix4f;

/**
 * 方块上方悬浮自旋的核心立方体：两个对角顶点分别朝上、朝下，绕这条竖直对角轴自转。
 * 泰辛台用淡蓝贴图，裂罅台用淡红贴图。
 *
 * <p>迁移自 TaczCurios 1.20.1 的同名类
 * （{@code com.xlxyvergil.tcc.client.renderer.SpinningCoreRenderer}）。
 * 1.20.1 官方映射（mojmap）下原实现使用的顶点写入 API
 * （{@link VertexConsumer#vertex} / {@link VertexConsumer#color} / {@link VertexConsumer#uv} /
 * {@link VertexConsumer#uv2} / {@link VertexConsumer#overlayCoords} /
 * {@link VertexConsumer#normal} / {@link VertexConsumer#endVertex}）
 * 没有变化，因此几何、姿态与透明度的计算逐行照搬，只把贴图命名空间从旧模组换成 {@link Tcc#MODID}。</p>
 *
 * @param <T> 该渲染器服务的方块实体类型
 */
public class SpinningCoreRenderer<T extends BlockEntity> implements BlockEntityRenderer<T> {

    /** 裂罅工作台核心贴图（旧 SpinningCoreRenderer.java:23-24）。 */
    public static final ResourceLocation RIVEN_CORE =
            new ResourceLocation(Tcc.MODID, "textures/block/riven_workbench_core.png");
    /** 泰辛工作台核心贴图（旧 SpinningCoreRenderer.java:25-26）。 */
    public static final ResourceLocation TESHIN_CORE =
            new ResourceLocation(Tcc.MODID, "textures/block/teshin_workbench_core.png");

    /** 半边长 0.1875 格，即 6/16 的立方体（旧 SpinningCoreRenderer.java:29）。 */
    private static final float HALF = 0.1875F;
    /** 核心中心高度，与模型里原来的 core_point 位置对齐（旧 SpinningCoreRenderer.java:31）。 */
    private static final float CENTER_Y = 1.10F;
    /** 每 tick 旋转角度，一圈约 3.75 秒（旧 SpinningCoreRenderer.java:33）。 */
    private static final float DEGREES_PER_TICK = 1.6F;
    /** 让立方体一条体对角线立起来的俯仰角，54.7356 度即 atan(根号 2)（旧 SpinningCoreRenderer.java:35）。 */
    private static final float DIAGONAL_TILT = -54.7356F;
    /** 固定满亮度，核心不被方块光照压暗（旧 SpinningCoreRenderer.java:36）。 */
    private static final int FULL_LIGHT = 0xF000F0;
    /** 不透明度 217/255，略微透出背景（旧 SpinningCoreRenderer.java:37）。 */
    private static final int ALPHA = 217;

    /** 立方体 8 个顶点坐标（旧 SpinningCoreRenderer.java:39-42）。 */
    private static final float[][] CORNERS = {
            {-HALF, -HALF, -HALF}, {HALF, -HALF, -HALF}, {HALF, HALF, -HALF}, {-HALF, HALF, -HALF},
            {-HALF, -HALF, HALF}, {HALF, -HALF, HALF}, {HALF, HALF, HALF}, {-HALF, HALF, HALF}
    };

    /** 每个面的四个顶点（从面外看是逆时针），与 {@link #NORMALS} 一一对应（旧 SpinningCoreRenderer.java:45-47）。 */
    private static final int[][] FACES = {
            {4, 5, 6, 7}, {1, 0, 3, 2}, {5, 1, 2, 6}, {0, 4, 7, 3}, {7, 6, 2, 3}, {0, 1, 5, 4}
    };

    /** 六个面的法线（旧 SpinningCoreRenderer.java:49-51）。 */
    private static final float[][] NORMALS = {
            {0, 0, 1}, {0, 0, -1}, {1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}
    };

    /** 每面四个顶点的 UV（旧 SpinningCoreRenderer.java:53）。 */
    private static final float[][] UVS = {{0, 1}, {1, 1}, {1, 0}, {0, 0}};

    private final ResourceLocation texture;
    /**
     * 自转方向，1 为顺时针、-1 为反向（旧 SpinningCoreRenderer.java:56-57）。
     *
     * <p>旧注册处 {@code TccClientRenderers.java:21/23} 传入的 -1.0F / 1.0F 就是本参数，
     * 不是 y 轴偏移；y 偏移固定为 {@link #CENTER_Y}。</p>
     */
    private final float spinDirection;

    /**
     * @param context       渲染器上下文（1.20.1 的 {@code BlockEntityRendererProvider.Context}，旧实现同样接收但未使用）
     * @param texture       核心贴图，见 {@link #RIVEN_CORE} / {@link #TESHIN_CORE}
     * @param spinDirection 自转方向，1 为正、-1 为反
     */
    public SpinningCoreRenderer(BlockEntityRendererProvider.Context context, ResourceLocation texture,
                                float spinDirection) {
        this.texture = texture;
        this.spinDirection = spinDirection;
    }

    @Override
    public void render(T blockEntity, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        // 用世界游戏刻而不是实体自身的计时，所有核心同步转动（旧 SpinningCoreRenderer.java:68-69）。
        Level level = blockEntity.getLevel();
        float angle = (level == null ? 0.0F : level.getGameTime() + partialTick) * DEGREES_PER_TICK * this.spinDirection;

        pose.pushPose();
        pose.translate(0.5D, CENTER_Y, 0.5D);
        // 自转写在最外层，先转再摆姿态：立方体一条体对角线始终竖直（旧 SpinningCoreRenderer.java:73-76）。
        pose.mulPose(Axis.YP.rotationDegrees(angle));
        pose.mulPose(Axis.XP.rotationDegrees(DIAGONAL_TILT));
        pose.mulPose(Axis.YP.rotationDegrees(45.0F));

        VertexConsumer consumer = buffers.getBuffer(RenderType.entityTranslucent(this.texture));
        Matrix4f matrix = pose.last().pose();

        // 手写六个面而不是用模型：避免额外的 block model / 烘焙开销（旧 SpinningCoreRenderer.java:81-93）。
        for (int face = 0; face < FACES.length; face++) {
            float[] normal = NORMALS[face];
            for (int corner = 0; corner < 4; corner++) {
                float[] offset = CORNERS[FACES[face][corner]];
                consumer.vertex(matrix, offset[0], offset[1], offset[2])
                        .color(255, 255, 255, ALPHA)
                        .uv(UVS[corner][0], UVS[corner][1])
                        .overlayCoords(overlay)
                        .uv2(FULL_LIGHT)
                        .normal(pose.last().normal(), normal[0], normal[1], normal[2])
                        .endVertex();
            }
        }

        pose.popPose();
    }

}

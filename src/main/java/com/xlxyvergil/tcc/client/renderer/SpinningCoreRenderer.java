package com.xlxyvergil.tcc.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.xlxyvergil.tcc.TaczCurios;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.extensions.IBlockEntityRendererExtension;
import org.joml.Matrix4f;

/**
 * 方块上方悬浮自旋的核心立方体：两个对角顶点分别朝上、朝下，绕这条竖直对角轴自转。
 * 泰辛台用淡蓝贴图，裂罅台用淡红贴图。
 */
public class SpinningCoreRenderer<T extends BlockEntity> implements BlockEntityRenderer<T>,
        IBlockEntityRendererExtension<T> {

    public static final ResourceLocation RIVEN_CORE =
            ResourceLocation.fromNamespaceAndPath(TaczCurios.MODID, "textures/block/riven_workbench_core.png");
    public static final ResourceLocation TESHIN_CORE =
            ResourceLocation.fromNamespaceAndPath(TaczCurios.MODID, "textures/block/teshin_workbench_core.png");

    /** 半边长 0.1875 格，即 6/16 的立方体。 */
    private static final float HALF = 0.1875F;
    /** 核心中心高度，与模型里原来的 core_point 位置对齐。 */
    private static final float CENTER_Y = 1.10F;
    /** 每 tick 旋转角度，一圈约 3.75 秒。 */
    private static final float DEGREES_PER_TICK = 1.6F;
    /** 让立方体一条体对角线立起来的俯仰角，54.7356 度即 atan(根号 2)。 */
    private static final float DIAGONAL_TILT = -54.7356F;
    private static final int FULL_LIGHT = 0xF000F0;
    private static final int ALPHA = 217;

    private static final float[][] CORNERS = {
            {-HALF, -HALF, -HALF}, {HALF, -HALF, -HALF}, {HALF, HALF, -HALF}, {-HALF, HALF, -HALF},
            {-HALF, -HALF, HALF}, {HALF, -HALF, HALF}, {HALF, HALF, HALF}, {-HALF, HALF, HALF}
    };

    /** 每个面的四个顶点（从面外看是逆时针），与 {@link #NORMALS} 一一对应。 */
    private static final int[][] FACES = {
            {4, 5, 6, 7}, {1, 0, 3, 2}, {5, 1, 2, 6}, {0, 4, 7, 3}, {7, 6, 2, 3}, {0, 1, 5, 4}
    };

    private static final float[][] NORMALS = {
            {0, 0, 1}, {0, 0, -1}, {1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}
    };

    private static final float[][] UVS = {{0, 1}, {1, 1}, {1, 0}, {0, 0}};

    private final ResourceLocation texture;
    /** 自转方向，1 为顺时针、-1 为反向。 */
    private final float spinDirection;

    public SpinningCoreRenderer(BlockEntityRendererProvider.Context context, ResourceLocation texture,
                               float spinDirection) {
        this.texture = texture;
        this.spinDirection = spinDirection;
    }

    @Override
    public void render(T blockEntity, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        Level level = blockEntity.getLevel();
        float angle = (level == null ? 0.0F : level.getGameTime() + partialTick) * DEGREES_PER_TICK * this.spinDirection;

        pose.pushPose();
        pose.translate(0.5D, CENTER_Y, 0.5D);
        // 自转写在最外层，先转再摆姿态：立方体一条体对角线始终竖直。
        pose.mulPose(Axis.YP.rotationDegrees(angle));
        pose.mulPose(Axis.XP.rotationDegrees(DIAGONAL_TILT));
        pose.mulPose(Axis.YP.rotationDegrees(45.0F));

        VertexConsumer consumer = buffers.getBuffer(RenderType.entityTranslucent(this.texture));
        Matrix4f matrix = pose.last().pose();

        for (int face = 0; face < FACES.length; face++) {
            float[] normal = NORMALS[face];
            for (int corner = 0; corner < 4; corner++) {
                float[] offset = CORNERS[FACES[face][corner]];
                consumer.addVertex(matrix, offset[0], offset[1], offset[2])
                        .setColor(255, 255, 255, ALPHA)
                        .setUv(UVS[corner][0], UVS[corner][1])
                        .setOverlay(overlay)
                        .setLight(FULL_LIGHT)
                        .setNormal(pose.last(), normal[0], normal[1], normal[2]);
            }
        }

        pose.popPose();
    }

    /** 核心略高于方块顶面，放宽包围盒避免部分视角被裁掉。 */
    @Override
    public AABB getRenderBoundingBox(T blockEntity) {
        return new AABB(blockEntity.getBlockPos()).inflate(0.5D).expandTowards(0.0D, 1.7D, 0.0D);
    }
}

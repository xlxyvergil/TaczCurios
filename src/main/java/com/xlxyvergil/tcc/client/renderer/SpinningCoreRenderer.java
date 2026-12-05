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
 * 方块上方悬浮自旋的核心立方体：两个对角顶点分别朝上、朝下，绕这条竖直对角轴自转。
 * 泰辛台用淡蓝贴图，裂罅台用淡红贴图。
 *
 * <p>裂罅工作台（赤毒转换台）正在把材料转成赤毒时，会切换到「工作态」：
 * 自转速度变为 4 倍（用户先要 1 倍、再要 2 倍，合计 4 倍），核心染成红色。
 * RenderType 与静息态、与泰辛台完全一致（{@code entityTranslucent}，写深度，
 * 所以核心会挡住后面的方块模型），只画一层 —— 叠外壳的几种做法都翻车了
 * （加色混合会闪白、多层 alpha 会把遮挡搞没、薄壳剪影与泰辛台对不上）。</p>
 *
 * <p>迁移自 TaczCurios 1.20.1 的同名类
 * （{@code com.xlxyvergil.tcc.client.renderer.SpinningCoreRenderer}）。
 * 1.21.1 的顶点写入 API 与 1.20.1 不同：这里是
 * {@link VertexConsumer#addVertex} 起头，再链 {@code setColor} / {@code setUv} /
 * {@code setOverlay} / {@code setLight} / {@code setNormal}，没有 {@code endVertex()}。
 * 另外渲染包围盒由渲染器提供（{@link BlockEntity} 上已无该方法）。</p>
 *
 * @param <T> 该渲染器服务的方块实体类型
 */
public class SpinningCoreRenderer<T extends BlockEntity> implements BlockEntityRenderer<T> {

    /** 裂罅工作台核心贴图（旧 SpinningCoreRenderer.java:23-24）。 */
    public static final ResourceLocation RIVEN_CORE =
            ResourceLocation.fromNamespaceAndPath(Tcc.MODID, "textures/block/riven_workbench_core.png");
    /** 泰辛工作台核心贴图（旧 SpinningCoreRenderer.java:25-26）。 */
    public static final ResourceLocation TESHIN_CORE =
            ResourceLocation.fromNamespaceAndPath(Tcc.MODID, "textures/block/teshin_workbench_core.png");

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

    /**
     * 转换进行中时的自转倍率：用户先要求「速度加快一倍」，看过效果后又要求「再加快 2 倍」，
     * 合计 4 倍 —— 一圈从约 3.75 秒缩到约 0.94 秒。
     */
    private static final float CONVERTING_SPIN_MULTIPLIER = 4.0F;

    /**
     * 转换进行中时核心主体的偏红色调。
     *
     * <p><b>为什么不再套外壳</b>：加过两层 1.16/1.34 的外壳 —— 加色混合
     * （{@code RenderType.eyes}）在立方体的面转到重叠相位时把 RGB 一起顶满，会闪白；
     * 改成 1.17 的单层 alpha 外壳后，实机剪影又比泰辛台多出一圈，看着像「套了个大方框」。
     * 所以现在只画一层本体，靠顶点色染红，剪影与泰辛台完全一致。</p>
     *
     * <p><b>为什么不用 {@code entityTranslucentEmissive}</b>（实机反馈后反编译 1.20.1
     * {@code RenderType} 字节码确认，1.21.1 同构）：两者都不做背面剔除，但写掩码不一样 ——</p>
     * <ul>
     *     <li>{@code entityTranslucent} = ENTITY_TRANSLUCENT 着色器 + {@code TRANSLUCENT_TRANSPARENCY} +
     *     {@code NO_CULL} + {@code LIGHTMAP} + {@code OVERLAY}，
     *     <b>写掩码用默认的 {@code COLOR_DEPTH_WRITE}</b> ⇒ 写深度，核心会挡住后面的方块模型；</li>
     *     <li>{@code entityTranslucentEmissive} = EMISSIVE 着色器 + {@code TRANSLUCENT_TRANSPARENCY} +
     *     {@code NO_CULL} + <b>{@code COLOR_WRITE}（只写颜色、不写深度）</b> + {@code OVERLAY}，
     *     没有 {@code LIGHTMAP} 状态 ⇒ 后面的模型会直接透出来，看着像一块玻璃。</li>
     * </ul>
     * <p>亮度不是问题：顶点里已经写了 {@link #FULL_LIGHT} 的 {@code uv2}，{@code LIGHTMAP} 状态
     * 用满亮度采样，核心在哪都亮。</p>
     */
    private static final int CONVERTING_GREEN = 120;
    private static final int CONVERTING_BLUE = 108;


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
     * <p>注册处传入的 -1.0F / 1.0F 就是本参数，不是 y 轴偏移；y 偏移固定为 {@link #CENTER_Y}。</p>
     */
    private final float spinDirection;

    /**
     * 每个方块实体的自转累积角度。
     *
     * <p>不能直接用 {@code gameTime * 速度}：转换开始/结束时速度翻倍或恢复，
     * 那样角度会瞬间跳变（核心会「甩」一下）。这里按真实流逝的 tick 累积，
     * 速度变了只影响之后的增量，画面是连续的。弱引用表，方块卸载后自动回收。</p>
     */
    private final Map<BlockEntity, SpinState> spinStates = new WeakHashMap<>();

    /**
     * @param context       渲染器上下文
     * @param texture       核心贴图，见 {@link #RIVEN_CORE} / {@link #TESHIN_CORE}
     * @param spinDirection 自转方向，1 为正、-1 为反
     */
    public SpinningCoreRenderer(BlockEntityRendererProvider.Context context, ResourceLocation texture,
                                float spinDirection) {
        this.texture = texture;
        this.spinDirection = spinDirection;
    }

    /**
     * 1.21.1 的渲染包围盒由渲染器提供（{@link BlockEntity} 上已无该方法）。
     *
     * <p>与原 {@code WorkbenchCoreBlockEntity#getRenderBoundingBox} 等价：核心略高于方块顶面，
     * 放宽包裹盒避免部分视角被裁掉。</p>
     */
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

        // 用世界游戏刻而不是实体自身的计时，所有核心同步转动（旧 SpinningCoreRenderer.java:68-69）。
        float angle = this.nextAngle(blockEntity, gameTime, partialTick, speed);

        pose.pushPose();
        pose.translate(0.5D, CENTER_Y, 0.5D);
        // 自转写在最外层，先转再摆姿态：立方体一条体对角线始终竖直（旧 SpinningCoreRenderer.java:73-76）。
        pose.mulPose(Axis.YP.rotationDegrees(angle));
        pose.mulPose(Axis.XP.rotationDegrees(DIAGONAL_TILT));
        pose.mulPose(Axis.YP.rotationDegrees(45.0F));

        if (converting) {
            // 工作态：本体染红，但**必须**和静息态、和泰辛台用同一个 RenderType。
            renderCube(pose, buffers.getBuffer(RenderType.entityTranslucent(this.texture)),
                    1.0F, 255, CONVERTING_GREEN, CONVERTING_BLUE, 235, overlay);
        } else {
            renderCube(pose, buffers.getBuffer(RenderType.entityTranslucent(this.texture)),
                    1.0F, 255, 255, 255, ALPHA, overlay);
        }

        pose.popPose();
    }

    /**
     * 把立方体六个面写进指定缓冲。
     *
     * <p>手写六个面而不是用烘焙模型：避免额外的 block model 与烘焙开销
     * （旧 SpinningCoreRenderer.java:81-93）。{@code scale} 用来做外发光壳，
     * 顶点坐标按比例放大，法线不变（外壳只需要朝向大致正确）。</p>
     */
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

    /**
     * 转换进行中的自转角度。
     *
     * <p>首次访问时用 {@code gameTime * 基础速度} 对齐旧实现的相位，之后只按「实际过了多少 tick」
     * 累加，速度变化（1 倍 ↔ 2 倍）因此不会造成角度跳变。</p>
     */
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

    /**
     * 转换状态直接读方块状态的 {@code active}（由原版自动同步给客户端），
     * 而不是读方块实体里的进度数组 —— 通用机械那类机器也是这么驱动的。
     * 只有裂罅工作台（赤毒转换台）有该属性，泰辛台的核心保持原样。
     */
    private static boolean isConverting(BlockEntity blockEntity) {
        return blockEntity instanceof RivenWorkbenchBlockEntity
                && blockEntity.getBlockState().getValue(RivenWorkbenchBlock.ACTIVE);
    }

    /** 单个方块实体的自转累积状态。 */
    private static final class SpinState {
        private long tick;
        private float angle;

        private SpinState(long tick, float angle) {
            this.tick = tick;
            this.angle = angle;
        }
    }

}

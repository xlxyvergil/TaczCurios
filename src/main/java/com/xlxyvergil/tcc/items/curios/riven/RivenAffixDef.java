package com.xlxyvergil.tcc.items.curios.riven;

import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import javax.annotation.Nullable;
import java.util.Locale;

/**
 * 数据包中的词条定义（可能按武器类型区分属性名）。
 *
 * <p>一条词条描述四件事：属性名、数值形态（add / multiply_base / multiply）、
 * 方向标记 {@code sign}、有益段 / 有害段两个「幅度区间」，再加上抽中权重 {@code chance}。
 * 幅度区间只描述「离 0 有多远」，恒为非负且递增：
 * {@code buff = [弱端, 强端]}、{@code debuff = [轻端, 重端]}。
 * 具体取区间里的哪一点由生成器的「质量落点」{@code D} 决定（见 {@code RivenGenerator}），
 * 词条本身不携带任何偏向参数。
 *
 * <p>实际数值的方向完全由 {@code sign} 决定：{@code positive} 输出 {@code +幅度}，
 * {@code negative} 输出 {@code -幅度}。所以 {@code sign} 只表示方向，不表示「有益 / 有害」——
 * 后坐力词条是 {@code negative}，数值降低恰恰是玩家想要的。
 *
 * <p>{@code debuff = [0, 0]}（或 {@code max == 0}）表示该词条永不发红；
 * 两侧同时为空（{@code buff} 退化到 0 且 {@code debuff} 为 {@code [0, 0]}）的词条在读取时跳过。
 */
public final class RivenAffixDef {

    /** 属性操作是加法，tooltip 显示原始数字。 */
    public static final String COMPUTE_ADD = "add";
    /** 属性操作是乘算（基于基础值），tooltip 显示百分比。 */
    public static final String COMPUTE_MULTIPLY_BASE = "multiply_base";
    /** 属性操作是乘算（累加），tooltip 显示百分比。 */
    public static final String COMPUTE_MULTIPLY = "multiply";

    public static final String DEFAULT_COMPUTE = COMPUTE_MULTIPLY_BASE;

    /** 输出 {@code +幅度}。 */
    public static final String SIGN_POSITIVE = "positive";
    /** 输出 {@code -幅度}。 */
    public static final String SIGN_NEGATIVE = "negative";

    public static final String DEFAULT_SIGN = SIGN_POSITIVE;

    /** 缺省抽中权重。 */
    public static final double DEFAULT_CHANCE = 0.4D;

    /** 跨度小于这个值就当作这一侧不存在（幅度恒为 0）。 */
    private static final double EMPTY_SPAN = 1.0E-9D;

    private final String id;
    private final String attr;
    private final double buffMin;
    private final double buffMax;
    private final double debuffMin;
    private final double debuffMax;
    private final double chance;
    private final String compute;
    private final String sign;

    public RivenAffixDef(String id, String attr,
                         double buffMin, double buffMax,
                         double debuffMin, double debuffMax,
                         double chance,
                         String compute, String sign) {
        this.id = id;
        this.attr = attr;
        this.buffMin = Math.min(buffMin, buffMax);
        this.buffMax = Math.max(buffMin, buffMax);
        this.debuffMin = Math.min(debuffMin, debuffMax);
        this.debuffMax = Math.max(debuffMin, debuffMax);
        this.chance = chance;
        this.compute = normalizeCompute(compute);
        this.sign = normalizeSign(sign);
    }

    public static boolean isValidCompute(@Nullable String compute) {
        return COMPUTE_ADD.equals(compute)
                || COMPUTE_MULTIPLY_BASE.equals(compute)
                || COMPUTE_MULTIPLY.equals(compute);
    }

    /** 非法 / 缺省值统一回退 multiply_base；读数据包时由解析器额外 warn。 */
    public static String normalizeCompute(@Nullable String compute) {
        if (compute == null) {
            return DEFAULT_COMPUTE;
        }
        String key = compute.trim().toLowerCase(Locale.ROOT);
        return isValidCompute(key) ? key : DEFAULT_COMPUTE;
    }

    /** 属性操作由 compute 直接决定。 */
    public static AttributeModifier.Operation operationFor(@Nullable String compute) {
        return switch (normalizeCompute(compute)) {
            case COMPUTE_MULTIPLY -> AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
            case COMPUTE_MULTIPLY_BASE -> AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
            default -> AttributeModifier.Operation.ADD_VALUE;
        };
    }

    public static boolean isValidSign(@Nullable String sign) {
        return SIGN_POSITIVE.equals(sign) || SIGN_NEGATIVE.equals(sign);
    }

    /** 非法 / 缺省值统一回退 positive；读数据包时由解析器额外 warn。 */
    public static String normalizeSign(@Nullable String sign) {
        if (sign == null) {
            return DEFAULT_SIGN;
        }
        String key = sign.trim().toLowerCase(Locale.ROOT);
        return isValidSign(key) ? key : DEFAULT_SIGN;
    }

    /** 幅度区间两端都必须大于 0 且严格递增：池里不允许出现 0 值端点。 */
    public static boolean isValidBand(double min, double max) {
        return min > 0.0D && max > min;
    }

    public String id() {
        return this.id;
    }

    @Nullable
    public String attr() {
        return this.attr;
    }

    /** 有益段的弱端幅度，恒 {@code >= 0}。 */
    public double buffMin() {
        return this.buffMin;
    }

    /** 有益段的强端幅度，恒 {@code >= buffMin}。 */
    public double buffMax() {
        return this.buffMax;
    }

    /** 有害段的轻端幅度，恒 {@code >= 0}。 */
    public double debuffMin() {
        return this.debuffMin;
    }

    /** 有害段的重端幅度，恒 {@code >= debuffMin}。 */
    public double debuffMax() {
        return this.debuffMax;
    }

    public double buffSpan() {
        return this.buffMax - this.buffMin;
    }

    public double debuffSpan() {
        return this.debuffMax - this.debuffMin;
    }

    /** 只表示抽中权重，不参与数值计算；{@code <= 0} 视为禁用。 */
    public double chance() {
        return this.chance;
    }

    public String compute() {
        return this.compute;
    }

    public String sign() {
        return this.sign;
    }

    /** 数值方向是否取负。只描述方向，不表示有害。 */
    public boolean isNegativeSign() {
        return SIGN_NEGATIVE.equals(this.sign);
    }

    public AttributeModifier.Operation operation() {
        return operationFor(this.compute);
    }

    public boolean supports(RivenType type) {
        return this.attr != null && !this.attr.isEmpty();
    }

    @Nullable
    public String attrFor(RivenType type) {
        return this.attr;
    }
}

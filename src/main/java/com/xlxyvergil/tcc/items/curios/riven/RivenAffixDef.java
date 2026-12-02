package com.xlxyvergil.tcc.items.curios.riven;

import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import javax.annotation.Nullable;
import java.util.Locale;
import java.util.Map;

/**
 * 数据包中的词条定义（可能按武器类型区分属性名）。
 *
 * <p>一条词条只描述四件事：属性名、数值形态（percent / flat）、
 * 0 级的取值范围 {@code range = [负向值, 正向值]}、抽中权重 {@code weight}，
 * 再加上一个方向标记 {@code sign}。
 *
 * <p>{@code sign} 的语义只有一个：这个词条的值往哪个方向取。
 * {@code positive}（缺省）取 {@code range} 的正半边、显示 {@code +}；
 * {@code negative} 取 {@code range} 的负半边、显示 {@code −}。
 * 它不表示「有益 / 有害」—— 例如后坐力词条 {@code [-0.04, 0.00]} 是
 * {@code negative}，数值降低恰恰是玩家想要的。
 *
 * <p>数值强度完全由 {@code range} 与本次 roll 的词条布局决定，
 * 不再有 cap / negative_cap 这类第二套上限。
 */
public final class RivenAffixDef {

    /** 值是小数比例，属性操作固定 ADD_MULTIPLIED_BASE，tooltip 显示百分比。 */
    public static final String COMPUTE_PERCENT = "percent";
    /** 值是属性绝对值，属性操作固定 ADD_VALUE，tooltip 显示原始数字。 */
    public static final String COMPUTE_FLAT = "flat";

    public static final String DEFAULT_COMPUTE = COMPUTE_PERCENT;

    /** 取 {@code range} 的正半边，显示 {@code +}。 */
    public static final String SIGN_POSITIVE = "positive";
    /** 取 {@code range} 的负半边，显示 {@code −}。 */
    public static final String SIGN_NEGATIVE = "negative";

    public static final String DEFAULT_SIGN = SIGN_POSITIVE;

    private final String id;
    private final String attr;
    private final Map<RivenType, String> attrByType;
    private final double rangeMin;
    private final double rangeMax;
    private final double weight;
    private final String compute;
    private final String sign;

    public RivenAffixDef(String id, String attr, Map<RivenType, String> attrByType,
                         double rangeMin, double rangeMax, double weight,
                         String compute, String sign) {
        this.id = id;
        this.attr = attr;
        this.attrByType = attrByType;
        this.rangeMin = Math.min(rangeMin, rangeMax);
        this.rangeMax = Math.max(rangeMin, rangeMax);
        this.weight = weight;
        this.compute = normalizeCompute(compute);
        this.sign = normalizeSign(sign);
    }

    public static boolean isValidCompute(@Nullable String compute) {
        return COMPUTE_PERCENT.equals(compute) || COMPUTE_FLAT.equals(compute);
    }

    /** 非法 / 缺省值统一回退 percent；读数据包时由解析器额外 warn。 */
    public static String normalizeCompute(@Nullable String compute) {
        if (compute == null) {
            return DEFAULT_COMPUTE;
        }
        String key = compute.trim().toLowerCase(Locale.ROOT);
        return isValidCompute(key) ? key : DEFAULT_COMPUTE;
    }

    /** 属性操作由 compute 推导：percent -> 乘算百分比，flat -> 加算固定值。 */
    public static AttributeModifier.Operation operationFor(@Nullable String compute) {
        return COMPUTE_FLAT.equals(normalizeCompute(compute))
                ? AttributeModifier.Operation.ADD_VALUE
                : AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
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

    /** range 必须是两个数字，且不能整段为 0（那样的词条永远只能掷出 0）。 */
    public static boolean isValidRange(double rangeMin, double rangeMax) {
        return rangeMin != rangeMax || rangeMin != 0.0D;
    }

    public String id() {
        return this.id;
    }

    @Nullable
    public String attr() {
        return this.attr;
    }

    /** 0 级能取到的最小值（负向端点，可以等于 0）。 */
    public double rangeMin() {
        return this.rangeMin;
    }

    /** 0 级能取到的最大值（正向端点）。 */
    public double rangeMax() {
        return this.rangeMax;
    }

    /** 只表示抽中概率，不参与数值计算。 */
    public double weight() {
        return this.weight;
    }

    public String compute() {
        return this.compute;
    }

    public String sign() {
        return this.sign;
    }

    /** 是否取 {@code range} 的负半边。只描述方向，不表示有害。 */
    public boolean isNegativeSign() {
        return SIGN_NEGATIVE.equals(this.sign);
    }

    public AttributeModifier.Operation operation() {
        return operationFor(this.compute);
    }

    /**
     * 该词条能否产生「有害」数值（负向槽必须有害）。
     *
     * <p>只有 {@code positive} 词条在 {@code rangeMin < 0} 时才能取到负半边；
     * {@code negative} 词条本身始终输出负值（对玩家有益），不能用来填负向槽。
     * {@code [0, x]} 这类 {@code rangeMin == 0} 的词条同样不能。
     */
    public boolean canBeHarmful() {
        return !this.isNegativeSign() && this.rangeMin < 0.0D;
    }

    public boolean supports(RivenType type) {
        if (!this.attrByType.isEmpty()) {
            return this.attrByType.containsKey(type);
        }
        return this.attr != null && !this.attr.isEmpty();
    }

    @Nullable
    public String attrFor(RivenType type) {
        if (!this.attrByType.isEmpty()) {
            String specific = this.attrByType.get(type);
            if (specific != null) {
                return specific;
            }
        }
        return this.attr;
    }
}

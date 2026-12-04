package com.xlxyvergil.tcc.items.variants;

import com.xlxyvergil.tcclib.util.CurioSearchHelper;
import com.xlxyvergil.tcclib.util.GunTypeChecker;
import com.xlxyvergil.tcclib.variant.CurioVariantItem;
import com.xlxyvergil.tcclib.variant.VariantDefinition;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Set;

/**
 * tcc 的变体饰品基类：在 tcclib {@link CurioVariantItem} 之上把「按变体分派」补齐。
 *
 * <p>合并后一个互斥组只有一个物品（宿主），组内各变体靠 NBT {@code tcc_variant} 区分。
 * 因此凡是组内不一致的东西都不能再写在物品类上：</p>
 * <ol>
 *   <li><b>枪型限制</b>（S0 本阶段的核心）：{@code critical_delay}(ALL7) 与 {@code lethal_crit}(FIVE)
 *       这类同族不一致的情况，由 {@link TccVariantRestrictions} 按变体查表，物品类一行不写；</li>
 *   <li><b>属性声明</b>（S2 起）：{@link #declareProfileModifiers} 分派到具体变体；</li>
 *   <li><b>tooltip / 数值</b>（S2 起）：同样按 {@link #profileOf} 分派。</li>
 * </ol>
 *
 * <p>无效变体（NBT 缺失、变体 id 不在本物品名单、或数据包查不到定义）一律按「不声明属性、不跑效果、
 * 不可装备」处理 —— 前两者由 {@code CurioVariantItem} 的父类逻辑保证（红名 + 提示），
 * 本类保证不会把别的物品的变体画像套到自己头上。</p>
 *
 * <p>注意：tcc 没有「档位（tier）」概念，不注册 {@code VariantDatapackSource.setDefinitionFactory}，
 * 直接使用库的 {@link VariantDefinition}。</p>
 */
public class TccVariantCurioItem extends CurioVariantItem {

    /** 本物品允许的变体 id（path 部分），在构造器里一次定死，用于挡住跨物品的 NBT 注入。 */
    private final Set<String> variantIds;

    /**
     * @param properties  物品属性（合并后所有变体共用一份，{@code stacksTo(1)}）
     * @param variantIds  该宿主包含的变体 id 名单，必须与 {@code data/tcc/curio_variants/} 里的 JSON 一致
     */
    protected TccVariantCurioItem(Item.Properties properties, String... variantIds) {
        super(properties);
        this.variantIds = Set.of(variantIds);
    }

    /** 本物品包含的变体 id 名单（只读）。 */
    public Set<String> variantIds() {
        return this.variantIds;
    }

    /**
     * 变体 id → 行为画像。默认实现：只有本物品名单内的变体才是有效变体，
     * 枪型限制由 {@link TccVariantRestrictions} 提供。S2 起可以在这里换成带数值的画像。
     *
     * @return {@code null} 表示该变体不属于本物品（或 id 未知），调用方必须当成无效变体处理
     */
    @Nullable
    protected TccVariantProfile profileFor(String variantId) {
        if (variantId == null || !this.variantIds.contains(variantId)) {
            return null;
        }
        return new TccVariantProfile(variantId, TccVariantRestrictions.restrictionOf(variantId));
    }

    /**
     * 从物品栈直接取行为画像：{@code definitionOf(stack)} 为 {@code null}（NBT 缺失 / 数据包没查到）
     * 时返回 {@code null}，调用方一律视为无效变体。
     */
    @Nullable
    public TccVariantProfile profileOf(@Nullable ItemStack stack) {
        VariantDefinition definition = definitionOf(stack);
        if (definition == null) {
            return null;
        }
        return profileFor(definition.id().getPath());
    }

    // ---------------------------------------------------------------- 枪型限制（按变体分派）

    /**
     * 无参版本对合并后的物品没有意义（同一物品的变体限制不同），一律返回 {@code null}；
     * 真正的限制走 {@link #getWeaponTypeRestriction(ItemStack)}。
     */
    @Override
    @Nullable
    public List<String> getWeaponTypeRestriction() {
        return null;
    }

    /** 按该栈的变体返回枪型限制。无效变体或未登记限制 → {@code null}（不设限）。 */
    @Override
    @Nullable
    public List<String> getWeaponTypeRestriction(ItemStack stack) {
        TccVariantProfile profile = profileOf(stack);
        return profile == null ? null : profile.weaponRestriction();
    }

    /**
     * 单手的枪型限制判定。父类只读无参 {@code getWeaponTypeRestriction()}，拿到 {@code null}
     * 就永远放行，所以这里按「该实体身上这件物品的实际变体」重新判定。
     *
     * <p>取不到已装备栈时（首次装备、被临时摘下、非饰品上下文）按旧实现的宽松口径放行，
     * 避免因为搜不到栈而完全无法装备。</p>
     */
    @Override
    public boolean matchesRestriction(LivingEntity entity) {
        ItemStack worn = findSameItemWorn(entity);
        if (worn.isEmpty()) {
            return true;
        }
        TccVariantProfile profile = profileOf(worn);
        return profile == null || matchesRestrictionTypes(entity, profile.weaponRestriction(), false);
    }

    /** 双手版本，判定口径与 {@link #matchesRestriction(LivingEntity)} 一致。 */
    @Override
    protected boolean matchesRestrictionEitherHand(LivingEntity entity) {
        ItemStack worn = findSameItemWorn(entity);
        if (worn.isEmpty()) {
            return true;
        }
        TccVariantProfile profile = profileOf(worn);
        return profile == null || matchesRestrictionTypes(entity, profile.weaponRestriction(), true);
    }

    /** 实体身上本物品的已装备栈（全部饰品栏位里第一个匹配的）。 */
    protected ItemStack findSameItemWorn(@Nullable LivingEntity entity) {
        if (entity == null) {
            return ItemStack.EMPTY;
        }
        return CurioSearchHelper.findFirstEquippedStack(entity, stack -> stack.getItem() == this);
    }

    /**
     * 限制匹配的单一实现。与 {@code BaseCurioItem#matchesRestriction} 的三种分支保持同构：
     * 空 → 放行；单元素 {@code melee} → 近战判定；等于 7 类全集 → 任意枪；否则按配置列表判定。
     */
    protected static boolean matchesRestrictionTypes(@Nullable LivingEntity entity,
                                                     @Nullable List<String> restriction,
                                                     boolean eitherHand) {
        if (entity == null || restriction == null || restriction.isEmpty()) {
            return true;
        }
        if (restriction.size() == 1 && "melee".equals(restriction.get(0))) {
            return eitherHand ? GunTypeChecker.isHoldingMeleeWeaponEitherHand(entity)
                    : GunTypeChecker.isHoldingMeleeWeapon(entity);
        }
        if (restriction.equals(GunTypeChecker.ALL_GUN_TYPES_LIST)) {
            return eitherHand ? GunTypeChecker.isHoldingValidGunTypeEitherHand(entity, GunTypeChecker.ALL_GUN_TYPES)
                    : GunTypeChecker.isHoldingAnyGun(entity);
        }
        return eitherHand ? GunTypeChecker.isHoldingConfiguredGunTypesEitherHand(entity, restriction)
                : GunTypeChecker.isHoldingConfiguredGunTypes(entity, restriction);
    }

    // ---------------------------------------------------------------- S2 分派入口

    /**
     * 父类的属性声明入口：解析变体后交给 {@link #declareProfileModifiers}。
     *
     * <p><b>这里刻意不按枪型限制早退。</b>声明走的是「先收集、再施加」两段式通道：
     * 收集模式下 {@code AttributeHelper.removeModifier} 是空操作，宿主在声明阶段无法撤销，
     * 只能「声明」或「不声明」；而 {@code BaseCurioItem#applyDeclaredEffects} 只写入本次声明到的
     * UUID，从不清理未被声明的 UUID。因此<b>「不声明」= 保留上一次的值，不是归零</b>。</p>
     *
     * <p>契约：宿主必须<b>恒声明</b>——条件（枪型限制等）不满足时通过 {@link #gated} 传入中性值
     * {@code 0.0D}，<b>禁止用早退表达条件</b>。只有「变体本身无效」才允许不声明，
     * 因为那意味着物品不可装备，没有任何历史声明需要保留或清理。</p>
     */
    @Override
    protected void declareVariantModifiers(LivingEntity entity, ItemStack stack, VariantDefinition definition) {
        TccVariantProfile profile = profileFor(definition.id().getPath());
        if (profile != null) {
            declareProfileModifiers(entity, stack, definition, profile);
        }
    }

    /**
     * S2 起在此声明该变体的属性修饰符（UUID 建议用 {@code VariantModifier.derive(...)} 派生，
     * 避免装备事件里重复叠加）。
     *
     * <p><b>实现契约（违反会产生属性残留）：</b></p>
     * <ul>
     *   <li><b>必须恒声明</b>：每次被调用都要对同一批属性、同一批 UUID 全部调用
     *       {@code AttributeHelper.applyModifier}，不允许因为条件不满足就整体早退；</li>
     *   <li>条件（枪型限制、弹匣是否已满等）不满足时，数值参数一律用 {@link #gated} 传中性值
     *       {@code 0.0D}（{@code ADDITION} 与 {@code MULTIPLY_BASE} 的不变元）；</li>
     *   <li>不要在这里调用 {@code AttributeHelper.removeModifier}：收集模式下它是空操作。</li>
     * </ul>
     *
     * <p>原因见 {@link #declareVariantModifiers}：收集通道无法撤销，「不声明」等于保留旧值。
     * 默认空实现表示该变体没有任何常驻属性，不违反契约。</p>
     */
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        // 默认不声明常驻属性：无属性效果的变体（以及未搬运的宿主）由子类按需覆写。
    }

    /**
     * 枪型限制门控：限制满足时返回 {@code value}，否则返回中性值 {@code 0.0D}。
     *
     * <p>这是全库<b>唯一</b>的中性值判定实现，宿主不得自己重写。用法：把
     * {@code AttributeHelper.applyModifier} 的数值参数整个包进本方法，
     * 例如 {@code gated(entity, profile, 基础值)}。</p>
     *
     * <p>{@code ADDITION} 与 {@code MULTIPLY_BASE} 的中性值都是 {@code 0.0D}
     * （{@code MULTIPLY_BASE} 的 0.0 表示乘数项为 0，即不变）。</p>
     *
     * @param entity  当前实体；{@code null} 由 {@link #matchesRestrictionTypes} 判定为不满足
     * @param profile 当前变体画像，提供该变体的枪型限制
     * @param value   限制满足时真正要声明的数值
     * @return 限制满足时 {@code value}，否则 {@code 0.0D}
     */
    protected static double gated(@Nullable LivingEntity entity, TccVariantProfile profile, double value) {
        return gated(entity, profile, true, value);
    }

    /**
     * 带额外条件的门控版本：{@code extraCondition && 枪型限制} 同时成立才返回 {@code value}，
     * 否则返回中性值 {@code 0.0D}。
     *
     * <p>供「除枪型外还有自己的判定」的宿主使用（例如 {@code Chamber} 的弹匣是否已满），
     * 把两个条件合并成一次判定，避免宿主各写一套中性值逻辑、也避免嵌套两次中性值判断。</p>
     */
    protected static double gated(@Nullable LivingEntity entity, TccVariantProfile profile,
                                  boolean extraCondition, double value) {
        return extraCondition && matchesRestrictionTypes(entity, profile.weaponRestriction(), false)
                ? value : 0.0D;
    }

    /** 由 (变体 id, 属性) 派生修饰符 UUID：同一组合永远同值，跨存档稳定，避免装备事件重复叠加。 */
    protected static java.util.UUID uuidFor(String variantId, net.minecraft.world.entity.ai.attributes.Attribute attribute) {
        return com.xlxyvergil.tcclib.variant.VariantModifier.derive(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                        com.xlxyvergil.tcc.Tcc.MODID, variantId),
                net.minecraftforge.registries.ForgeRegistries.ATTRIBUTES.getKey(attribute));
    }
}

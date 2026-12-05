package com.xlxyvergil.tcc.client;

import com.xlxyvergil.tcc.Tcc;
import com.xlxyvergil.tcclib.variant.VariantNbt;
import com.xlxyvergil.tcc.items.curios.riven.RivenAffix;
import com.xlxyvergil.tcc.items.curios.riven.RivenAffixDef;
import com.xlxyvergil.tcc.items.curios.riven.RivenData;
import com.xlxyvergil.tcc.items.curios.riven.RivenLayout;
import com.xlxyvergil.tcc.items.curios.riven.RivenType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 创造模式标签页里裂罅样品的<b>固定词条表</b>。
 *
 * <p>裂罅的真实词条由服务端按 {@code data/tcc/riven_pools/*.json} 抽取，词条池只挂在服务端的
 * 重载器上（{@code AddReloadListenerEvent}），客户端内存里是空表。创造页是纯客户端构建的界面，
 * 拿不到池就造不出「1 红 3 绿」的样品，样品只剩类型名、没有词条行。</p>
 *
 * <p>这里按池 JSON 的<b>前 4 条</b>把最低档（有害取 {@code debuff} 弱端、有益取 {@code buff} 弱端）
 * 硬编码下来，纯粹给创造页看个样子 —— 与工作台/战利品真实生成的词条无关，改池数据也不会同步到这里。
 * 若要严格跟随数据包，需要给客户端补一条词条池同步通道。</p>
 */
final class RivenCreativeSamples {

    /** 单条样品词条：id 决定 lang 文案，attr 决定属性名，compute 决定 tooltip 是百分比还是数字。 */
    private record Spec(String id, String attr, double value, boolean beneficial) {
    }

    private static final String MULTIPLY_BASE = RivenAffixDef.COMPUTE_MULTIPLY_BASE;

    /** 枪械通用四条（pistol / rifle / shotgun / smg / mg 池的首四条，fire_rate 取 0.02 那档）。 */
    private static final List<Spec> GUN = List.of(
            new Spec("gun_damage", "taa:bullet_gundamage", -0.042D, false),
            new Spec("crit_chance", "fusedcritical:crit_chance", 0.042D, true),
            new Spec("crit_damage", "fusedcritical:crit_damage", 0.042D, true),
            new Spec("fire_rate", "taa:rounds_per_minute", 0.02D, true));

    /** 手枪池的 fire_rate 是 0.028 那档。 */
    private static final List<Spec> PISTOL = List.of(
            new Spec("gun_damage", "taa:bullet_gundamage", -0.042D, false),
            new Spec("crit_chance", "fusedcritical:crit_chance", 0.042D, true),
            new Spec("crit_damage", "fusedcritical:crit_damage", 0.042D, true),
            new Spec("fire_rate", "taa:rounds_per_minute", 0.028D, true));

    /** 重武器池三项 0.06 起。 */
    private static final List<Spec> RPG = List.of(
            new Spec("gun_damage", "taa:bullet_gundamage", -0.06D, false),
            new Spec("crit_chance", "fusedcritical:crit_chance", 0.06D, true),
            new Spec("crit_damage", "fusedcritical:crit_damage", 0.06D, true),
            new Spec("fire_rate", "taa:rounds_per_minute", 0.02D, true));

    /** 狙击池的暴击两项 0.06 起。 */
    private static final List<Spec> SNIPER = List.of(
            new Spec("gun_damage", "taa:bullet_gundamage", -0.042D, false),
            new Spec("crit_chance", "fusedcritical:crit_chance", 0.06D, true),
            new Spec("crit_damage", "fusedcritical:crit_damage", 0.06D, true),
            new Spec("fire_rate", "taa:rounds_per_minute", 0.02D, true));

    /** 通用池只有三条原版属性，量级 0.005。 */
    private static final List<Spec> GENERAL = List.of(
            new Spec("max_health", "minecraft:max_health", -0.005D, false),
            new Spec("armor", "minecraft:armor", 0.005D, true),
            new Spec("armor_toughness", "minecraft:armor_toughness", 0.005D, true),
            new Spec("attack_damage", "minecraft:attack_damage", 0.005D, true));

    private static final Map<RivenType, List<Spec>> TABLE = Map.of(
            RivenType.PISTOL, PISTOL,
            RivenType.RIFLE, GUN,
            RivenType.SHOTGUN, GUN,
            RivenType.SMG, GUN,
            RivenType.MG, GUN,
            RivenType.SNIPER, SNIPER,
            RivenType.RPG, RPG,
            RivenType.GENERAL, GENERAL);

    private RivenCreativeSamples() {
    }

    /**
     * 给创造页的裂罅样品写入固定词条（数量、融合等级、锁定都从零开始）。
     *
     * @param stack 已经带上变体 NBT 的裂罅栈
     * @return 同一个栈；类型无法识别时原样返回
     */
    static ItemStack fill(ItemStack stack) {
        VariantNbt variant = VariantNbt.read(stack);
        if (variant == null) {
            return stack;
        }
        RivenType type = RivenData.typeOfVariant(variant.variantId());
        if (type == null) {
            return stack;
        }
        List<Spec> specs = TABLE.get(type);
        if (specs == null) {
            return stack;
        }
        List<RivenAffix> affixes = new ArrayList<>(specs.size());
        for (Spec spec : specs) {
            affixes.add(new RivenAffix(spec.id(), spec.attr(), spec.value(), spec.beneficial(), MULTIPLY_BASE));
        }
        // 池 id 就是池文件名（tcc:pistol 等），写真实值：玩家把样品拿到工作台重抽时能正常命中服务端的池。
        ResourceLocation poolId = ResourceLocation.fromNamespaceAndPath(Tcc.MODID, type.id());
        new RivenData(type, poolId, RivenLayout.of(affixes.size(), 0), affixes, 0, 0).write(stack);
        return stack;
    }
}

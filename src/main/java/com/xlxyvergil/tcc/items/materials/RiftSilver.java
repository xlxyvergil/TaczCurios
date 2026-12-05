package com.xlxyvergil.tcc.items.materials;

import java.util.List;

import com.xlxyvergil.tcclib.variant.CurioVariantItem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/**
 * 裂罅碎银：右键从 {@code tcc:rift_silver_curios} 里随机抽一件饰品。
 *
 * <p>客户端只负责挥手反馈，真正抽取与扣减都在服务端；抽不到时给一条 actionbar 提示，
 * 而不是静默返回 {@code pass}——静默会让人以为物品坏了、右键无效。</p>
 */
public class RiftSilver extends Item {
    /**
     * 抽取用的战利品表。数据包可以覆盖同名文件：覆盖成空表、或者里面写了已不存在的物品 id，
     * 都会让这里抽不到东西（写坏 id 时整张表解析失败退化为空表）。
     */
    private static final ResourceKey<LootTable> LOOT_TABLE = ResourceKey.create(
        Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath("tcc", "rift_silver_curios"));

    public RiftSilver(Properties properties) {
        super(properties
            .stacksTo(64));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("item.tcc.rift_silver.usage"));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        player.awardStat(Stats.ITEM_USED.get(this));

        // 客户端只让手臂挥一下，抽取与扣减全部交给服务端
        if (world.isClientSide || !(world instanceof ServerLevel serverLevel)) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }

        LootTable lootTable = serverLevel.getServer().reloadableRegistries().getLootTable(LOOT_TABLE);
        LootParams lootParams = new LootParams.Builder(serverLevel)
            .withParameter(LootContextParams.ORIGIN, player.position())
            .withParameter(LootContextParams.THIS_ENTITY, player)
            .create(LootContextParamSets.CHEST);
        ItemStack selectedStack = lootTable == null
            ? ItemStack.EMPTY
            : pickCurio(lootTable.getRandomItems(lootParams));

        if (selectedStack.isEmpty()) {
            // 表空了或者整表被坏 id 顶掉：明确告知，不装作什么都没发生
            player.displayClientMessage(
                Component.translatable("item.tcc.rift_silver.empty").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.sidedSuccess(stack, false);
        }

        player.getInventory().placeItemBackInInventory(selectedStack);
        // 创造模式同样扣：抽到就得给东西，但材料照扣，避免开创造无限刷饰品
        stack.shrink(1);
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    /**
     * 从战利品表产物里挑一件饰品：优先变体饰品（带 {@code tcc_variant} NBT 的那一类），
     * 其次任意非空产物；两者都没有才返回 {@link ItemStack#EMPTY}。
     */
    private static ItemStack pickCurio(List<ItemStack> loot) {
        for (ItemStack candidate : loot) {
            if (!candidate.isEmpty() && candidate.getItem() instanceof CurioVariantItem) {
                return candidate.copy();
            }
        }
        for (ItemStack candidate : loot) {
            if (!candidate.isEmpty()) {
                return candidate.copy();
            }
        }
        return ItemStack.EMPTY;
    }
}

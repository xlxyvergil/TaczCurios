package com.xlxyvergil.tcc.items.variants;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 单个变体的行为画像：变体 id + 该变体对应的枪型限制。
 *
 * <p>S0 只承载两件事：</p>
 * <ol>
 *   <li>{@code variantId}：数据包变体 id（{@code tcc:chamber_prime}）的 path 部分；</li>
 *   <li>{@code weaponRestriction}：该变体的枪型限制，{@code null} 表示不设限
 *       （仅 {@code kikaku_ichijin}）。</li>
 * </ol>
 *
 * <p>S2 落地后仍只保留这两个字段：修饰符 UUID 由 {@code TccVariantCurioItem#uuidFor} 派生，
 * 数值与 tooltip 风格由各宿主从 {@code TccConfig} / tcclib 配置读取，画像不承载；
 * 若某个宿主需要截然不同的画像结构，可以在其自身覆写
 * {@link TccVariantCurioItem#profileFor(String)} 返回自有 record。</p>
 */
public record TccVariantProfile(String variantId, @Nullable List<String> weaponRestriction) {

    /** 该变体是否不设枪型限制。 */
    public boolean unrestricted() {
        return this.weaponRestriction == null || this.weaponRestriction.isEmpty();
    }
}

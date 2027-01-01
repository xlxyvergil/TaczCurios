package com.xlxyvergil.xlcc.card;

import com.xlxyvergil.xlcc.Xlcc;
import com.xlxyvergil.xlcc.items.mods.xlcc.ArgonScope;
import com.xlxyvergil.xlcc.items.mods.xlcc.BulletSpread;
import com.xlxyvergil.xlcc.items.mods.xlcc.Chamber;
import com.xlxyvergil.xlcc.items.mods.xlcc.FragmentShot;
import com.xlxyvergil.xlcc.items.mods.xlcc.GildedMarksman;
import com.xlxyvergil.xlcc.items.mods.xlcc.GildedRifleAptitude;
import com.xlxyvergil.xlcc.items.mods.xlcc.GildedShotgunSavvy;
import com.xlxyvergil.xlcc.items.mods.xlcc.HydraulicCrosshair;
import com.xlxyvergil.xlcc.items.mods.xlcc.InfernalChamber;
import com.xlxyvergil.xlcc.items.mods.xlcc.LaserScope;
import com.xlxyvergil.xlcc.items.mods.xlcc.SharpAmmo;
import com.xlxyvergil.xlcc.items.mods.xlcc.SharpBullet;
import com.xlxyvergil.xlcc.items.mods.xlcc.SplitChamber;
import com.xlxyvergil.xlvlib.weapon.api.VariantBehavior;
import com.xlxyvergil.xlvlib.weapon.api.VariantBehaviors;
import net.minecraft.resources.ResourceLocation;

/** 按完整定义 ID 注册 XLCC 普通卡行为；旧宿主物品类不再存在，行为对象本身无状态。 */
public final class XlccCardBehaviors {

    private XlccCardBehaviors() {
    }

    public static void register() {
        VariantBehaviors.registerDefaultPrefix("xlcc/", new XlccCardBehavior());
        register(new ArgonScope(), "argon_scope", "gilded_argon_scope");
        register(new BulletSpread(), "bullet_spread", "gilded_bullet_spread", "amalgam_barrel_diffusion");
        register(new Chamber(), "chamber", "chamber_prime");
        register(new FragmentShot(), "fragment_shot");
        register(new GildedMarksman(), "gilded_marksman");
        register(new GildedRifleAptitude(), "gilded_rifle_aptitude");
        register(new GildedShotgunSavvy(), "gilded_shotgun_savvy");
        register(new HydraulicCrosshair(), "hydraulic_crosshair", "gilded_hydraulic_crosshair");
        register(new InfernalChamber(), "infernal_chamber", "gilded_infernal_chamber");
        register(new LaserScope(), "laser_scope");
        register(new SharpAmmo(), "sharp_ammo");
        register(new SharpBullet(), "sharp_bullet");
        register(new SplitChamber(), "split_chamber", "gilded_split_chamber");
    }

    private static void register(VariantBehavior behavior, String... paths) {
        for (String path : paths) {
            ResourceLocation id = Xlcc.definitionId(path);
            if (id == null) {
                throw new IllegalStateException("Invalid XLCC variant path: " + path);
            }
            VariantBehaviors.register(id, behavior);
        }
    }
}

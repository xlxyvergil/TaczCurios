package com.xlxyvergil.tcc.config;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Set;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.xlxyvergil.tcc.TaczCurios;
import com.xlxyvergil.tcc.items.BaseCurioItem;
import com.xlxyvergil.tcc.util.TccEffectGuard;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ConfigTracker;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TaczCuriosConfig {

    private static final Logger LOGGER = LogManager.getLogger();
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final Common COMMON;
    
    static {
        final Pair<Common, ForgeConfigSpec> specPair = new ForgeConfigSpec.Builder().configure(Common::new);
        COMMON_SPEC = specPair.getRight();
        COMMON = specPair.getLeft();
    }
    
    public static class Common {
        
        
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> fishFoodTags;
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> fishFoodItems;

        /** 效果表装饰器开关。 */
        public final ForgeConfigSpec.BooleanValue coreEffectMapGuard;

        public final ForgeConfigSpec.DoubleValue heavenFireJudgmentDamageBoost;
        public final ForgeConfigSpec.DoubleValue heavenFireJudgmentHealthCost;
        
        
        public final ForgeConfigSpec.DoubleValue heavenFireBurningDamageBonus;
        
        
        public final ForgeConfigSpec.DoubleValue heavenFireBleedingDamagePerLevel;
        public final ForgeConfigSpec.IntValue heavenFireBleedingMaxLevel;
        public final ForgeConfigSpec.IntValue heavenFireBleedingDuration;
        public final ForgeConfigSpec.IntValue heavenFireApocalypseDelayDuration;
        
        
        public final ForgeConfigSpec.IntValue imaginaryInfectionMaxLevel;
        public final ForgeConfigSpec.IntValue imaginaryInfectionDuration;
        
        
        public final ForgeConfigSpec.IntValue tier1ImaginaryInfectionMaxLevel;
        public final ForgeConfigSpec.IntValue tier2ImaginaryInfectionMaxLevel;
        public final ForgeConfigSpec.IntValue tier3ImaginaryInfectionMaxLevel;
        public final ForgeConfigSpec.IntValue specialImaginaryInfectionMaxLevel;
        public final ForgeConfigSpec.DoubleValue heiyuanBaihuaImaginaryDamageScale;

        
        public final ForgeConfigSpec.BooleanValue tier1CurioRemovable;
        public final ForgeConfigSpec.BooleanValue tier2CurioRemovable;
        public final ForgeConfigSpec.BooleanValue tier3CurioRemovable;
        public final ForgeConfigSpec.BooleanValue specialCurioRemovable;

        
        public final ForgeConfigSpec.DoubleValue judgementProcChance;
        public final ForgeConfigSpec.DoubleValue judgementDirectDamagePercent;
        public final ForgeConfigSpec.DoubleValue judgementCollapseProcChance;
        public final ForgeConfigSpec.DoubleValue judgementKeyCritChance;
        public final ForgeConfigSpec.DoubleValue judgementKeyCritDamage;
        /** 裁决之键：开镜蓄力达到满增伤所需时间（秒） */
        public final ForgeConfigSpec.DoubleValue judgementKeyAimTimeToMax;
        /** 裁决之键：开镜蓄力最高增伤（小数） */
        public final ForgeConfigSpec.DoubleValue judgementKeyAimMaxAmp;
        /** 裁决之键：附加魔法伤害溅射半径（格） */
        public final ForgeConfigSpec.DoubleValue judgementKeySplashRadius;

        
        public final ForgeConfigSpec.DoubleValue sevenThundersHeadshotMultiplier;
        public final ForgeConfigSpec.DoubleValue sevenThundersCritChance;
        public final ForgeConfigSpec.DoubleValue sevenThundersCritDamage;
        /** 涤罪七雷：开镜蓄力达到满增伤所需时间（秒） */
        public final ForgeConfigSpec.DoubleValue sevenThundersAimTimeToMax;
        /** 涤罪七雷：开镜蓄力最高增伤（小数） */
        public final ForgeConfigSpec.DoubleValue sevenThundersAimMaxAmp;

        
        public final ForgeConfigSpec.DoubleValue sevenThundersThunderSeenHeadshotMultiplier;
        public final ForgeConfigSpec.DoubleValue sevenThundersThunderSeenCritChance;
        public final ForgeConfigSpec.DoubleValue sevenThundersThunderSeenCritDamage;
        public final ForgeConfigSpec.DoubleValue sevenThundersThunderSeenProcChance;
        public final ForgeConfigSpec.DoubleValue sevenThundersThunderSeenExtraHpDamage;
        /** 雷鸣见：开镜蓄力达到满增伤所需时间（秒） */
        public final ForgeConfigSpec.DoubleValue sevenThundersThunderSeenAimTimeToMax;
        /** 雷鸣见：开镜蓄力最高增伤（小数） */
        public final ForgeConfigSpec.DoubleValue sevenThundersThunderSeenAimMaxAmp;
        /** 雷鸣见：附加魔法伤害溅射半径（格） */
        public final ForgeConfigSpec.DoubleValue sevenThundersThunderSeenSplashRadius;

        
        public final ForgeConfigSpec.DoubleValue heavenFireApocalypseDamageBoost;
        public final ForgeConfigSpec.DoubleValue heavenFireApocalypseExplosionRadius;
        public final ForgeConfigSpec.DoubleValue heavenFireApocalypseExplosionDamage;
        public final ForgeConfigSpec.DoubleValue heavenFireApocalypseHealthCost;
        public final ForgeConfigSpec.DoubleValue brahmaBeastsHealthCostReduction;
        public final ForgeConfigSpec.IntValue heavenFireApocalypseNearbyPlayerPotionAmplifier;
        public final ForgeConfigSpec.IntValue heavenFireApocalypseNearbyPlayerDuration;
        public final ForgeConfigSpec.DoubleValue heavenFireApocalypseNearbyPlayerRadius;
        
        
        public final ForgeConfigSpec.DoubleValue riflingDamageBoost;
        
        
        public final ForgeConfigSpec.DoubleValue splitChamberBulletCountBoost;
        
        
        public final ForgeConfigSpec.DoubleValue despicableAccelerationFireRateBoost;
        public final ForgeConfigSpec.DoubleValue despicableAccelerationDamageReduction;
        
        
        public final ForgeConfigSpec.DoubleValue mergedRiflingDamageBoost;
        public final ForgeConfigSpec.DoubleValue mergedRiflingMovementSpeedBoost;
        
        
        public final ForgeConfigSpec.DoubleValue alloyDrillArmorPenetrationBoost;
        
        
        public final ForgeConfigSpec.DoubleValue carefulHeartLauncherDamageBoost;
        public final ForgeConfigSpec.DoubleValue carefulHeartExplosionDamageBoost;
        public final ForgeConfigSpec.DoubleValue carefulHeartExplosionRadiusBoost;
        public final ForgeConfigSpec.DoubleValue carefulHeartExplosionEnabled;
        
        
        public final ForgeConfigSpec.DoubleValue blazeStormExplosionRadiusBoost;
        public final ForgeConfigSpec.DoubleValue blazeStormExplosionDamageBoost;
        public final ForgeConfigSpec.DoubleValue blazeStormExplosionEnabled;
        
        
        public final ForgeConfigSpec.DoubleValue blazeStormPrimeExplosionRadiusBoost;
        public final ForgeConfigSpec.DoubleValue blazeStormPrimeExplosionDamageBoost;
        public final ForgeConfigSpec.DoubleValue blazeStormPrimeExplosionEnabled;
        
        
        
        public final ForgeConfigSpec.DoubleValue rippingPrimeFireRateBoost;
        public final ForgeConfigSpec.DoubleValue rippingPrimePenetrationBoost;
        
        
        public final ForgeConfigSpec.DoubleValue closeCombatPrimeShotgunDamageBoost;
        
        
        public final ForgeConfigSpec.DoubleValue evilAccuracyRecoilReduction;
        public final ForgeConfigSpec.DoubleValue evilAccuracyFireRateReduction;
        
        
        public final ForgeConfigSpec.DoubleValue limitSpeedBulletSpeedBoost;
        
        
        public final ForgeConfigSpec.DoubleValue ferociousExtensionRangeBoost;
        
        
        public final ForgeConfigSpec.DoubleValue closeRangeShotDamageBoost;
        
        
        public final ForgeConfigSpec.DoubleValue heavyFirepowerDamageBoost;
        public final ForgeConfigSpec.DoubleValue heavyFirepowerAccuracyReduction;
        
        
        public final ForgeConfigSpec.DoubleValue waspStingerDamageBoost;
        
        
        public final ForgeConfigSpec.DoubleValue prophecyPactDamageBoost;
        
        
        public final ForgeConfigSpec.DoubleValue malignantSpreadDamageBoost;
        public final ForgeConfigSpec.DoubleValue malignantSpreadAccuracyReduction;
        
        
        public final ForgeConfigSpec.DoubleValue chamberSniperDamageBoost;
        
        
        public final ForgeConfigSpec.DoubleValue chamberPrimeSniperDamageBoost;
        
        
        public final ForgeConfigSpec.DoubleValue tacticalReloadSpeedBoost;
        
        
        public final ForgeConfigSpec.DoubleValue overloadedMagazineCapacityBoost;
        public final ForgeConfigSpec.DoubleValue overloadedMagazineReloadSpeedReduction;
        
        
        public final ForgeConfigSpec.DoubleValue infernalChamberBulletCountBoost;
        
        
        public final ForgeConfigSpec.DoubleValue sustainedFireReloadSpeedBoost;
        
        
        public final ForgeConfigSpec.DoubleValue infectedMagazineCapacityBoost;
        public final ForgeConfigSpec.DoubleValue infectedMagazineReloadSpeedReduction;
        
        
        public final ForgeConfigSpec.DoubleValue deadlySurgeFireRateBoost;
        public final ForgeConfigSpec.DoubleValue deadlySurgeBulletCountBoost;
        
        
        public final ForgeConfigSpec.DoubleValue bulletSpreadBulletCountBoost;
        
        
        public final ForgeConfigSpec.DoubleValue oppressionPointMeleeDamageBoost;
        
        
        public final ForgeConfigSpec.DoubleValue oppressionPointPrimeMeleeDamageBoost;
        
        
        public final ForgeConfigSpec.DoubleValue burstReloadReloadSpeedBoost;
        
        
        public final ForgeConfigSpec.DoubleValue swordWindMeleeRangeBoost;
        
        
        public final ForgeConfigSpec.DoubleValue swordWindPrimeMeleeRangeBoost;
        
        
        public final ForgeConfigSpec.DoubleValue corruptMagazineCapacityBoost;
        public final ForgeConfigSpec.DoubleValue corruptMagazineReloadSpeedReduction;
        
        
        public final ForgeConfigSpec.DoubleValue heavyCaliberTagDamageBoost;
        public final ForgeConfigSpec.DoubleValue heavyCaliberTagInaccuracyBoost;
        
        
        public final ForgeConfigSpec.DoubleValue magazineBoostReloadSpeedBoost;
        
        
        public final ForgeConfigSpec.DoubleValue redMovementTagSpeedBoost;
        
        
        public final ForgeConfigSpec.DoubleValue xioraArmorMultiplier;
        public final ForgeConfigSpec.DoubleValue xioraSpeedMultiplier;
        public final ForgeConfigSpec.IntValue xioraInvisRefreshInterval;
        public final ForgeConfigSpec.IntValue xioraInvisDuration;

        
        public final ForgeConfigSpec.DoubleValue ravenArmorMultiplier;
        public final ForgeConfigSpec.DoubleValue ravenSpeedMultiplier;
        public final ForgeConfigSpec.IntValue ravenInvisRefreshInterval;
        public final ForgeConfigSpec.IntValue ravenInvisDuration;

        
        public final ForgeConfigSpec.DoubleValue islandBoomRavenArmorMultiplier;
        public final ForgeConfigSpec.DoubleValue islandBoomRavenSpeedMultiplier;
        public final ForgeConfigSpec.IntValue islandBoomRavenInvisRefreshInterval;
        public final ForgeConfigSpec.IntValue islandBoomRavenInvisDuration;
        public final ForgeConfigSpec.IntValue islandBoomRavenRegenAmplifier;
        
        
        public final ForgeConfigSpec.DoubleValue salvationDamageReduction;
        public final ForgeConfigSpec.IntValue salvationResistanceLevel;
        
        
        public final ForgeConfigSpec.DoubleValue endlessDamageBoost;
        public final ForgeConfigSpec.DoubleValue endlessExplosionDamage;
        public final ForgeConfigSpec.DoubleValue endlessImaginaryResistanceDamagePerPoint;
        public final ForgeConfigSpec.DoubleValue endlessNearbyPlayerDamageBoost;
        public final ForgeConfigSpec.IntValue endlessNearbyPlayerPotionAmplifier;
        public final ForgeConfigSpec.IntValue endlessNearbyPlayerDuration;
        public final ForgeConfigSpec.DoubleValue endlessNearbyPlayerRadius;

        
        
        public final ForgeConfigSpec.DoubleValue soldierBasicTagDamageBoost;
        
        
        public final ForgeConfigSpec.DoubleValue soldierSpecificTagDamageBoost;
        
        
        public final ForgeConfigSpec.DoubleValue uralWolfTagHeadshotMultiplierBoost;
        
        
        public final ForgeConfigSpec.DoubleValue depletedReloadMagazineCapacityPenalty;
        public final ForgeConfigSpec.DoubleValue depletedReloadReloadSpeedBoost;
        
        
        public final ForgeConfigSpec.DoubleValue burstReloadPrimeReloadSpeedBoost;
        
        
        public final ForgeConfigSpec.DoubleValue tacticalReloadPrimeReloadSpeedBoost;
        
        
        public final ForgeConfigSpec.DoubleValue shotgunExpansionPrimeCapacityBoost;
        
        
        public final ForgeConfigSpec.DoubleValue magazineBoostPrimeCapacityBoost;
        
        
        public final ForgeConfigSpec.DoubleValue tandemMagazinePrimeCapacityBoost;
        
        
        public final ForgeConfigSpec.DoubleValue shotgunExpansionCapacityBoost;
        
        
        public final ForgeConfigSpec.DoubleValue magazineBoostCapacityBoost;
        
        
        public final ForgeConfigSpec.DoubleValue tandemMagazineCapacityBoost;
        
        
        public final ForgeConfigSpec.DoubleValue kikakuIchijinHealthMultiplier;
        public final ForgeConfigSpec.BooleanValue kikakuIchijinDestroyUnbreakableBlocks;
        public final ForgeConfigSpec.BooleanValue kikakuIchijinDestroyNormalBlocks;
        

        

        
        public final ForgeConfigSpec.IntValue griseoHurtCooldownTicks;

        
        public final ForgeConfigSpec.IntValue qianjieYichengLuck;

        
        public final ForgeConfigSpec.IntValue huishiZhijuanBaseCooldown;
        public final ForgeConfigSpec.IntValue huishiZhijuanLuckPerTick;
        public final ForgeConfigSpec.IntValue huishiZhijuanMaxCooldown;

        
        public final ForgeConfigSpec.IntValue yongjieZhijianLuck;
        public final ForgeConfigSpec.DoubleValue yongjieZhijianCritChancePerLuck;
        public final ForgeConfigSpec.DoubleValue yongjieZhijianCritDamagePerLuck;

        
        public final ForgeConfigSpec.IntValue fanxingBaseCooldown;
        public final ForgeConfigSpec.IntValue fanxingLuckPerTick;
        public final ForgeConfigSpec.IntValue fanxingMaxCooldown;
        public final ForgeConfigSpec.DoubleValue fanxingLuckPerResistance;

        
        public final ForgeConfigSpec.IntValue shijieFanyanLuck;
        public final ForgeConfigSpec.DoubleValue shijieFanyanCritChancePerLuck;
        public final ForgeConfigSpec.DoubleValue shijieFanyanCritDamagePerLuck;
        public final ForgeConfigSpec.DoubleValue shijieFanyanCollapseBaseChance;
        public final ForgeConfigSpec.DoubleValue shijieFanyanCollapsePerLuck;

        

        
        public final ForgeConfigSpec.IntValue villVAbsorptionAmount;
        public final ForgeConfigSpec.IntValue villVAbsorptionInterval;

        
        public final ForgeConfigSpec.DoubleValue xukongWancangImaginaryDamage;
        public final ForgeConfigSpec.DoubleValue xukongWancangAmmoRegenPercent;
        public final ForgeConfigSpec.DoubleValue xukongWancangHeatMax;
        public final ForgeConfigSpec.DoubleValue xukongWancangHeatCooling;

        
        public final ForgeConfigSpec.IntValue yuxiZhixiaAbsorptionAmount;
        public final ForgeConfigSpec.IntValue yuxiZhixiaAbsorptionInterval;

        
        public final ForgeConfigSpec.DoubleValue qishiZhijianImaginaryDamage;
        public final ForgeConfigSpec.DoubleValue qishiZhijianAmmoRegenPercent;
        public final ForgeConfigSpec.DoubleValue qishiZhijianHeatMax;
        public final ForgeConfigSpec.DoubleValue qishiZhijianHeatCooling;

        
        public final ForgeConfigSpec.IntValue luoxuanAbsorptionInterval;
        public final ForgeConfigSpec.IntValue luoxuanAbsorptionAmount;

        
        public final ForgeConfigSpec.DoubleValue xukongWancangYZTHImaginaryDamageScale;
        public final ForgeConfigSpec.DoubleValue xukongWancangYZTHAmmoRegenPercent;
        public final ForgeConfigSpec.IntValue xukongWancangYZTHInfectionDuration;
        public final ForgeConfigSpec.DoubleValue xukongWancangYZTHHeatMax;
        public final ForgeConfigSpec.DoubleValue xukongWancangYZTHHeatCooling;

        
        public final ForgeConfigSpec.IntValue adaptationMaxCount;

        
        public final ForgeConfigSpec.DoubleValue kalpasAdaptFactor;
        public final ForgeConfigSpec.IntValue kalpasDecaySeconds;

        
        public final ForgeConfigSpec.DoubleValue imerAttackDamageBonus;

        
        public final ForgeConfigSpec.DoubleValue huajieZhiyanAdaptFactor;
        public final ForgeConfigSpec.IntValue huajieZhiyanDecaySeconds;
        public final ForgeConfigSpec.DoubleValue huajieZhiyanHealthPerResistance;

        

        
        public final ForgeConfigSpec.DoubleValue aoMieAdaptFactor;
        public final ForgeConfigSpec.IntValue aoMieDecaySeconds;
        public final ForgeConfigSpec.DoubleValue aoMieHealthPerResistance;

        
        public final ForgeConfigSpec.DoubleValue metaMorphLifeStealPerResistance;
        public final ForgeConfigSpec.DoubleValue metaMorphImaginaryDamageScale;

        
        public final ForgeConfigSpec.DoubleValue suMaxHealthReduction;
        public final ForgeConfigSpec.DoubleValue suDamageTakenFactor;
        public final ForgeConfigSpec.IntValue suResistanceLevel;

        
        public final ForgeConfigSpec.DoubleValue wanwuXiumianOverheal;
        public final ForgeConfigSpec.DoubleValue wanwuXiumianAmmoRegenPercent;

        
        public final ForgeConfigSpec.DoubleValue juezheMaxHealthReduction;
        public final ForgeConfigSpec.DoubleValue juezheDamageTakenFactor;
        public final ForgeConfigSpec.IntValue juezheResistanceLevel;

        
        public final ForgeConfigSpec.DoubleValue tingzhiZhijianOverheal;
        public final ForgeConfigSpec.DoubleValue tingzhiZhijianAmmoBasePercent;
        public final ForgeConfigSpec.DoubleValue tingzhiZhijianAmmoResistanceScale;

        
        public final ForgeConfigSpec.DoubleValue tianhuiMaxHealthReduction;
        public final ForgeConfigSpec.DoubleValue tianhuiResistanceScale;
        public final ForgeConfigSpec.DoubleValue tianhuiMinDamageFactor;
        public final ForgeConfigSpec.IntValue tianhuiResistanceLevel;

        
        public final ForgeConfigSpec.DoubleValue yinguoZhuanlunOverheal;
        public final ForgeConfigSpec.DoubleValue yinguoZhuanlunAmmoResistanceScale;
        public final ForgeConfigSpec.DoubleValue yinguoZhuanlunImaginaryDamageScale;

        
        public final ForgeConfigSpec.DoubleValue zhenWoImaginaryResistance;
        public final ForgeConfigSpec.DoubleValue zhenWoAllAttributesPercent;
        public final ForgeConfigSpec.DoubleValue zhenWoBarrierRadius;
        public final ForgeConfigSpec.IntValue zhenWoSlownessAmplifier;
        public final ForgeConfigSpec.IntValue zhenWoSlownessDurationSeconds;
        public final ForgeConfigSpec.IntValue zhenWoBarrierDurationSeconds;
        public final ForgeConfigSpec.DoubleValue zhenWoDamageTakenFactor;
        public final ForgeConfigSpec.IntValue zhenWoResistanceLevel;
        public final ForgeConfigSpec.IntValue zhenWoAbsorptionAmount;
        public final ForgeConfigSpec.IntValue zhenWoAbsorptionInterval;

        

        

        
        public final ForgeConfigSpec.DoubleValue aponiaDebuffChance;
        public final ForgeConfigSpec.IntValue aponiaDebuffDurationSeconds;
        public final ForgeConfigSpec.IntValue aponiaDebuffCount;
        public final ForgeConfigSpec.DoubleValue shenzuiZhijianDebuffChance;
        public final ForgeConfigSpec.IntValue shenzuiZhijianDebuffDurationSeconds;
        public final ForgeConfigSpec.IntValue shenzuiZhijianDebuffCount;
        public final ForgeConfigSpec.DoubleValue jielvDebuffChance;
        public final ForgeConfigSpec.IntValue jielvDebuffDurationSeconds;
        public final ForgeConfigSpec.IntValue jielvDebuffCount;
        
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> disciplineHarmfulBuffBlacklist;

        
        public final ForgeConfigSpec.DoubleValue wangshiDeKuqiuAuraRadius;
        public final ForgeConfigSpec.IntValue wangshiDeKuqiuInfectionLevel;
        public final ForgeConfigSpec.IntValue wangshiDeKuqiuInfectionDurationSeconds;
        public final ForgeConfigSpec.DoubleValue wangshiDeKuqiuMingzhiqiAuraRadius;
        public final ForgeConfigSpec.IntValue wangshiDeKuqiuMingzhiqiInfectionLevel;
        public final ForgeConfigSpec.IntValue wangshiDeKuqiuMingzhiqiInfectionDurationSeconds;
        public final ForgeConfigSpec.DoubleValue shenenJiejieAuraRadius;
        public final ForgeConfigSpec.IntValue shenenJiejieInfectionLevel;
        public final ForgeConfigSpec.IntValue shenenJiejieInfectionDurationSeconds;

        
        public final ForgeConfigSpec.DoubleValue edenAuraRange;
        public final ForgeConfigSpec.IntValue edenIntervalSeconds;
        public final ForgeConfigSpec.IntValue edenBuffDurationSeconds;
        public final ForgeConfigSpec.IntValue edenBuffAmplifier;
        public final ForgeConfigSpec.DoubleValue edenGunDamageReduction;
        public final ForgeConfigSpec.DoubleValue cuiyaoZhiGeAuraRange;
        public final ForgeConfigSpec.IntValue cuiyaoZhiGeIntervalSeconds;
        public final ForgeConfigSpec.IntValue cuiyaoZhiGeBuffDurationSeconds;
        public final ForgeConfigSpec.IntValue cuiyaoZhiGeBuffAmplifier;
        public final ForgeConfigSpec.DoubleValue cuiyaoZhiGeGunDamageReduction;
        public final ForgeConfigSpec.DoubleValue huangjinAuraRange;
        public final ForgeConfigSpec.IntValue huangjinIntervalSeconds;
        public final ForgeConfigSpec.IntValue huangjinBuffDurationSeconds;
        public final ForgeConfigSpec.IntValue huangjinBuffAmplifier;
        public final ForgeConfigSpec.DoubleValue huangjinGunDamageReduction;
        
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> goldenBeneficialBuffBlacklist;

        
        public final ForgeConfigSpec.DoubleValue edenStarTeleportRange;
        public final ForgeConfigSpec.DoubleValue tuntianZhijianTeleportRange;
        public final ForgeConfigSpec.DoubleValue qidianChonggouTeleportRange;

        
        public final ForgeConfigSpec.DoubleValue kosmaAttackSpeedPercent;
        public final ForgeConfigSpec.DoubleValue kosmaAttackDamagePercent;
        public final ForgeConfigSpec.DoubleValue limingZhiShaoAttackSpeedPercent;
        public final ForgeConfigSpec.DoubleValue limingZhiShaoAttackDamagePercent;
        public final ForgeConfigSpec.DoubleValue limingZhiShaoCritChancePercent;
        public final ForgeConfigSpec.DoubleValue xuguangAttackSpeedPercent;
        public final ForgeConfigSpec.DoubleValue xuguangAttackDamagePercent;
        public final ForgeConfigSpec.DoubleValue xuguangCritDamagePercent;

        
        public final ForgeConfigSpec.DoubleValue dizangYuhunStripPercent;
        public final ForgeConfigSpec.DoubleValue qinshiZhijianStripPercent;

        
        public final ForgeConfigSpec.DoubleValue mebiusPerTypeBonus;
        public final ForgeConfigSpec.DoubleValue shijieZhiShePerTypeBonus;
        public final ForgeConfigSpec.DoubleValue wuxianPerTypeBonus;

        /** 梅比乌斯/噬界之蛇/无限 统一击杀类型记录上限 */
        public final ForgeConfigSpec.IntValue sheshaLineKillTypeRecordLimit;

        /** 舍沙移除目标有益 buff 的概率系数 */
        public final ForgeConfigSpec.DoubleValue sheshaBuffRemovalFactor;

        
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> attributeBonusBlacklist;

        
        public final ForgeConfigSpec.DoubleValue wangshiDeSheyingRemoveChance;
        public final ForgeConfigSpec.DoubleValue siZhiYiRemoveChance;

        /** 枪击命中溅射：往世的蛇影 球型半径（格） */
        public final ForgeConfigSpec.DoubleValue wangshiDeSheyingSplashRadius;
        /** 枪击命中溅射：往世的蛇影 溅射魔法伤害占主手枪械面板伤害的比例（小数） */
        public final ForgeConfigSpec.DoubleValue wangshiDeSheyingSplashPercent;
        /** 枪击命中溅射：死之衣 球型半径（格） */
        public final ForgeConfigSpec.DoubleValue siZhiYiSplashRadius;
        /** 枪击命中溅射：死之衣 溅射魔法伤害占主手枪械面板伤害的比例（小数） */
        public final ForgeConfigSpec.DoubleValue siZhiYiSplashPercent;
        /** 枪击命中溅射：舍沙 球型半径（格） */
        public final ForgeConfigSpec.DoubleValue sheshaSplashRadius;
        /** 枪击命中溅射：舍沙 溅射魔法伤害占主手枪械面板伤害的比例（小数） */
        public final ForgeConfigSpec.DoubleValue sheshaSplashPercent;

        
        public final ForgeConfigSpec.DoubleValue huaArmorPercent;
        public final ForgeConfigSpec.DoubleValue duchenZhiYuArmorPercent;

        
        public final ForgeConfigSpec.DoubleValue yuduchenStopChance;
        public final ForgeConfigSpec.DoubleValue yuduchenArmorImaginaryScale;
        public final ForgeConfigSpec.DoubleValue fanchenNanduStopChance;
        public final ForgeConfigSpec.DoubleValue fanchenNanduArmorImaginaryScale;
        public final ForgeConfigSpec.DoubleValue bushiShiwuArmorImaginaryScale;

        
        public final ForgeConfigSpec.DoubleValue padoPhilipisSpecialFishChance;
        public final ForgeConfigSpec.DoubleValue luejiZhiShouSpecialFishChance;
        public final ForgeConfigSpec.DoubleValue kongmengSpecialFishChance;

        
        public final ForgeConfigSpec.BooleanValue padoDoorEasterEggEnabled;
        public final ForgeConfigSpec.DoubleValue padoDoorEasterEggChance;
        public final ForgeConfigSpec.DoubleValue padoDoorEasterEggRadius;

        
        public final ForgeConfigSpec.DoubleValue wangshiDeHuanmengDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue laZhiYanDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue yeZhiTongDamageMultiplier;

        
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> curioConflicts;

        
        public final ForgeConfigSpec.DoubleValue collapsePercentPerLevel;

        public final ForgeConfigSpec.DoubleValue criticalDelayCritChanceBoost;
        public final ForgeConfigSpec.DoubleValue criticalDelayFireRateReduction;
        public final ForgeConfigSpec.DoubleValue lethalCritCritChance;
        public final ForgeConfigSpec.DoubleValue weaknessSenseCritDamage;
        public final ForgeConfigSpec.IntValue argonScopeDuration;
        public final ForgeConfigSpec.DoubleValue gildedArgonScopeHeadshotKillExtra;
        public final ForgeConfigSpec.IntValue gildedArgonScopeDuration;
        public final ForgeConfigSpec.IntValue gildedArgonScopeMaxStacks;
        public final ForgeConfigSpec.IntValue sharpBulletDuration;
        public final ForgeConfigSpec.DoubleValue gildedRifleAptitudePerHarmful;
        public final ForgeConfigSpec.DoubleValue gildedSplitChamberBulletCountBase;
        public final ForgeConfigSpec.IntValue gildedSplitChamberDuration;
        public final ForgeConfigSpec.IntValue gildedSplitChamberMaxStacks;
        public final ForgeConfigSpec.DoubleValue destructionCritDamage;
        public final ForgeConfigSpec.DoubleValue destructionPrimeCritDamage;
        public final ForgeConfigSpec.DoubleValue thunderBarrelCritChance;
        public final ForgeConfigSpec.DoubleValue thunderBarrelPrimeCritChance;
        public final ForgeConfigSpec.IntValue laserScopeDuration;
        public final ForgeConfigSpec.IntValue fragmentShotDuration;
        public final ForgeConfigSpec.DoubleValue gildedShotgunSavvyPerHarmful;
        public final ForgeConfigSpec.DoubleValue gildedInfernalChamberBulletCountBase;
        public final ForgeConfigSpec.IntValue gildedInfernalChamberDuration;
        public final ForgeConfigSpec.IntValue gildedInfernalChamberMaxStacks;
        public final ForgeConfigSpec.DoubleValue weaknessMasteryCritDamage;
        public final ForgeConfigSpec.DoubleValue weaknessMasteryPrimeCritDamage;
        public final ForgeConfigSpec.DoubleValue hollowPointCritDamage;
        public final ForgeConfigSpec.DoubleValue hollowPointPistolDamageReduction;
        public final ForgeConfigSpec.DoubleValue pistolMasteryCritChance;
        public final ForgeConfigSpec.DoubleValue pistolMasteryPrimeCritChance;
        public final ForgeConfigSpec.IntValue hydraulicCrosshairDuration;
        public final ForgeConfigSpec.DoubleValue gildedHydraulicCrosshairHeadshotKillExtra;
        public final ForgeConfigSpec.IntValue gildedHydraulicCrosshairDuration;
        public final ForgeConfigSpec.IntValue gildedHydraulicCrosshairMaxStacks;
        public final ForgeConfigSpec.IntValue sharpAmmoDuration;
        public final ForgeConfigSpec.DoubleValue gildedMarksmanPerHarmful;
        public final ForgeConfigSpec.DoubleValue gildedBulletSpreadBulletCountBase;
        public final ForgeConfigSpec.IntValue gildedBulletSpreadDuration;
        public final ForgeConfigSpec.IntValue gildedBulletSpreadMaxStacks;
        public final ForgeConfigSpec.DoubleValue steelSlashCritChance;
        public final ForgeConfigSpec.DoubleValue dismembermentCritDamage;
        public final ForgeConfigSpec.DoubleValue sacrificeOppressionMeleeDamage;
        public final ForgeConfigSpec.DoubleValue sacrificeSteelCritChance;
        public final ForgeConfigSpec.DoubleValue gildedSteelSlashCritChanceBase;
        public final ForgeConfigSpec.IntValue gildedSteelSlashDuration;
        public final ForgeConfigSpec.IntValue gildedSteelSlashMaxStacks;
        public final ForgeConfigSpec.DoubleValue conditionOverloadPerHarmful;
        public final ForgeConfigSpec.DoubleValue sacrificeSetBonus;

        public final ForgeConfigSpec.IntValue fusionEbcCommon;
        public final ForgeConfigSpec.IntValue fusionEbcUncommon;
        public final ForgeConfigSpec.IntValue fusionEbcRare;
        public final ForgeConfigSpec.IntValue fusionEbcEpic;
        public final ForgeConfigSpec.IntValue fusionEbcRift;
        public final ForgeConfigSpec.IntValue fusionMaxLevelCommon;
        public final ForgeConfigSpec.IntValue fusionMaxLevelUncommon;
        public final ForgeConfigSpec.IntValue fusionMaxLevelRare;
        public final ForgeConfigSpec.IntValue fusionMaxLevelEpic;
        public final ForgeConfigSpec.IntValue fusionMaxLevelRift;
        /** 不参与融合等级缩放的属性注册名列表（开关 / 阈值类属性）。 */
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> levelScaleAttributeBlacklist;
        public final ForgeConfigSpec.IntValue fusionVesselCapacity;

        public final ForgeConfigSpec.DoubleValue rivenNetherChance;
        public final ForgeConfigSpec.DoubleValue rivenEndChance;
        public final ForgeConfigSpec.DoubleValue rivenAncientCityChance;
        public final ForgeConfigSpec.BooleanValue rivenAncientCityIsNetherRatio;
        public final ForgeConfigSpec.DoubleValue rivenNegativeChance;

        public final ForgeConfigSpec.IntValue rivenCostBase;
        public final ForgeConfigSpec.IntValue rivenCostIncrement;
        public final ForgeConfigSpec.IntValue rivenCostMaxIncrements;
        public final ForgeConfigSpec.IntValue rivenCostCap;
        public final ForgeConfigSpec.IntValue rivenMaxLocks;

        
        public final ForgeConfigSpec.IntValue fusionVesselNetherMin;
        public final ForgeConfigSpec.IntValue fusionVesselNetherMax;
        public final ForgeConfigSpec.IntValue fusionVesselEndMin;
        public final ForgeConfigSpec.IntValue fusionVesselEndMax;

        
        public final ForgeConfigSpec.DoubleValue fusionVesselNetherChance;
        public final ForgeConfigSpec.DoubleValue fusionVesselEndChance;

        /** 泰辛工作台商店的货币物品注册名（默认 minecraft:netherite_scrap = 下界合金碎片）。 */
        public final ForgeConfigSpec.ConfigValue<String> shopCurrencyItem;

        
        public Common(ForgeConfigSpec.Builder builder) {
            builder.comment("TACZ Curios 饰品配置").push("tcc_curios");

            coreEffectMapGuard = builder
                    .comment("效果保护：效果列表的 getter 返回受控视图，禁止通过直接改表移除 tcc 效果",
                             "关闭后只剩 API 级保护（removeEffect / MobEffectEvent.Remove）")
                    .define("coreEffectMapGuard", true);

            
            builder.comment("统计为食用鱼类的判定：吃到命中「鱼类标签」或「鱼类物品列表」的食物后 tcc:fish_food_eaten +1",
                             "标签优先；未安装对应模组时该标签解析为空集，不报错，也不影响物品列表判定",
                             "默认只把标签覆盖不到的物品（各类鱼料理、贝类与头足类食材）留在物品列表里").push("fish_food_tags");
            fishFoodTags = builder
                    .comment("鱼类物品标签列表")
                    .defineList("tags", List.of(
                            "minecraft:fishes",
                            "forge:raw_fishes", "forge:cooked_fishes",
                            "crabbersdelight:raw_seafood", "crabbersdelight:cooked_seafood",
                            "crabbersdelight:raw_squid", "crabbersdelight:cooked_squid"
                    ), o -> o instanceof String);
            builder.pop();

            
            builder.comment("统计为食用鱼类的物品注册名列表（如 minecraft:cod），吃到该列表中的物品后 tcc:fish_food_eaten +1",
                             "这里只补标签覆盖不到的物品；已被 fish_food_tags 覆盖的不要再重复加",
                             "Aquaculture 的 jellyfish / box_turtle / arrau_turtle / starshell_turtle 不可食用，已从默认列表移除").push("fish_food_items");
            fishFoodItems = builder
                    .comment("鱼类物品注册名列表：Miner's Delight / Crabber's Delight 料理 / Farmer's Delight 料理 / Youkai's Feasts")
                    .defineList("items", List.of(
                            "miners_delight:squid", "miners_delight:glow_squid",
                            "miners_delight:tentacles", "miners_delight:baked_squid",
                            "miners_delight:baked_tentacles", "miners_delight:squid_sandwich",
                            "miners_delight:takoyaki", "miners_delight:tentacles_on_a_stick",
                            "miners_delight:bowl_of_stuffed_squid", "miners_delight:glow_ink_pasta",
                            "miners_delight:fish_stew_cup", "miners_delight:baked_cod_stew_cup",
                            "crabbersdelight:clam", "crabbersdelight:squid_kebab",
                            "crabbersdelight:fish_stick", "crabbersdelight:shrimp_skewer",
                            "crabbersdelight:crab_cakes", "crabbersdelight:crab_legs",
                            "crabbersdelight:clam_bake", "crabbersdelight:clam_chowder",
                            "crabbersdelight:bisque", "crabbersdelight:seafood_gumbo",
                            "crabbersdelight:surf_and_turf", "crabbersdelight:shrimp_fried_rice",
                            "crabbersdelight:stuffed_nautilus_shell",
                            "farmersdelight:fish_stew", "farmersdelight:baked_cod_stew",
                            "farmersdelight:grilled_salmon", "farmersdelight:squid_ink_pasta",
                            "farmersdelight:salmon_roll", "farmersdelight:cod_roll",
                            "youkaisfeasts:raw_lamprey", "youkaisfeasts:raw_lamprey_fillet",
                            "youkaisfeasts:roasted_lamprey", "youkaisfeasts:roasted_lamprey_fillet",
                            "youkaisfeasts:raw_tuna", "youkaisfeasts:raw_tuna_slice",
                            "youkaisfeasts:seared_tuna", "youkaisfeasts:seared_tuna_slice",
                            "youkaisfeasts:otoro", "youkaisfeasts:roe",
                            "youkaisfeasts:lamprey_skewer", "youkaisfeasts:kabayaki",
                            "youkaisfeasts:grilled_eel_over_rice", "youkaisfeasts:tuna_nigiri",
                            "youkaisfeasts:otoro_nigiri", "youkaisfeasts:tobiko_gunkan",
                            "youkaisfeasts:tuscan_salmon", "youkaisfeasts:salmon_futomaki",
                            "youkaisfeasts:salmon_futomaki_slice", "youkaisfeasts:salmon_lover_roll",
                            "youkaisfeasts:salmon_lover_roll_slice", "youkaisfeasts:tekka_maki",
                            "youkaisfeasts:tekka_maki_slice", "youkaisfeasts:california_roll",
                            "youkaisfeasts:california_roll_slice", "youkaisfeasts:rainbow_roll",
                            "youkaisfeasts:rainbow_roll_slice", "youkaisfeasts:rainbow_futomaki",
                            "youkaisfeasts:rainbow_futomaki_slice", "youkaisfeasts:volcano_roll",
                            "youkaisfeasts:volcano_roll_slice", "youkaisfeasts:roe_california_roll",
                            "youkaisfeasts:roe_california_roll_slice"
                    ), o -> o instanceof String);
            builder.pop();

            
            builder.comment("天火圣裁饰品配置").push("heaven_fire_judgment");
            heavenFireJudgmentDamageBoost = builder
                    .comment("通用枪械伤害加成 (默认: 0.5 = 50%)")
                    .defineInRange("damageBoost", 0.5, -1, 100);
            heavenFireJudgmentHealthCost = builder
                    .comment("触发时扣除的当前生命值比例 (默认: -0.3 = -30%)")
                    .defineInRange("healthCost", -0.3, -1, 1);
            builder.pop();
            
            builder.comment("天火系列神之键燃烧增伤配置（圣裁/劫灭/无烬终焉共用）").push("heaven_fire_ignite");
            heavenFireBurningDamageBonus = builder
                    .comment("攻击处于着火状态的目标时的额外伤害比例（0.5 = +50%） (默认: 0.5)")
                    .defineInRange("burningDamageBonus", 0.5, 0.0, 10.0);
            builder.pop();
            
            
            builder.comment("天火流血效果配置（两个饰品共用）").push("heaven_fire_bleeding");
            heavenFireBleedingDamagePerLevel = builder
                    .comment("每级流血效果造成的最大生命值比例伤害 (默认: -0.1 = -10% maxHP/级)")
                    .defineInRange("damagePerLevel", -0.1, -1, 0);
            heavenFireBleedingMaxLevel = builder
                    .comment("流血效果最大等级 (默认: 5)")
                    .defineInRange("maxLevel", 5, 1, 10);
            heavenFireBleedingDuration = builder
                    .comment("流血效果持续时间(秒) (默认: 5)")
                    .defineInRange("duration", 5, 1, 60);
            heavenFireApocalypseDelayDuration = builder
                    .comment("天火劫灭扣血后延迟施加流血的时长(秒) (默认: 3, 最小: 1)")
                    .defineInRange("delayDuration", 3, 1, 60);
            builder.pop();
            
            
            builder.comment("虚数侵染效果配置（纯标记，不再直接造成流血。流血由虚数崩解处理。增伤通过降低虚数抗性体现）").push("imaginary_infection");
            imaginaryInfectionMaxLevel = builder
                    .comment("虚数侵染效果最大等级上限 (默认: 99)")
                    .defineInRange("maxLevel", 99, 1, 99);
            imaginaryInfectionDuration = builder
                    .comment("虚数侵染效果持续时间(秒) (默认: 15)")
                    .defineInRange("duration", 15, 1, 300);
            builder.pop();
            

            
            builder.comment("虚数崩解配置（崩解按目标最大生命值比例每秒造成虚数伤害）").push("imaginary_collapse");
            collapsePercentPerLevel = builder
                    .comment("崩解每秒造成的最大生命值伤害比例（不随侵染等级放大；侵染增益由降低虚数抗性体现） (默认: 0.025 ≈ 2.5%/秒)")
                    .defineInRange("percentPerLevel", 0.025, 0, 1);
            builder.pop();

            
            builder.comment("按神之键阶位分级的虚数侵染上限（1阶/2阶/3阶；特殊神之键：黑渊白花、天火劫灭·无烬终焉、第零额定功率·神恩结界可到9级）").push("imaginary_infection_by_tier");
            tier1ImaginaryInfectionMaxLevel = builder
                    .comment("1阶神之键的虚数侵染上限 (默认: 2)")
                    .defineInRange("tier1MaxLevel", 2, 1, 99);
            tier2ImaginaryInfectionMaxLevel = builder
                    .comment("2阶神之键的虚数侵染上限 (默认: 4)")
                    .defineInRange("tier2MaxLevel", 4, 1, 99);
            tier3ImaginaryInfectionMaxLevel = builder
                    .comment("3阶神之键的虚数侵染上限 (默认: 6)")
                    .defineInRange("tier3MaxLevel", 6, 1, 99);
            specialImaginaryInfectionMaxLevel = builder
                    .comment("特殊神之键(黑渊白花/天火劫灭·无烬终焉/神恩结界)的虚数侵染上限 (默认: 9)")
                    .defineInRange("specialMaxLevel", 9, 1, 99);
            builder.pop();
            
            
            builder.comment("按阶位控制神之键/逐火之蛾饰品能否直接卸下（阶位由 config/tcc/key_tiers.json 决定；true = 可直接卸下且不消耗崩坏结晶，false = 维持原限制）").push("curio_removable_by_tier");
            tier1CurioRemovable = builder
                    .comment("1阶饰品是否可直接卸下 (默认: true)")
                    .define("tier1", true);
            tier2CurioRemovable = builder
                    .comment("2阶饰品是否可直接卸下 (默认: true)")
                    .define("tier2", true);
            tier3CurioRemovable = builder
                    .comment("3阶饰品是否可直接卸下 (默认: false)")
                    .define("tier3", false);
            specialCurioRemovable = builder
                    .comment("特殊饰品(黑渊白花/天火劫灭·无烬终焉/神恩结界/真我)是否可直接卸下 (默认: false)")
                    .define("special", false);
            builder.pop();
            
            
            builder.comment("黑渊白花饰品配置").push("heiyuan_baihua");
            heiyuanBaihuaImaginaryDamageScale = builder
                    .comment("附加虚数伤害系数 (默认: 1.0；最终伤害 = 攻击者总血量 × 虚数抗性/100 × 系数)")
                    .defineInRange("imaginaryDamageScale", 1.0, 0.0, 1000.0);
            builder.pop();
            
            
            builder.comment("裁决之键饰品配置").push("judgement_key");
            judgementProcChance = builder
                    .comment("爆头时触发额外伤害的几率 (默认: 0.1 = 10%)")
                    .defineInRange("procChance", 0.1, 0, 1);
            judgementDirectDamagePercent = builder
                    .comment("附加魔法伤害（范围溅射）占爆头伤害的比例 (默认: 0.3 = 30%)")
                    .defineInRange("directDamagePercent", 0.3, 0, 1);
            judgementCollapseProcChance = builder
                    .comment("爆头时触发虚数崩解效果的几率 (默认: 0.5 = 50%)")
                    .defineInRange("collapseProcChance", 0.1, 0, 1);
            judgementKeyCritChance = builder
                    .comment("暴击几率加成 (默认: 1.0 = +100%)")
                    .defineInRange("critChance", 1.0, -1, 100);
            judgementKeyCritDamage = builder
                    .comment("暴击伤害加成 (默认: 1.5 = +150%)")
                    .defineInRange("critDamage", 1.5, -1, 100);
            judgementKeyAimTimeToMax = builder
                    .comment("开镜蓄力达到满增伤所需时间（秒，默认: 5.0）")
                    .defineInRange("aimTimeToMax", 5.0, 0.0, 60.0);
            judgementKeyAimMaxAmp = builder
                    .comment("开镜蓄力最高增伤（小数，默认: 3.0 = +300%）")
                    .defineInRange("aimMaxAmp", 3.0, 0.0, 100.0);
            judgementKeySplashRadius = builder
                    .comment("爆头触发的附加魔法伤害以受击者为中心溅射的球型半径（格，默认: 20.0）")
                    .defineInRange("splashRadius", 20.0, 0.0, 64.0);
            builder.pop();

            
            builder.comment("涤罪七雷饰品配置").push("seven_thunders");
            sevenThundersHeadshotMultiplier = builder
                    .comment("爆头倍率加成 (默认: 2.0 = +200%)")
                    .defineInRange("headshotMultiplier", 2.0, -1, 100);
            sevenThundersCritChance = builder
                    .comment("暴击几率加成 (默认: 0.2 = +20%)")
                    .defineInRange("critChance", 0.2, -1, 100);
            sevenThundersCritDamage = builder
                    .comment("暴击伤害加成 (默认: 0.5 = +50%)")
                    .defineInRange("critDamage", 0.5, -1, 100);
            sevenThundersAimTimeToMax = builder
                    .comment("开镜蓄力达到满增伤所需时间（秒，默认: 8.0）")
                    .defineInRange("aimTimeToMax", 8.0, 0.0, 60.0);
            sevenThundersAimMaxAmp = builder
                    .comment("开镜蓄力最高增伤（小数，默认: 1.0 = +100%）")
                    .defineInRange("aimMaxAmp", 1.0, 0.0, 100.0);
            builder.pop();

            
            builder.comment("雷鸣见（涤罪七雷·雷见）饰品配置").push("seven_thunders_thunder_seen");
            sevenThundersThunderSeenHeadshotMultiplier = builder
                    .comment("爆头倍率加成 (默认: 2.0 = +200%)")
                    .defineInRange("headshotMultiplier", 2.0, -1, 100);
            sevenThundersThunderSeenCritChance = builder
                    .comment("暴击几率加成 (默认: 0.5 = +50%)")
                    .defineInRange("critChance", 0.5, -1, 100);
            sevenThundersThunderSeenCritDamage = builder
                    .comment("暴击伤害加成 (默认: 1.0 = +100%)")
                    .defineInRange("critDamage", 1.0, -1, 100);
            sevenThundersThunderSeenProcChance = builder
                    .comment("爆头时触发额外伤害的几率 (默认: 0.3 = 30%)")
                    .defineInRange("procChance", 0.3, 0, 1);
            sevenThundersThunderSeenExtraHpDamage = builder
                    .comment("触发时造成目标最大生命值的比例 (默认: 0.05 = 5%)")
                    .defineInRange("extraHpDamage", 0.05, 0, 1);
            sevenThundersThunderSeenAimTimeToMax = builder
                    .comment("开镜蓄力达到满增伤所需时间（秒，默认: 8.0）")
                    .defineInRange("aimTimeToMax", 8.0, 0.0, 60.0);
            sevenThundersThunderSeenAimMaxAmp = builder
                    .comment("开镜蓄力最高增伤（小数，默认: 1.5 = +150%）")
                    .defineInRange("aimMaxAmp", 1.5, 0.0, 100.0);
            sevenThundersThunderSeenSplashRadius = builder
                    .comment("爆头触发的附加魔法伤害以受击者为中心溅射的球型半径（格，默认: 10.0）")
                    .defineInRange("splashRadius", 10.0, 0.0, 64.0);
            builder.pop();
            
            
            builder.comment("天火劫灭饰品配置").push("heaven_fire_apocalypse");
            heavenFireApocalypseDamageBoost = builder
                    .comment("通用枪械伤害加成 (默认: 1.0 = 100%)")
                    .defineInRange("damageBoost", 1.0, -1, 1000);
            heavenFireApocalypseExplosionRadius = builder
                    .comment("爆炸范围加成 (默认: 1)")
                    .defineInRange("explosionRadius", 1.0, -1, 100);
            heavenFireApocalypseExplosionDamage = builder
                    .comment("爆炸伤害加成 (默认: 1.0 = 100%)")
                    .defineInRange("explosionDamage", 1.0, -1, 100);
            heavenFireApocalypseHealthCost = builder
                    .comment("触发时扣除的当前生命值比例 (默认: -1.0 = -100%)")
                    .defineInRange("healthCost", -1.0, -1, 1);
            brahmaBeastsHealthCostReduction = builder
                    .comment("装备梵天百兽时天火劫灭扣血比例的减少值 (默认: 0.6 = 从扣100%变为扣40%，即保留60%血量)")
                    .defineInRange("brahmaBeastsHealthCostReduction", 0.6, 0, 1);
            heavenFireApocalypseNearbyPlayerPotionAmplifier = builder
                    .comment("附近玩家获得的药水效果等级 (0=1级, 默认: 0)")
                    .defineInRange("nearbyPlayerPotionAmplifier", 0, 0, 999);
            heavenFireApocalypseNearbyPlayerDuration = builder
                    .comment("附近玩家获得伤害加成的持续时间(秒) (默认: 15)")
                    .defineInRange("nearbyPlayerDuration", 15, -1, 300);
            heavenFireApocalypseNearbyPlayerRadius = builder
                    .comment("影响附近玩家的范围 (默认: 32)")
                    .defineInRange("nearbyPlayerRadius", 32.0, -1, 100);
            builder.pop();
            
            
            builder.comment("膛线饰品配置").push("rifling");
            riflingDamageBoost = builder
                    .comment("特定枪械伤害加成 (0 级基础值: 0.15 = 15%)")
                    .defineInRange("damageBoost", 0.15, -1, 100);
            builder.pop();
            
            
            builder.comment("分裂膛室饰品配置").push("split_chamber");
            splitChamberBulletCountBoost = builder
                    .comment("弹头数量加成 (0 级基础值: 0.069 = 6.9%)")
                    .defineInRange("bulletCountBoost", 0.07, -1, 100);
            builder.pop();
            
            
            builder.comment("卑劣加速饰品配置").push("despicable_acceleration");
            despicableAccelerationFireRateBoost = builder
                    .comment("射击速度加成 (0 级基础值: 0.069 = 6.9%)")
                    .defineInRange("fireRateBoost", 0.07, -1, 100);
            despicableAccelerationDamageReduction = builder
                    .comment("伤害降低 (0 级基础值: -0.012 = -1.2%)")
                    .defineInRange("damageReduction", -0.01, -1, 0);
            builder.pop();
            
            
            builder.comment("并合膛线饰品配置").push("merged_rifling");
            mergedRiflingDamageBoost = builder
                    .comment("特定枪械伤害加成 (0 级基础值: 0.119 = 11.9%)")
                    .defineInRange("damageBoost", 0.12, -1, 100);
            mergedRiflingMovementSpeedBoost = builder
                    .comment("持枪移动速度加成 (0 级基础值: 0.019 = 1.9%)")
                    .defineInRange("movementSpeedBoost", 0.02, -1, 100);
            builder.pop();
            
            
            builder.comment("合金钻头饰品配置").push("alloy_drill");
            alloyDrillArmorPenetrationBoost = builder
                    .comment("护甲穿透加成 (0 级基础值: 0.154 = 15.4%)")
                    .defineInRange("armorPenetrationBoost", 0.15, -1, 100);
            builder.pop();
            
            
            builder.comment("我小心海也绝非鳝类饰品配置").push("careful_heart");
            carefulHeartLauncherDamageBoost = builder
                    .comment("重型武器伤害加成 (0 级基础值: 0.115 = 11.5%)")
                    .defineInRange("launcherDamageBoost", 0.12, -1, 100);
            carefulHeartExplosionDamageBoost = builder
                    .comment("爆炸伤害加成 (0 级基础值: 0.115 = 11.5%)")
                    .defineInRange("explosionDamageBoost", 0.12, -1, 100);
            carefulHeartExplosionRadiusBoost = builder
                    .comment("爆炸范围加成 (0 级基础值: 0.115 = 11.5%)")
                    .defineInRange("explosionRadiusBoost", 0.12, -1, 100);
            carefulHeartExplosionEnabled = builder
                    .comment("爆炸启用属性 (默认: 2.0)")
                    .defineInRange("explosionEnabled", 2.0, -1, 100);
            builder.pop();
            

            
            builder.comment("关键延迟饰品配置").push("critical_delay");
            criticalDelayCritChanceBoost = builder.comment("暴击几率加成 (0 级基础值: 0.15 = 15.4%)").defineInRange("critChanceBoost", 0.15, -1, 100);
            criticalDelayFireRateReduction = builder.comment("射速降低 (0 级基础值: -0.02 = -1.5%)").defineInRange("fireRateReduction", -0.02, -1, 0);
            builder.pop();
            
            
            builder.comment("致命一击饰品配置").push("lethal_crit");
            lethalCritCritChance = builder.comment("暴击几率加成 (0 级基础值: 0.14 = 13.6%)").defineInRange("critChance", 0.14, -1, 100);
            builder.pop();
            
            
            builder.comment("弱点感应饰品配置").push("weakness_sense");
            weaknessSenseCritDamage = builder.comment("暴击伤害加成 (0 级基础值: 0.09 = 9.2%)").defineInRange("critDamage", 0.09, -1, 100);
            builder.pop();
            
            
            builder.comment("氩晶瞄具饰品配置").push("argon_scope");
            argonScopeDuration = builder.comment("Buff持续时间(秒) (基础值: 9)").defineInRange("duration", 9, 1, 300);
            builder.pop();
            
            
            builder.comment("镀层氩晶瞄具饰品配置").push("gilded_argon_scope");
            gildedArgonScopeHeadshotKillExtra = builder.comment("爆头击杀暴击率额外加成 (基础值: 0.4)").defineInRange("headshotKillExtra", 0.4, -1, 100);
            gildedArgonScopeDuration = builder.comment("Buff持续时间(秒) (基础值: 12)").defineInRange("duration", 12, 1, 300);
            gildedArgonScopeMaxStacks = builder.comment("最大buff等级 (基础值: 60)").defineInRange("maxStacks", 60, 1, 200);
            builder.pop();
            
            
            builder.comment("尖刃弹头饰品配置").push("sharp_bullet");
            sharpBulletDuration = builder.comment("Buff持续时间(秒) (默认: 9)").defineInRange("duration", 9, 1, 300);
            builder.pop();
            
            
            builder.comment("镀层步枪才能饰品配置").push("gilded_rifle_aptitude");
            gildedRifleAptitudePerHarmful = builder.comment("每负面效果种数增伤比例 (0 级基础值: 0.03 = 3.1%)").defineInRange("perHarmful", 0.03, -1, 100);
            builder.pop();
            
            
            builder.comment("镀层分裂膛室饰品配置").push("gilded_split_chamber");
            gildedSplitChamberBulletCountBase = builder.comment("基础弹头数量加成 (0 级基础值: 0.06 = 6.2%)").defineInRange("bulletCountBase", 0.06, -1, 100);
            gildedSplitChamberDuration = builder.comment("Buff持续时间(秒) (基础值: 20)").defineInRange("duration", 20, 1, 300);
            gildedSplitChamberMaxStacks = builder.comment("最大buff等级 (基础值: 60)").defineInRange("maxStacks", 60, 1, 200);
            builder.pop();
            
            
            builder.comment("破灭饰品配置").push("destruction");
            destructionCritDamage = builder.comment("暴击伤害加成 (0 级基础值: 0.05 = 4.6%)").defineInRange("critDamage", 0.05, -1, 100);
            builder.pop();
            
            
            builder.comment("破灭Prime饰品配置").push("destruction_prime");
            destructionPrimeCritDamage = builder.comment("暴击伤害加成 (0 级基础值: 0.09 = 8.5%)").defineInRange("critDamage", 0.09, -1, 100);
            builder.pop();
            
            
            builder.comment("雷筒饰品配置").push("thunder_barrel");
            thunderBarrelCritChance = builder.comment("暴击几率加成 (0 级基础值: 0.08 = 8.2%)").defineInRange("critChance", 0.08, -1, 100);
            builder.pop();
            
            
            builder.comment("雷筒Prime饰品配置").push("thunder_barrel_prime");
            thunderBarrelPrimeCritChance = builder.comment("暴击几率加成 (0 级基础值: 0.13 = 12.7%)").defineInRange("critChance", 0.13, -1, 100);
            builder.pop();
            
            
            builder.comment("雷射瞄具饰品配置").push("laser_scope");
            laserScopeDuration = builder.comment("Buff持续时间(秒) (默认: 9)").defineInRange("duration", 9, 1, 300);
            builder.pop();
            
            
            builder.comment("破片射击饰品配置").push("fragment_shot");
            fragmentShotDuration = builder.comment("Buff持续时间(秒) (默认: 9)").defineInRange("duration", 9, 1, 300);
            builder.pop();
            
            
            builder.comment("镀层通晓霰弹枪饰品配置").push("gilded_shotgun_savvy");
            gildedShotgunSavvyPerHarmful = builder.comment("每负面效果种数增伤比例 (0 级基础值: 0.03 = 3.1%)").defineInRange("perHarmful", 0.03, -1, 100);
            builder.pop();
            
            
            builder.comment("镀层地狱弹膛饰品配置").push("gilded_infernal_chamber");
            gildedInfernalChamberBulletCountBase = builder.comment("基础弹头数量加成 (0 级基础值: 0.09 = 8.5%)").defineInRange("bulletCountBase", 0.09, -1, 100);
            gildedInfernalChamberDuration = builder.comment("Buff持续时间(秒) (基础值: 20)").defineInRange("duration", 20, 1, 300);
            gildedInfernalChamberMaxStacks = builder.comment("最大buff等级 (基础值: 60)").defineInRange("maxStacks", 60, 1, 200);
            builder.pop();
            
            
            builder.comment("弱点专精饰品配置").push("weakness_mastery");
            weaknessMasteryCritDamage = builder.comment("暴击伤害加成 (0 级基础值: 0.06 = 5.5%)").defineInRange("critDamage", 0.06, -1, 100);
            builder.pop();
            
            
            builder.comment("弱点专精Prime饰品配置").push("weakness_mastery_prime");
            weaknessMasteryPrimeCritDamage = builder.comment("暴击伤害加成 (0 级基础值: 0.09 = 8.5%)").defineInRange("critDamage", 0.09, -1, 100);
            builder.pop();
            
            
            builder.comment("空尖弹饰品配置").push("hollow_point");
            hollowPointCritDamage = builder.comment("暴击伤害加成 (0 级基础值: 0.05 = 4.6%)").defineInRange("critDamage", 0.05, -1, 100);
            hollowPointPistolDamageReduction = builder.comment("手枪伤害降低 (0 级基础值: -0.01 = -1.2%)").defineInRange("pistolDamageReduction", -0.01, -1, 0);
            builder.pop();
            
            
            builder.comment("手枪精通饰品配置").push("pistol_mastery");
            pistolMasteryCritChance = builder.comment("暴击几率加成 (0 级基础值: 0.11 = 10.9%)").defineInRange("critChance", 0.11, -1, 100);
            builder.pop();
            
            
            builder.comment("手枪精通Prime饰品配置").push("pistol_mastery_prime");
            pistolMasteryPrimeCritChance = builder.comment("暴击几率加成 (0 级基础值: 0.14 = 14.4%)").defineInRange("critChance", 0.14, -1, 100);
            builder.pop();
            
            
            builder.comment("液压准心饰品配置").push("hydraulic_crosshair");
            hydraulicCrosshairDuration = builder.comment("Buff持续时间(秒) (默认: 9)").defineInRange("duration", 9, 1, 300);
            builder.pop();
            
            
            builder.comment("镀层液压准心饰品配置").push("gilded_hydraulic_crosshair");
            gildedHydraulicCrosshairHeadshotKillExtra = builder.comment("爆头击杀暴击率额外加成 (基础值: 0.4)").defineInRange("headshotKillExtra", 0.4, -1, 100);
            gildedHydraulicCrosshairDuration = builder.comment("Buff持续时间(秒) (基础值: 12)").defineInRange("duration", 12, 1, 300);
            gildedHydraulicCrosshairMaxStacks = builder.comment("最大buff等级 (基础值: 60)").defineInRange("maxStacks", 60, 1, 200);
            builder.pop();
            
            
            builder.comment("尖锐子弹饰品配置").push("sharp_ammo");
            sharpAmmoDuration = builder.comment("Buff持续时间(秒) (默认: 9)").defineInRange("duration", 9, 1, 300);
            builder.pop();
            
            
            builder.comment("镀层准确射手饰品配置").push("gilded_marksman");
            gildedMarksmanPerHarmful = builder.comment("每负面效果种数增伤比例 (0 级基础值: 0.03 = 3.1%)").defineInRange("perHarmful", 0.03, -1, 100);
            builder.pop();
            
            
            builder.comment("镀层弹头扩散饰品配置").push("gilded_bullet_spread");
            gildedBulletSpreadBulletCountBase = builder.comment("基础弹头数量加成 (0 级基础值: 0.09 = 8.5%)").defineInRange("bulletCountBase", 0.09, -1, 100);
            gildedBulletSpreadDuration = builder.comment("Buff持续时间(秒) (基础值: 20)").defineInRange("duration", 20, 1, 300);
            gildedBulletSpreadMaxStacks = builder.comment("最大buff等级 (基础值: 48)").defineInRange("maxStacks", 48, 1, 200);
            builder.pop();
            
            
            builder.comment("斩铁饰品配置").push("steel_slash");
            steelSlashCritChance = builder.comment("暴击几率加成 (0 级基础值: 0.11 = 10.9%)").defineInRange("critChance", 0.11, -1, 100);
            builder.pop();
            
            
            builder.comment("肢解饰品配置").push("dismemberment");
            dismembermentCritDamage = builder.comment("暴击伤害加成 (0 级基础值: 0.08 = 8.2%)").defineInRange("critDamage", 0.08, -1, 100);
            builder.pop();
            
            
            builder.comment("牺牲压迫点饰品配置").push("sacrifice_oppression");
            sacrificeOppressionMeleeDamage = builder.comment("近战伤害加成 (0 级基础值: 0.09 = 8.5%)").defineInRange("meleeDamage", 0.09, -1, 100);
            builder.pop();
            
            
            builder.comment("牺牲斩铁饰品配置").push("sacrifice_steel");
            sacrificeSteelCritChance = builder.comment("暴击几率加成 (0 级基础值: 0.17 = 16.9%)").defineInRange("critChance", 0.17, -1, 100);
            builder.pop();
            
            
            builder.comment("镀层斩铁饰品配置").push("gilded_steel_slash");
            gildedSteelSlashCritChanceBase = builder.comment("基础暴击几率 (0 级基础值: 0.09 = 8.5%)").defineInRange("critChanceBase", 0.09, -1, 100);
            gildedSteelSlashDuration = builder.comment("Buff持续时间(秒) (基础值: 20)").defineInRange("duration", 20, 1, 300);
            gildedSteelSlashMaxStacks = builder.comment("最大buff等级 (基础值: 48)").defineInRange("maxStacks", 48, 1, 200);
            builder.pop();
            
            
            builder.comment("异况超量饰品配置").push("condition_overload");
            conditionOverloadPerHarmful = builder.comment("每负面效果种数增伤比例 (0 级基础值: 0.06 = 6.2%)").defineInRange("perHarmful", 0.06, -1, 100);
            builder.pop();
            
            
            builder.comment("牺牲套装组合配置").push("sacrifice_set");
            sacrificeSetBonus = builder.comment("套装加成倍率 (默认: 1.25)").defineInRange("setBonus", 1.25, -1, 100);
            builder.pop();

            
        builder.comment("烈焰风暴饰品配置").push("blaze_storm");
        blazeStormExplosionRadiusBoost = builder
                .comment("爆炸范围加成 (0 级基础值: 0.018 = 1.8%)")
                .defineInRange("explosionRadiusBoost", 0.02, -1, 100);
        blazeStormExplosionDamageBoost = builder
                .comment("爆炸伤害加成 (0 级基础值: 0.018 = 1.8%)")
                .defineInRange("explosionDamageBoost", 0.02, -1, 100);
        blazeStormExplosionEnabled = builder
                .comment("爆炸启用开关（不随融合等级缩放；属性 > 2.0 判定为开启）")
                .defineInRange("explosionEnabled", 2.0, -1, 100);
        builder.pop();
        
        
        builder.comment("烈焰风暴Prime饰品配置").push("blaze_storm_prime");
        blazeStormPrimeExplosionRadiusBoost = builder
                .comment("爆炸范围加成 (0 级基础值: 0.051 = 5.1%)")
                .defineInRange("explosionRadiusBoost", 0.05, -1, 100);
        blazeStormPrimeExplosionDamageBoost = builder
                .comment("爆炸伤害加成 (0 级基础值: 0.051 = 5.1%)")
                .defineInRange("explosionDamageBoost", 0.05, -1, 100);
        blazeStormPrimeExplosionEnabled = builder
                .comment("爆炸启用开关（不随融合等级缩放；属性 > 2.0 判定为开启）")
                .defineInRange("explosionEnabled", 2.0, -1, 100);
        builder.pop();
            
            
            builder.comment("撕裂Prime饰品配置").push("ripping_prime");
            rippingPrimeFireRateBoost = builder
                    .comment("射速加成 (0 级基础值: 0.042 = 4.2%)")
                    .defineInRange("fireRateBoost", 0.04, -1, 100);
            rippingPrimePenetrationBoost = builder
                    .comment("穿透加成 (0 级基础值: 0.169 = 16.9%)")
                    .defineInRange("penetrationBoost", 0.17, -1, 100);
            builder.pop();
            
            
            builder.comment("抵近射击Prime饰品配置").push("close_combat_prime");
            closeCombatPrimeShotgunDamageBoost = builder
                    .comment("霰弹枪伤害加成 (0 级基础值: 0.127 = 12.7%)")
                    .defineInRange("shotgunDamageBoost", 0.13, -1, 100);
            builder.pop();
            
            
            builder.comment("极恶精准饰品配置").push("evil_accuracy");
            evilAccuracyRecoilReduction = builder
                    .comment("后坐力降低 (0 级基础值: -0.069 = -6.9%)")
                    .defineInRange("recoilReduction", -0.07, -1, 1);
            evilAccuracyFireRateReduction = builder
                    .comment("射速降低 (0 级基础值: -0.028 = -2.8%)")
                    .defineInRange("fireRateReduction", -0.03, -1, 0);
            builder.pop();
            
            
            builder.comment("极限速度饰品配置").push("limit_speed");
            limitSpeedBulletSpeedBoost = builder
                    .comment("弹药速度加成 (0 级基础值: 0.055 = 5.5%)")
                    .defineInRange("bulletSpeedBoost", 0.06, -1, 100);
            builder.pop();
            
            
            builder.comment("凶恶延伸饰品配置").push("ferocious_extension");
            ferociousExtensionRangeBoost = builder
                    .comment("子弹射程加成 (0 级基础值: 0.109 = 10.9%)")
                    .defineInRange("rangeBoost", 0.11, -1, 100);
            builder.pop();
            
            
            builder.comment("抵近射击饰品配置").push("close_range_shot");
            closeRangeShotDamageBoost = builder
                    .comment("霰弹枪伤害加成 (0 级基础值: 0.082 = 8.2%)")
                    .defineInRange("damageBoost", 0.08, -1, 100);
            builder.pop();
            
            
            builder.comment("重装火力饰品配置").push("heavy_firepower");
            heavyFirepowerDamageBoost = builder
                    .comment("手枪伤害加成 (0 级基础值: 0.127 = 12.7%)")
                    .defineInRange("damageBoost", 0.13, -1, 100);
            heavyFirepowerAccuracyReduction = builder
                    .comment("扩散程度增加 (0 级基础值: +0.042 = +4.2%)")
                    .defineInRange("accuracyReduction", 0.04, -1, 1);
            builder.pop();
            
            
            builder.comment("黄蜂蜇刺饰品配置").push("wasp_stinger");
            waspStingerDamageBoost = builder
                    .comment("手枪伤害加成 (0 级基础值: 0.2 = 20%)")
                    .defineInRange("damageBoost", 0.2, -1, 100);
            builder.pop();
            
            
            builder.comment("预言契约饰品配置").push("prophecy_pact");
            prophecyPactDamageBoost = builder
                    .comment("手枪伤害加成 (0 级基础值: 0.082 = 8.2%)")
                    .defineInRange("damageBoost", 0.08, -1, 100);
            builder.pop();
            
            
            builder.comment("恶性扩散饰品配置").push("malignant_spread");
            malignantSpreadDamageBoost = builder
                    .comment("霰弹枪伤害加成 (0 级基础值: 0.127 = 12.7%)")
                    .defineInRange("damageBoost", 0.13, -1, 100);
            malignantSpreadAccuracyReduction = builder
                    .comment("扩散程度增加 (0 级基础值: +0.042 = +4.2%)")
                    .defineInRange("accuracyReduction", 0.04, -1, 1);
            builder.pop();
            
            
            builder.comment("膛室饰品配置").push("chamber");
            chamberSniperDamageBoost = builder
                    .comment("狙击枪伤害加成 (0 级基础值: 0.031 = 3.1%)")
                    .defineInRange("sniperDamageBoost", 0.03, -1, 100);
            builder.pop();
            
            
            builder.comment("膛室Prime饰品配置").push("chamber_prime");
            chamberPrimeSniperDamageBoost = builder
                    .comment("狙击枪伤害加成 (0 级基础值: 0.077 = 7.7%)")
                    .defineInRange("sniperDamageBoost", 0.08, -1, 100);
            builder.pop();
            
            
            builder.comment("战术上膛饰品配置").push("tactical_reload");
            tacticalReloadSpeedBoost = builder
                    .comment("霰弹枪装填时间加成 (0 级基础值: -0.055 = -5.5%)")
                    .defineInRange("reloadSpeedBoost", -0.06, -1, 100);
            builder.pop();
            
            
            builder.comment("过载弹匣饰品配置").push("overloaded_magazine");
            overloadedMagazineCapacityBoost = builder
                    .comment("霰弹枪弹匣容量加成 (0 级基础值: 0.046 = 4.6%)")
                    .defineInRange("capacityBoost", 0.05, -1, 100);
            overloadedMagazineReloadSpeedReduction = builder
                    .comment("装填时间增加 (0 级基础值: +0.014 = +1.4%)")
                    .defineInRange("reloadSpeedReduction", 0.01, -1, 1);
            builder.pop();
            
            
            builder.comment("地狱弹膛饰品配置").push("infernal_chamber");
            infernalChamberBulletCountBoost = builder
                    .comment("霰弹枪弹头数量加成 (0 级基础值: 0.092 = 9.2%)")
                    .defineInRange("bulletCountBoost", 0.09, -1, 100);
            builder.pop();
            
            
            builder.comment("持续火力饰品配置").push("sustained_fire");
            sustainedFireReloadSpeedBoost = builder
                    .comment("手枪装填时间加成 (0 级基础值: -0.044 = -4.4%)")
                    .defineInRange("reloadSpeedBoost", -0.04, -1, 100);
            builder.pop();
            
            
            builder.comment("感染弹匣饰品配置").push("infected_magazine");
            infectedMagazineCapacityBoost = builder
                    .comment("手枪弹匣容量加成 (0 级基础值: 0.046 = 4.6%)")
                    .defineInRange("capacityBoost", 0.05, -1, 100);
            infectedMagazineReloadSpeedReduction = builder
                    .comment("装填时间增加 (0 级基础值: +0.023 = +2.3%)")
                    .defineInRange("reloadSpeedReduction", 0.02, -1, 1);
            builder.pop();
            
            
            builder.comment("致命洪流饰品配置").push("deadly_surge");
            deadlySurgeFireRateBoost = builder
                    .comment("手枪射速加成 (0 级基础值: 0.046 = 4.6%)")
                    .defineInRange("fireRateBoost", 0.05, -1, 100);
            deadlySurgeBulletCountBoost = builder
                    .comment("弹头数量加成 (0 级基础值: 0.046 = 4.6%)")
                    .defineInRange("bulletCountBoost", 0.05, -1, 100);
            builder.pop();
            
            
            builder.comment("弹头扩散饰品配置").push("bullet_spread");
            bulletSpreadBulletCountBoost = builder
                    .comment("手枪弹头数量加成 (0 级基础值: 0.092 = 9.2%)")
                    .defineInRange("bulletCountBoost", 0.09, -1, 100);
            builder.pop();
            
            
            builder.comment("压迫点饰品配置").push("oppression_point");
            oppressionPointMeleeDamageBoost = builder
                    .comment("近战伤害加成 (0 级基础值: 0.109 = 10.9%)")
                    .defineInRange("meleeDamageBoost", 0.11, -1, 100);
            builder.pop();
            
            
            builder.comment("压迫点Prime饰品配置").push("oppression_point_prime");
            oppressionPointPrimeMeleeDamageBoost = builder
                    .comment("近战伤害加成 (0 级基础值: 0.127 = 12.7%)")
                    .defineInRange("meleeDamageBoost", 0.13, -1, 100);
            builder.pop();
            
            
            builder.comment("爆发装填饰品配置").push("burst_reload");
            burstReloadReloadSpeedBoost = builder
                    .comment("装填时间加成 (0 级基础值: -0.027 = -2.7%)")
                    .defineInRange("reloadSpeedBoost",-0.03, -1, 100);
            builder.pop();
            
            
            builder.comment("剑风饰品配置").push("sword_wind");
            swordWindMeleeRangeBoost = builder
                    .comment("近战距离加成 (0 级基础值: 0.1 = 10%)")
                    .defineInRange("meleeRangeBoost", 0.1, -1, 100);
            builder.pop();
            
            
            builder.comment("剑风Prime饰品配置").push("sword_wind_prime");
            swordWindPrimeMeleeRangeBoost = builder
                    .comment("近战距离加成 (0 级基础值: 0.231 = 23.1%)")
                    .defineInRange("meleeRangeBoost", 0.23, -1, 100);
            builder.pop();
            
            
            builder.comment("腐败弹匣饰品配置").push("corrupt_magazine");
            corruptMagazineCapacityBoost = builder
                    .comment("弹匣容量加成 (0 级基础值: +0.051 = +5.1%)")
                    .defineInRange("capacityBoost", 0.05, -1, 100);
            corruptMagazineReloadSpeedReduction = builder
                    .comment("装填时间增加 (0 级基础值: +0.025 = +2.5%)")
                    .defineInRange("reloadSpeedReduction", 0.03, -1, 1);
            builder.pop();
            
            
            builder.comment("重口径饰品配置").push("heavy_caliber_tag");
            heavyCaliberTagDamageBoost = builder
                    .comment("特定枪械伤害加成 (0 级基础值: +0.127 = +12.7%)")
                    .defineInRange("damageBoost", 0.13, -1, 100);
            heavyCaliberTagInaccuracyBoost = builder
                    .comment("扩散程度加成 (0 级基础值: +0.042 = +4.2%)")
                    .defineInRange("inaccuracyBoost", 0.04, -1, 100);
            builder.pop();
            
            
            builder.comment("红-有-三饰品配置").push("red_movement_tag");
            redMovementTagSpeedBoost = builder
                    .comment("移动速度加成 (0 级基础值: 0.136 = 13.6%)")
                    .defineInRange("speedBoost", 0.14, -1, 100);
            builder.pop();
            
            
            builder.comment("希奥拉饰品配置").push("xiora");
            xioraArmorMultiplier = builder
                    .comment("护甲乘数 (默认: -0.2 = 护甲降低20%)")
                    .defineInRange("armorMultiplier", -0.2, -1, 100);
            xioraSpeedMultiplier = builder
                    .comment("移速乘数 (默认: 0.5 = +50%)")
                    .defineInRange("speedMultiplier", 0.5, -1, 100);
            xioraInvisRefreshInterval = builder
                    .comment("气息遮蔽刷新间隔 (tick, 默认: 580 = 29秒)")
                    .defineInRange("invisRefreshInterval", 580, 20, 72000);
            xioraInvisDuration = builder
                    .comment("气息遮蔽持续时间 (tick, 默认: 600 = 30秒)")
                    .defineInRange("invisDuration", 600, 20, 72000);
            builder.pop();

            
            builder.comment("夜袭渡鸦饰品配置").push("raven");
            ravenArmorMultiplier = builder
                    .comment("护甲乘数 (默认: -0.4 = 护甲降低40%)")
                    .defineInRange("armorMultiplier", -0.4, -1, 100);
            ravenSpeedMultiplier = builder
                    .comment("移速乘数 (默认: 1.0 = +100%)")
                    .defineInRange("speedMultiplier", 1.0, -1, 100);
            ravenInvisRefreshInterval = builder
                    .comment("气息遮蔽刷新间隔 (tick, 默认: 480 = 24秒)")
                    .defineInRange("invisRefreshInterval", 480, 1, 12000);
            ravenInvisDuration = builder
                    .comment("气息遮蔽持续时间 (tick, 默认: 600 = 30秒)")
                    .defineInRange("invisDuration", 600, 1, 12000);
            builder.pop();

            
            builder.comment("岛爆渡鸦饰品配置").push("island_boom_raven");
            islandBoomRavenArmorMultiplier = builder
                    .comment("护甲乘数 (默认: -0.4 = 护甲降低40%)")
                    .defineInRange("armorMultiplier", -0.4, -1, 100);
            islandBoomRavenSpeedMultiplier = builder
                    .comment("移速乘数 (默认: 1.0 = +100%)")
                    .defineInRange("speedMultiplier", 1.0, -1, 100);
            islandBoomRavenInvisRefreshInterval = builder
                    .comment("气息遮蔽刷新间隔 (tick, 默认: 380 = 19秒)")
                    .defineInRange("invisRefreshInterval", 380, 1, 12000);
            islandBoomRavenInvisDuration = builder
                    .comment("气息遮蔽持续时间 (tick, 默认: 600 = 30秒)")
                    .defineInRange("invisDuration", 600, 1, 12000);
            islandBoomRavenRegenAmplifier = builder
                    .comment("生命恢复等级 (默认: 1 = 再生 II；佩戴即生效，每 200 tick = 10 秒刷新一次，时长 2400 tick = 2 分钟)")
                    .defineInRange("regenAmplifier", 1, 0, 10);
            builder.pop();
            
            
            builder.comment("夏日沙滩饰品配置").push("summer_beach");
            builder.pop();
            
            
            builder.comment("救世饰品配置").push("salvation");
            salvationDamageReduction = builder
                    .comment("救世伤害减免比例 (默认: 0.5 = 减免50%)")
                    .defineInRange("damageReduction", 0.5, 0, 1);
            salvationResistanceLevel = builder
                    .comment("救世抗性提升等级 (默认: 2 = 抗性III)")
                    .defineInRange("resistanceLevel", 2, 0, 10);
            builder.pop();
            
            
            builder.comment("无烬终焉饰品配置").push("endless");
            endlessDamageBoost = builder
                    .comment("无烬终焉通用枪械伤害加成 (默认: 1.0 = 100%)")
                    .defineInRange("damageBoost", 1.0, -1, 100);
            endlessImaginaryResistanceDamagePerPoint = builder
                    .comment("每点虚数抗性提升的枪械伤害百分比 (默认: 1.0 = 每点+1%)")
                    .defineInRange("imaginaryResistanceDamagePerPoint", 1.0, 0.0, 100.0);
            endlessExplosionDamage = builder
                    .comment("无烬终焉爆炸伤害加成 (默认: 1.0 = 100%，与天火劫灭一致)")
                    .defineInRange("explosionDamage", 1.0, -1, 100);
            endlessNearbyPlayerDamageBoost = builder
                    .comment("附近玩家获得的 bullet_gundamage 每级伤害加成 (默认: 1.0 = 100%/级)")
                    .defineInRange("nearbyPlayerDamageBoost", 1.0, -1, 100);
            endlessNearbyPlayerPotionAmplifier = builder
                    .comment("附近玩家获得的药水效果等级 (0=1级, 默认: 2 = 3级 = 3×100%% = 300%%)")
                    .defineInRange("nearbyPlayerPotionAmplifier", 2, 0, 999);
            endlessNearbyPlayerDuration = builder
                    .comment("附近玩家获得伤害加成的持续时间(秒) (默认: 15)")
                    .defineInRange("nearbyPlayerDuration", 15, -1, 300);
            endlessNearbyPlayerRadius = builder
                    .comment("影响附近玩家的范围 (默认: 32)")
                    .defineInRange("nearbyPlayerRadius", 32.0, -1, 100);
            builder.pop();
            
            
            builder.comment("士兵基础挂牌饰品配置").push("soldier_basic_tag");
            soldierBasicTagDamageBoost = builder
                    .comment("通用枪械伤害加成 (0 级基础值: 0.027 = 2.7%)")
                    .defineInRange("damageBoost", 0.03, -1, 100);
            builder.pop();
            
            
            builder.comment("弹匣增幅饰品配置").push("magazine_boost");
            magazineBoostReloadSpeedBoost = builder
                    .comment("装填时间加成 (默认: -0.3 = -30%)")
                    .defineInRange("reloadSpeedBoost",-0.3, -1, 100);
            magazineBoostCapacityBoost = builder
                    .comment("弹匣容量加成 (0 级基础值: 0.027 = 2.7%)")
                    .defineInRange("capacityBoost", 0.03, -1, 100);
            builder.pop();
            
            
            builder.comment("士兵特定挂牌饰品配置").push("soldier_specific_tag");
            soldierSpecificTagDamageBoost = builder
                    .comment("通用枪械伤害加成 (0 级基础值: 0.042 = 4.2%)")
                    .defineInRange("damageBoost", 0.04, -1, 100);
            builder.pop();
            
            
            builder.comment("乌拉尔银狼饰品配置").push("ural_wolf_tag");
            uralWolfTagHeadshotMultiplierBoost = builder
                    .comment("爆头倍率加成 (0 级基础值: 0.136 = 13.6%)")
                    .defineInRange("headshotMultiplierBoost", 0.14, -1, 100);
            builder.pop();
            
            
            builder.comment("耗竭装填饰品配置").push("depleted_reload");
            depletedReloadMagazineCapacityPenalty = builder
                    .comment("弹匣容量减少 (0 级基础值: -0.046 = -4.6%)")
                    .defineInRange("magazineCapacityPenalty", -0.05, -1, 0);
            depletedReloadReloadSpeedBoost = builder
                    .comment("装填时间加成 (0 级基础值: -0.037 = -3.7%)")
                    .defineInRange("reloadSpeedBoost", -0.04, -1, 100);
            builder.pop();
            
            
            builder.comment("爆发装填Prime饰品配置").push("burst_reload_prime");
            burstReloadPrimeReloadSpeedBoost = builder
                    .comment("装填时间加成 (0 级基础值: -0.042 = -4.2%)")
                    .defineInRange("reloadSpeedBoost", -0.04, -1, 100);
            builder.pop();
            
            
            builder.comment("战术上膛Prime饰品配置").push("tactical_reload_prime");
            tacticalReloadPrimeReloadSpeedBoost = builder
                    .comment("装填时间加成 (0 级基础值: -0.069 = -6.9%)")
                    .defineInRange("reloadSpeedBoost", -0.07, -1, 100);
            builder.pop();
            
            
            builder.comment("霰弹扩充Prime饰品配置").push("shotgun_expansion_prime");
            shotgunExpansionPrimeCapacityBoost = builder
                    .comment("弹匣容量加成 (0 级基础值: 0.085 = 8.5%)")
                    .defineInRange("capacityBoost", 0.09, -1, 100);
            builder.pop();
            
            
            builder.comment("弹匣增幅Prime饰品配置").push("magazine_boost_prime");
            magazineBoostPrimeCapacityBoost = builder
                    .comment("弹匣容量加成 (0 级基础值: 0.042 = 4.2%)")
                    .defineInRange("capacityBoost", 0.04, -1, 100);
            builder.pop();
            
            
            builder.comment("串联弹匣Prime饰品配置").push("tandem_magazine_prime");
            tandemMagazinePrimeCapacityBoost = builder
                    .comment("弹匣容量加成 (0 级基础值: 0.042 = 4.2%)")
                    .defineInRange("capacityBoost", 0.04, -1, 100);
            builder.pop();
            
            
            builder.comment("霰弹扩充饰品配置").push("shotgun_expansion");
            shotgunExpansionCapacityBoost = builder
                    .comment("弹匣容量加成 (0 级基础值: 0.055 = 5.5%)")
                    .defineInRange("capacityBoost", 0.06, -1, 100);
            builder.pop();
            

            
            builder.comment("串联弹匣饰品配置").push("tandem_magazine");
            tandemMagazineCapacityBoost = builder
                    .comment("弹匣容量加成 (0 级基础值: 0.027 = 2.7%)")
                    .defineInRange("capacityBoost", 0.03, -1, 100);
            builder.pop();
            
            
            builder.comment("掎角一阵饰品配置").push("kikaku_ichijin");
            kikakuIchijinHealthMultiplier = builder
                    .comment("伤害倍率，基于祭品总血量的比例 (默认: 0.2 = 20%，范围: 0.2-1.0)")
                    .defineInRange("healthMultiplier", 0.2, 0.2, 1.0);
            kikakuIchijinDestroyUnbreakableBlocks = builder
                    .comment("是否破坏不可破坏方块（如基岩） (默认: false)")
                    .define("destroyUnbreakableBlocks", false);
            kikakuIchijinDestroyNormalBlocks = builder
                    .comment("是否破坏普通方块 (默认: false)")
                    .define("destroyNormalBlocks", false);
            builder.pop();
            
            
            builder.comment("维尔薇饰品配置").push("vill_v");

            
            builder.comment("格蕾修饰品配置").push("griseo");
            griseoHurtCooldownTicks = builder
                    .comment("受伤冷却基础冷却(tick) (默认: 10 = 0.5秒)")
                    .defineInRange("hurtCooldownTicks", 10, 1, 12000);
            builder.pop();

            
            builder.comment("千界一乘饰品配置").push("qianjie_yicheng");
            qianjieYichengLuck = builder
                    .comment("幸运值加成 (默认: 20)")
                    .defineInRange("luck", 20, 0, 1000);
            builder.pop();

            
            builder.comment("绘世之卷饰品配置").push("huishi_zhijuan");
            huishiZhijuanBaseCooldown = builder
                    .comment("受伤冷却基础冷却(tick) (默认: 10)")
                    .defineInRange("baseCooldown", 10, 1, 12000);
            huishiZhijuanLuckPerTick = builder
                    .comment("每2点幸运值增加的冷却(tick) (默认: 1)")
                    .defineInRange("luckPerTick", 1, 0, 100);
            huishiZhijuanMaxCooldown = builder
                    .comment("受伤冷却上限(tick) (默认: 40)")
                    .defineInRange("maxCooldown", 40, 1, 12000);
            builder.pop();

            
            builder.comment("永劫之键饰品配置").push("yongjie_zhijian");
            yongjieZhijianLuck = builder
                    .comment("幸运值加成 (默认: 20)")
                    .defineInRange("luck", 20, 0, 1000);
            yongjieZhijianCritChancePerLuck = builder
                    .comment("每点幸运值增加的暴击率(add) (默认: 0.01)")
                    .defineInRange("critChancePerLuck", 0.01, 0, 100);
            yongjieZhijianCritDamagePerLuck = builder
                    .comment("每点幸运值增加的暴击伤害(add) (默认: 0.02)")
                    .defineInRange("critDamagePerLuck", 0.02, 0, 100);
            builder.pop();

            
            builder.comment("繁星饰品配置").push("fanxing");
            fanxingBaseCooldown = builder
                    .comment("受伤冷却基础冷却(tick) (默认: 20)")
                    .defineInRange("baseCooldown", 20, 1, 12000);
            fanxingLuckPerTick = builder
                    .comment("每2点幸运值增加的冷却(tick) (默认: 1)")
                    .defineInRange("luckPerTick", 1, 0, 100);
            fanxingMaxCooldown = builder
                    .comment("受伤冷却上限(tick) (默认: 120)")
                    .defineInRange("maxCooldown", 120, 1, 12000);
            fanxingLuckPerResistance = builder
                    .comment("每点虚数抗性提供的幸运值 (默认: 1.0)")
                    .defineInRange("luckPerResistance", 1.0, 0.0, 100.0);
            builder.pop();

            
            builder.comment("视界反演饰品配置").push("shijie_fanyan");
            shijieFanyanLuck = builder
                    .comment("幸运值加成 (默认: 40)")
                    .defineInRange("luck", 40, 0, 1000);
            shijieFanyanCritChancePerLuck = builder
                    .comment("每点幸运值增加的暴击率(add) (默认: 0.01)")
                    .defineInRange("critChancePerLuck", 0.01, 0, 100);
            shijieFanyanCritDamagePerLuck = builder
                    .comment("每点幸运值增加的暴击伤害(add) (默认: 0.02)")
                    .defineInRange("critDamagePerLuck", 0.02, 0, 100);
            shijieFanyanCollapseBaseChance = builder
                    .comment("虚数崩解基础触发概率 (默认: 0.05 = 5%)")
                    .defineInRange("collapseBaseChance", 0.05, 0, 1);
            shijieFanyanCollapsePerLuck = builder
                    .comment("每10点幸运值增加的崩解触发概率 (默认: 0.01 = 1%)")
                    .defineInRange("collapsePerLuck", 0.01, 0, 1);
            builder.pop();

            
            builder.comment("维尔薇饰品配置").push("vill_v");
            villVAbsorptionAmount = builder
                    .comment("黄心吸收量 (默认: 100；2点=1颗黄心，即50颗黄心)")
                    .defineInRange("absorptionAmount", 100, 1, 100000);
            villVAbsorptionInterval = builder
                    .comment("黄心补满间隔(秒) (默认: 15)")
                    .defineInRange("absorptionInterval", 15, 1, 3600);
            builder.pop();

            
            builder.comment("虚空万藏饰品配置").push("xukong_wancang");
            xukongWancangImaginaryDamage = builder
                    .comment("攻击触发额外魔法伤害 (默认: 10.0)")
                    .defineInRange("imaginaryDamage", 10.0, 0, 10000);
            xukongWancangAmmoRegenPercent = builder
                    .comment("每秒弹药恢复比例 (默认: 0.05 = 5%)")
                    .defineInRange("ammoRegenPercent", 0.05, 0, 1);
            xukongWancangHeatMax = builder
                    .comment("过热上限倍率（基础乘法） (默认: 0.5)")
                    .defineInRange("heatMax", 0.5, 0.01, 1024.0);
            xukongWancangHeatCooling = builder
                    .comment("散热速度倍率（基础乘法） (默认: 0.2)")
                    .defineInRange("heatCooling", 0.2, 0.01, 1024.0);
            builder.pop();

            
            builder.comment("愚戏之匣饰品配置").push("yuxi_zhixia");
            yuxiZhixiaAbsorptionAmount = builder
                    .comment("黄心吸收量 (默认: 200；2点=1颗黄心，即100颗黄心)")
                    .defineInRange("absorptionAmount", 200, 1, 100000);
            yuxiZhixiaAbsorptionInterval = builder
                    .comment("黄心补满间隔(秒) (默认: 15)")
                    .defineInRange("absorptionInterval", 15, 1, 3600);
            builder.pop();

            
            builder.comment("启示之键饰品配置").push("qishi_zhijian");
            qishiZhijianImaginaryDamage = builder
                    .comment("攻击触发额外魔法伤害 (默认: 20.0)")
                    .defineInRange("imaginaryDamage", 20.0, 0, 10000);
            qishiZhijianAmmoRegenPercent = builder
                    .comment("每秒弹药恢复比例 (默认: 0.1 = 10%)")
                    .defineInRange("ammoRegenPercent", 0.1, 0, 1);
            qishiZhijianHeatMax = builder
                    .comment("过热上限倍率（基础乘法） (默认: 0.9)")
                    .defineInRange("heatMax", 0.9, 0.01, 1024.0);
            qishiZhijianHeatCooling = builder
                    .comment("散热速度倍率（基础乘法） (默认: 0.4)")
                    .defineInRange("heatCooling", 0.4, 0.01, 1024.0);
            builder.pop();

            
            builder.comment("螺旋饰品配置").push("luoxuan");
            luoxuanAbsorptionInterval = builder
                    .comment("黄心补满间隔(秒) (默认: 5)")
                    .defineInRange("absorptionInterval", 5, 1, 3600);
            luoxuanAbsorptionAmount = builder
                    .comment("黄心吸收量 (默认: 400；2点=1颗黄心，即200颗黄心)")
                    .defineInRange("absorptionAmount", 400, 1, 100000);
            builder.pop();

            
            builder.comment("虚空万藏·雨众天华饰品配置").push("xukong_wancang_yzth");
            xukongWancangYZTHImaginaryDamageScale = builder
                    .comment("附加魔法伤害系数 (默认: 1.0；最终伤害 = 子弹基础伤害 × 虚数抗性/100 × 系数)")
                    .defineInRange("imaginaryDamageScale", 1.0, 0.0, 1000.0);
            xukongWancangYZTHAmmoRegenPercent = builder
                    .comment("每秒弹药恢复比例 (默认: 0.2 = 20%)")
                    .defineInRange("ammoRegenPercent", 0.2, 0, 1);
            xukongWancangYZTHInfectionDuration = builder
                    .comment("侵染效果持续时间(秒) (默认: 10)")
                    .defineInRange("infectionDuration", 10, 1, 3600);
            xukongWancangYZTHHeatMax = builder
                    .comment("过热上限倍率（基础乘法） (默认: 1.5)")
                    .defineInRange("heatMax", 1.5, 0.01, 1024.0);
            xukongWancangYZTHHeatCooling = builder
                    .comment("散热速度倍率（基础乘法） (默认: 0.8)")
                    .defineInRange("heatCooling", 0.8, 0.01, 1024.0);
            builder.pop();

            
            builder.comment("适应系统通用配置").push("adaptation");
            adaptationMaxCount = builder
                    .comment("同类型伤害适应最大叠加次数 (默认: 4，范围: 1~1000)")
                    .defineInRange("maxCount", 4, 1, 1000);
            builder.pop();

            
            builder.comment("千劫饰品配置").push("kalpas");
            kalpasAdaptFactor = builder
                    .comment("每层减伤比例 (默认: 0.2 = 20%)")
                    .defineInRange("adaptFactor", 0.2, 0.0, 1.0);
            kalpasDecaySeconds = builder
                    .comment("适应衰减时间(秒) (默认: 20)")
                    .defineInRange("decaySeconds", 20, 1, 3600);
            builder.pop();

            
            builder.comment("伊默尔饰品配置").push("imer");
            imerAttackDamageBonus = builder
                    .comment("攻击伤害加成 (默认: 0.1 = 10%，MULTIPLY_BASE)")
                    .defineInRange("attackDamageBonus", 0.1, 0.0, 10.0);
            builder.pop();

            
            builder.comment("坏劫之焱饰品配置").push("huajie_zhiyan");
            huajieZhiyanAdaptFactor = builder
                    .comment("每层减伤比例 (默认: 0.3 = 30%)")
                    .defineInRange("adaptFactor", 0.3, 0.0, 1.0);
            huajieZhiyanDecaySeconds = builder
                    .comment("适应衰减时间(秒) (默认: 20)")
                    .defineInRange("decaySeconds", 20, 1, 3600);
            huajieZhiyanHealthPerResistance = builder
                    .comment("每点虚数抗性提升的最大生命值 (默认: 1.0)")
                    .defineInRange("healthPerResistance", 1.0, 0.0, 1000.0);
            builder.pop();

            

            
            builder.comment("鏖灭饰品配置").push("aomie");
            aoMieAdaptFactor = builder
                    .comment("每层减伤比例 (默认: 0.5 = 50%)")
                    .defineInRange("adaptFactor", 0.5, 0.0, 1.0);
            aoMieDecaySeconds = builder
                    .comment("适应衰减时间(秒) (默认: 20)")
                    .defineInRange("decaySeconds", 20, 1, 3600);
            aoMieHealthPerResistance = builder
                    .comment("每点虚数抗性提升的最大生命值 (默认: 2.0)")
                    .defineInRange("healthPerResistance", 2.0, 0.0, 1000.0);
            builder.pop();

            
            builder.comment("Meta-Morph饰品配置").push("meta_morph");
            metaMorphLifeStealPerResistance = builder
                    .comment("每点虚数抗性提供的生命偷取 (默认: 0.01)")
                    .defineInRange("lifeStealPerResistance", 0.01, 0.0, 1.0);
            metaMorphImaginaryDamageScale = builder
                    .comment("附加虚数伤害系数 (默认: 1.0；最终伤害 = 虚数抗性/100 × 攻击伤害 × 系数)")
                    .defineInRange("imaginaryDamageScale", 1.0, 0.0, 1000.0);
            builder.pop();

            
            builder.comment("苏饰品配置").push("su");
            suMaxHealthReduction = builder
                    .comment("最大生命值减少比例 (默认: -0.3)")
                    .defineInRange("maxHealthReduction", -0.3, -1.0, 0.0);
            suDamageTakenFactor = builder
                    .comment("受到伤害降低比例 (默认: 0.1 = 降低10%)")
                    .defineInRange("damageTakenFactor", 0.1, 0.0, 1.0);
            suResistanceLevel = builder
                    .comment("抗性提升等级 (默认: 0 = 抗性I)")
                    .defineInRange("resistanceLevel", 0, 0, 10);
            builder.pop();

            
            builder.comment("万物休眠饰品配置").push("wanwu_xiumian");
            wanwuXiumianOverheal = builder
                    .comment("超量治疗值 (默认: 0.3)")
                    .defineInRange("overheal", 0.3, 0.0, 10.0);
            wanwuXiumianAmmoRegenPercent = builder
                    .comment("每秒弹药恢复百分比 (默认: 0.05 = 5%)")
                    .defineInRange("ammoRegenPercent", 0.05, 0.0, 1.0);
            builder.pop();

            
            builder.comment("觉者饰品配置").push("juezhe");
            juezheMaxHealthReduction = builder
                    .comment("最大生命值减少比例 (默认: -0.4)")
                    .defineInRange("maxHealthReduction", -0.4, -1.0, 0.0);
            juezheDamageTakenFactor = builder
                    .comment("受到伤害降低比例 (默认: 0.3 = 降低30%)")
                    .defineInRange("damageTakenFactor", 0.3, 0.0, 1.0);
            juezheResistanceLevel = builder
                    .comment("抗性提升等级 (默认: 2 = 抗性III)")
                    .defineInRange("resistanceLevel", 2, 0, 10);
            builder.pop();

            
            builder.comment("停滞之键饰品配置").push("tingzhi_zhijian");
            tingzhiZhijianOverheal = builder
                    .comment("超量治疗值 (默认: 0.5)")
                    .defineInRange("overheal", 0.5, 0.0, 10.0);
            tingzhiZhijianAmmoBasePercent = builder
                    .comment("基础弹药恢复百分比 (默认: 0.1 = 10%)")
                    .defineInRange("ammoBasePercent", 0.1, 0.0, 1.0);
            tingzhiZhijianAmmoResistanceScale = builder
                    .comment("每点虚数抗性提供的弹药恢复系数 (默认: 0.005)")
                    .defineInRange("ammoResistanceScale", 0.005, 0.0, 1.0);
            builder.pop();

            
            builder.comment("天慧饰品配置").push("tianhui");
            tianhuiMaxHealthReduction = builder
                    .comment("最大生命值减少比例 (默认: -0.5)")
                    .defineInRange("maxHealthReduction", -0.5, -1.0, 0.0);
            tianhuiResistanceScale = builder
                    .comment("每点虚数抗性提供的伤害减免系数 (默认: 0.01 = 每点抗性减免1%伤害)")
                    .defineInRange("resistanceScale", 0.01, 0.0, 1.0);
            tianhuiMinDamageFactor = builder
                    .comment("最低伤害乘算因子 (默认: 0.1 = 10%)")
                    .defineInRange("minDamageFactor", 0.1, 0.0, 1.0);
            tianhuiResistanceLevel = builder
                    .comment("抗性提升等级 (默认: 1 = 抗性II)")
                    .defineInRange("resistanceLevel", 1, 0, 10);
            builder.pop();

            
            builder.comment("因果转轮饰品配置").push("yinguo_zhuanlun");
            yinguoZhuanlunOverheal = builder
                    .comment("超量治疗值 (默认: 1.0)")
                    .defineInRange("overheal", 1.0, 0.0, 10.0);
            yinguoZhuanlunAmmoResistanceScale = builder
                    .comment("每点虚数抗性提供的弹药恢复系数 (默认: 0.01)")
                    .defineInRange("ammoResistanceScale", 0.01, 0.0, 1.0);
            yinguoZhuanlunImaginaryDamageScale = builder
                    .comment("附加虚数伤害系数 (默认: 1.0；最终伤害 = 子弹基础伤害 × 虚数抗性/100 × 系数)")
                    .defineInRange("imaginaryDamageScale", 1.0, 0.0, 1000.0);
            builder.pop();

            
            builder.comment("逐火之蛾真我饰品配置").push("zhen_wo");
            zhenWoImaginaryResistance = builder
                    .comment("虚数抗性加成 (默认: 60)")
                    .defineInRange("imaginaryResistance", 60.0, -100, 100);
            zhenWoAllAttributesPercent = builder
                    .comment("全属性提升比例（乘法） (默认: 0.5 = +50%)")
                    .defineInRange("allAttributesPercent", 0.5, -1, 100);
            zhenWoBarrierRadius = builder
                    .comment("结界影响半径（格） (默认: 64)")
                    .defineInRange("barrierRadius", 64.0, 1.0, 512.0);
            zhenWoSlownessAmplifier = builder
                    .comment("缓慢效果等级（0=缓慢I，默认: 8 = 缓慢IX）")
                    .defineInRange("slownessAmplifier", 8, 0, 255);
            zhenWoSlownessDurationSeconds = builder
                    .comment("缓慢效果持续时间（秒） (默认: 60)")
                    .defineInRange("slownessDurationSeconds", 60, 1, 600);
            zhenWoBarrierDurationSeconds = builder
                    .comment("结界持续时间（秒），到点自动结束；持续期间按技能键不会续期 (默认: 30)")
                    .defineInRange("barrierDurationSeconds", 30, 1, 600);
            zhenWoDamageTakenFactor = builder
                    .comment("减伤（苏同款）：受到伤害降低比例 (默认: 0.8 = 降低80%)")
                    .defineInRange("damageTakenFactor", 0.8, 0.0, 1.0);
            zhenWoResistanceLevel = builder
                    .comment("抗性提升等级 (默认: 4 = 抗性V)")
                    .defineInRange("resistanceLevel", 4, 0, 10);
            zhenWoAbsorptionAmount = builder
                    .comment("黄心吸收量 (默认: 600；2点=1颗黄心，即300颗黄心)")
                    .defineInRange("absorptionAmount", 600, 1, 100000);
            zhenWoAbsorptionInterval = builder
                    .comment("黄心补满间隔(秒) (默认: 5)")
                    .defineInRange("absorptionInterval", 5, 1, 3600);
            builder.pop();

            

            

            
            builder.comment("阿波尼亚饰品配置").push("aponia");
            aponiaDebuffChance = builder
                    .comment("施加随机 debuff 概率 (默认: 0.05 = 5%)")
                    .defineInRange("debuffChance", 0.05, 0.0, 1.0);
            aponiaDebuffDurationSeconds = builder
                    .comment("debuff 时长（秒） (默认: 3)")
                    .defineInRange("debuffDurationSeconds", 3, 1, 3600);
            aponiaDebuffCount = builder
                    .comment("施加 debuff 数量 (默认: 1)")
                    .defineInRange("debuffCount", 1, 1, 100);
            builder.pop();

            builder.comment("深罪之槛饰品配置").push("shenzui_zhijian");
            shenzuiZhijianDebuffChance = builder
                    .comment("施加随机 debuff 概率 (默认: 0.1 = 10%)")
                    .defineInRange("debuffChance", 0.1, 0.0, 1.0);
            shenzuiZhijianDebuffDurationSeconds = builder
                    .comment("debuff 时长（秒） (默认: 3)")
                    .defineInRange("debuffDurationSeconds", 3, 1, 3600);
            shenzuiZhijianDebuffCount = builder
                    .comment("施加 debuff 数量 (默认: 1)")
                    .defineInRange("debuffCount", 1, 1, 100);
            builder.pop();

            builder.comment("戒律饰品配置").push("jielv");
            jielvDebuffChance = builder
                    .comment("施加随机 debuff 概率 (默认: 0.15 = 15%)")
                    .defineInRange("debuffChance", 0.15, 0.0, 1.0);
            jielvDebuffDurationSeconds = builder
                    .comment("debuff 时长（秒） (默认: 3)")
                    .defineInRange("debuffDurationSeconds", 3, 1, 3600);
            jielvDebuffCount = builder
                    .comment("施加 debuff 数量 (默认: 1)")
                    .defineInRange("debuffCount", 1, 1, 100);
            builder.pop();

            
            builder.comment("戒律系列（阿波尼亚/深罪之槛/戒律）负面效果黑名单：命中的效果不会被随机施加，填入效果注册名（如 minecraft:poison）").push("discipline_buff_blacklist");
            disciplineHarmfulBuffBlacklist = builder
                    .comment("黑名单中的负面效果注册名列表")
                    .defineList("effects", List.of(), o -> o instanceof String);
            builder.pop();

            
            builder.comment("往世的苦囚饰品配置").push("wangshi_de_kuqiu");
            wangshiDeKuqiuAuraRadius = builder
                    .comment("光环影响半径（格） (默认: 64)")
                    .defineInRange("auraRadius", 64.0, 1.0, 512.0);
            wangshiDeKuqiuInfectionLevel = builder
                    .comment("虚数侵染等级（1 级 = amplifier 0，默认: 3）")
                    .defineInRange("infectionLevel", 3, 1, 99);
            wangshiDeKuqiuInfectionDurationSeconds = builder
                    .comment("虚数侵染时长（秒） (默认: 15)")
                    .defineInRange("infectionDurationSeconds", 15, 1, 3600);
            builder.pop();

            builder.comment("往世的苦囚·命之契饰品配置").push("wangshi_de_kuqiu_mingzhiqi");
            wangshiDeKuqiuMingzhiqiAuraRadius = builder
                    .comment("光环影响半径（格） (默认: 64)")
                    .defineInRange("auraRadius", 64.0, 1.0, 512.0);
            wangshiDeKuqiuMingzhiqiInfectionLevel = builder
                    .comment("虚数侵染等级（1 级 = amplifier 0，默认: 6）")
                    .defineInRange("infectionLevel", 6, 1, 99);
            wangshiDeKuqiuMingzhiqiInfectionDurationSeconds = builder
                    .comment("虚数侵染时长（秒） (默认: 15)")
                    .defineInRange("infectionDurationSeconds", 15, 1, 3600);
            builder.pop();

            builder.comment("第零额定功率·神恩结界饰品配置").push("shenen_jiejie");
            shenenJiejieAuraRadius = builder
                    .comment("光环影响半径（格） (默认: 64)")
                    .defineInRange("auraRadius", 64.0, 1.0, 512.0);
            shenenJiejieInfectionLevel = builder
                    .comment("虚数侵染等级（1 级 = amplifier 0，默认: 9）")
                    .defineInRange("infectionLevel", 9, 1, 99);
            shenenJiejieInfectionDurationSeconds = builder
                    .comment("虚数侵染时长（秒） (默认: 15)")
                    .defineInRange("infectionDurationSeconds", 15, 1, 3600);
            builder.pop();

            
            builder.comment("伊甸饰品配置").push("eden");
            edenAuraRange = builder
                    .comment("光环范围（格） (默认: 36)")
                    .defineInRange("auraRange", 36.0, 1.0, 512.0);
            edenIntervalSeconds = builder
                    .comment("技能冷却（秒），按键发动后进入冷却 (默认: 15)")
                    .defineInRange("intervalSeconds", 15, 1, 3600);
            edenBuffDurationSeconds = builder
                    .comment("buff 持续时长（秒） (默认: 30)")
                    .defineInRange("buffDurationSeconds", 30, 1, 3600);
            edenBuffAmplifier = builder
                    .comment("buff 等级（0=I 级，默认: 0）")
                    .defineInRange("buffAmplifier", 0, 0, 255);
            edenGunDamageReduction = builder
                    .comment("基乘算法：枪械伤害倍率降低比例 (默认: -0.8 = 降低80%)")
                    .defineInRange("gunDamageReduction", -0.8, -1.0, 0.0);
            builder.pop();

            builder.comment("璀耀之歌饰品配置").push("cuiyao_zhi_ge");
            cuiyaoZhiGeAuraRange = builder
                    .comment("光环范围（格） (默认: 36)")
                    .defineInRange("auraRange", 36.0, 1.0, 512.0);
            cuiyaoZhiGeIntervalSeconds = builder
                    .comment("技能冷却（秒），按键发动后进入冷却 (默认: 15)")
                    .defineInRange("intervalSeconds", 15, 1, 3600);
            cuiyaoZhiGeBuffDurationSeconds = builder
                    .comment("buff 持续时长（秒） (默认: 30)")
                    .defineInRange("buffDurationSeconds", 30, 1, 3600);
            cuiyaoZhiGeBuffAmplifier = builder
                    .comment("buff 等级（0=I 级，默认: 1 = II 级）")
                    .defineInRange("buffAmplifier", 1, 0, 255);
            cuiyaoZhiGeGunDamageReduction = builder
                    .comment("基乘算法：枪械伤害倍率降低比例 (默认: -0.8 = 降低80%)")
                    .defineInRange("gunDamageReduction", -0.8, -1.0, 0.0);
            builder.pop();

            builder.comment("黄金饰品配置").push("huangjin");
            huangjinAuraRange = builder
                    .comment("光环范围（格） (默认: 36)")
                    .defineInRange("auraRange", 36.0, 1.0, 512.0);
            huangjinIntervalSeconds = builder
                    .comment("技能冷却（秒），按键发动后进入冷却 (默认: 15)")
                    .defineInRange("intervalSeconds", 15, 1, 3600);
            huangjinBuffDurationSeconds = builder
                    .comment("buff 持续时长（秒） (默认: 30)")
                    .defineInRange("buffDurationSeconds", 30, 1, 3600);
            huangjinBuffAmplifier = builder
                    .comment("buff 等级（0=I 级，默认: 2 = III 级）")
                    .defineInRange("buffAmplifier", 2, 0, 255);
            huangjinGunDamageReduction = builder
                    .comment("基乘算法：枪械伤害倍率降低比例 (默认: -0.8 = 降低80%)")
                    .defineInRange("gunDamageReduction", -0.8, -1.0, 0.0);
            builder.pop();

            
            builder.comment("黄金系列（伊甸/璀耀之歌/黄金）正面 buff 黑名单：命中的效果不会被随机施加，填入效果注册名（如 minecraft:speed）").push("golden_buff_blacklist");
            goldenBeneficialBuffBlacklist = builder
                    .comment("黑名单中的正面效果注册名列表（默认包含天火流血：tcc:heaven_fire_bleeding、气息遮蔽：tcc:qi_xi_zhe_bi）")
                    .defineList("effects", List.of("tcc:heaven_fire_bleeding", "tcc:qi_xi_zhe_bi"), o -> o instanceof String);
            builder.pop();

            
            builder.comment("伊甸之星饰品配置").push("eden_star");
            edenStarTeleportRange = builder
                    .comment("瞬移失效范围（格） (默认: 16)")
                    .defineInRange("teleportRange", 16.0, 1.0, 512.0);
            builder.pop();

            builder.comment("吞噬之键饰品配置").push("tuntian_zhijian");
            tuntianZhijianTeleportRange = builder
                    .comment("瞬移失效范围（格） (默认: 32)")
                    .defineInRange("teleportRange", 32.0, 1.0, 512.0);
            builder.pop();

            builder.comment("第三额定功率·奇点重构饰品配置").push("qidian_chonggou");
            qidianChonggouTeleportRange = builder
                    .comment("瞬移失效范围（格） (默认: 64)")
                    .defineInRange("teleportRange", 64.0, 1.0, 512.0);
            builder.pop();

            
            builder.comment("科斯魔饰品配置").push("kosma");
            kosmaAttackSpeedPercent = builder
                    .comment("攻击速度加成（小数，默认: 0.08 = +8%）")
                    .defineInRange("attackSpeedPercent", 0.08, -10.0, 100.0);
            kosmaAttackDamagePercent = builder
                    .comment("攻击伤害加成（小数，默认: 0.05 = +5%）")
                    .defineInRange("attackDamagePercent", 0.05, -10.0, 100.0);
            builder.pop();

            builder.comment("黎明之哨饰品配置").push("liming_zhi_shao");
            limingZhiShaoAttackSpeedPercent = builder
                    .comment("攻击速度加成（小数，默认: 0.15 = +15%）")
                    .defineInRange("attackSpeedPercent", 0.15, -10.0, 100.0);
            limingZhiShaoAttackDamagePercent = builder
                    .comment("攻击伤害加成（小数，默认: 0.10 = +10%）")
                    .defineInRange("attackDamagePercent", 0.10, -10.0, 100.0);
            limingZhiShaoCritChancePercent = builder
                    .comment("暴击率加成（小数，默认: 0.05 = +5%）")
                    .defineInRange("critChancePercent", 0.05, -10.0, 100.0);
            builder.pop();

            builder.comment("旭光饰品配置").push("xuguang");
            xuguangAttackSpeedPercent = builder
                    .comment("攻击速度加成（小数，默认: 0.25 = +25%）")
                    .defineInRange("attackSpeedPercent", 0.25, -10.0, 100.0);
            xuguangAttackDamagePercent = builder
                    .comment("攻击伤害加成（小数，默认: 0.20 = +20%）")
                    .defineInRange("attackDamagePercent", 0.20, -10.0, 100.0);
            xuguangCritDamagePercent = builder
                    .comment("暴击伤害加成（小数，默认: 0.30 = +30%）")
                    .defineInRange("critDamagePercent", 0.30, -10.0, 100.0);
            builder.pop();

            
            builder.comment("地藏御魂饰品配置").push("dizang_yuhun");
            dizangYuhunStripPercent = builder
                    .comment("攻击削减目标当前护甲/韧性比例 (默认: 0.05 = 5%)")
                    .defineInRange("stripPercent", 0.05, 0.0, 1.0);
            builder.pop();

            builder.comment("侵蚀之键饰品配置").push("qinshi_zhijian");
            qinshiZhijianStripPercent = builder
                    .comment("攻击削减目标当前护甲/韧性比例 (默认: 0.10 = 10%)")
                    .defineInRange("stripPercent", 0.10, 0.0, 1.0);
            builder.pop();

            
            builder.comment("梅比乌斯饰品配置").push("mebius");
            mebiusPerTypeBonus = builder
                    .comment("每击杀一种实体类型的全属性加成（小数，默认: 0.001 = +0.1%）")
                    .defineInRange("perTypeBonus", 0.001, 0.0, 100.0);
            builder.pop();

            builder.comment("噬界之蛇饰品配置").push("shijie_zhi_she");
            shijieZhiShePerTypeBonus = builder
                    .comment("每击杀一种实体类型的全属性加成（小数，默认: 0.005 = +0.5%）")
                    .defineInRange("perTypeBonus", 0.005, 0.0, 100.0);
            builder.pop();

            builder.comment("无限饰品配置").push("wuxian");
            wuxianPerTypeBonus = builder
                    .comment("每击杀一种实体类型的全属性加成（小数，默认: 0.01 = +1%）")
                    .defineInRange("perTypeBonus", 0.01, 0.0, 100.0);
            builder.pop();

            
            builder.comment("梅比乌斯/噬界之蛇/无限 统一击杀类型记录上限").push("shesha_line_kill_type");
            sheshaLineKillTypeRecordLimit = builder
                    .comment("梅比乌斯、噬界之蛇、无限 每击杀一种实体类型的记录上限（默认: 100）")
                    .defineInRange("killTypeRecordLimit", 100, 1, 10000);
            builder.pop();

            
            builder.comment("舍沙配置").push("shesha");
            sheshaBuffRemovalFactor = builder
                    .comment("舍沙移除目标有益 buff 的概率系数：概率 = 佩戴者虚数抗性 × 本系数，封顶 100%（默认: 0.01 = 抗性/100）")
                    .defineInRange("buffRemovalFactor", 0.01, 0.0, 1.0);
            sheshaSplashRadius = builder
                    .comment("枪击命中后，以受击者为中心对周围生物（不含受击者）施加额外魔法伤害的球型半径（格，默认: 20.0）")
                    .defineInRange("splashRadius", 20.0, 0.0, 64.0);
            sheshaSplashPercent = builder
                    .comment("溅射魔法伤害占主手枪械面板伤害的比例（小数，默认: 0.30 = 30%）")
                    .defineInRange("splashPercent", 0.30, 0.0, 100.0);
            builder.pop();

            
            builder.comment("饰品加成属性黑名单：这些属性不会收到饰品的全属性加成增益（如无限系列、真我等）。因为有些属性是越小越好（如后坐力、扩散、击退），有些是布尔/阈值属性（如点燃、爆炸启用），不应被增益。").push("attribute_bonus_blacklist");
            attributeBonusBlacklist = builder
                    .comment("黑名单中的属性注册名列表（格式：命名空间:属性名，如 taa:recoil）")
                    .defineList("attributes", List.of(
                            "gunsmithlib:bullet_damage",
                            "tcc:imaginary_damage_resistance",
                            "minecraft:generic.movement_speed", "minecraft:bounciness", "minecraft:burning_time", "minecraft:gravity",
                            "taa:explosion_knockbacknew", "taa:explosion_enabled",
                            "taa:ignitefire", "taa:inaccuracy", "taa:inaccuracy_stand",
                            "taa:inaccuracy_move", "taa:inaccuracy_sneak", "taa:inaccuracy_lie",
                            "taa:inaccuracy_aim", "taa:knockback", "taa:recoil",
                            "taa:recoil_pitch", "taa:recoil_yaw", "taa:silencenew",
                            "taa:weight", "taa:bounciness", "taa:burning_time", "taa:gravity",
                            "taa:ads_time", "taa:heat_overheat_time", "taa:reload_time",
                            "taa:explosion_destroy_blocknew", "taa:explosion_delay",
                            "gunsmithlib:vert_recoil", "gunsmithlib:horz_recoil", "gunsmithlib:reload_speed",
                            "sometaczaddon:gun_recoil_effect", "forge:step_height_addition", "forge:entity_gravity"
                    ), o -> o instanceof String);
            builder.pop();

            
            builder.comment("往世的蛇影饰品配置").push("wangshi_de_sheying");
            wangshiDeSheyingRemoveChance = builder
                    .comment("造成伤害移除目标正面 buff 概率 (默认: 0.01 = 1%)")
                    .defineInRange("removeChance", 0.01, 0.0, 1.0);
            wangshiDeSheyingSplashRadius = builder
                    .comment("枪击命中后，以受击者为中心对周围生物（不含受击者）施加额外魔法伤害的球型半径（格，默认: 10.0）")
                    .defineInRange("splashRadius", 10.0, 0.0, 64.0);
            wangshiDeSheyingSplashPercent = builder
                    .comment("溅射魔法伤害占主手枪械面板伤害的比例（小数，默认: 0.10 = 10%）")
                    .defineInRange("splashPercent", 0.10, 0.0, 100.0);
            builder.pop();

            builder.comment("往世的蛇影·死之衣饰品配置").push("si_zhi_yi");
            siZhiYiRemoveChance = builder
                    .comment("造成伤害移除目标正面 buff 概率 (默认: 0.05 = 5%)")
                    .defineInRange("removeChance", 0.05, 0.0, 1.0);
            siZhiYiSplashRadius = builder
                    .comment("枪击命中后，以受击者为中心对周围生物（不含受击者）施加额外魔法伤害的球型半径（格，默认: 15.0）")
                    .defineInRange("splashRadius", 15.0, 0.0, 64.0);
            siZhiYiSplashPercent = builder
                    .comment("溅射魔法伤害占主手枪械面板伤害的比例（小数，默认: 0.20 = 20%）")
                    .defineInRange("splashPercent", 0.20, 0.0, 100.0);
            builder.pop();

            
            builder.comment("华饰品配置").push("hua");
            huaArmorPercent = builder
                    .comment("护甲/护甲韧性加成（小数，默认: 0.20 = +20%）")
                    .defineInRange("armorPercent", 0.20, -10.0, 100.0);
            builder.pop();

            builder.comment("渡尘之羽饰品配置").push("duchen_zhi_yu");
            duchenZhiYuArmorPercent = builder
                    .comment("护甲/护甲韧性加成（小数，默认: 0.50 = +50%）")
                    .defineInRange("armorPercent", 0.50, -10.0, 100.0);
            builder.pop();

            
            builder.comment("羽渡尘饰品配置").push("yuduchen");
            yuduchenStopChance = builder
                    .comment("攻击使目标移动速度归零的概率 (默认: 0.05 = 5%)")
                    .defineInRange("stopChance", 0.05, 0.0, 1.0);
            yuduchenArmorImaginaryScale = builder
                    .comment("攻击时附加（护甲值 × 该比例）的虚数伤害 (默认: 0.30 = 30%)")
                    .defineInRange("armorImaginaryScale", 0.30, 0.0, 100.0);
            builder.pop();

            builder.comment("凡尘难渡饰品配置").push("fanchen_nandu");
            fanchenNanduStopChance = builder
                    .comment("攻击使目标移动速度归零的概率 (默认: 0.15 = 15%)")
                    .defineInRange("stopChance", 0.15, 0.0, 1.0);
            fanchenNanduArmorImaginaryScale = builder
                    .comment("攻击时附加（护甲值 × 该比例）的虚数伤害 (默认: 0.50 = 50%)")
                    .defineInRange("armorImaginaryScale", 0.50, 0.0, 100.0);
            builder.pop();

            builder.comment("不识时务饰品配置").push("bushi_shiwu");
            // 触发概率取佩戴者的虚数抗性概率，命中时使目标移动速度归零
            bushiShiwuArmorImaginaryScale = builder
                    .comment("攻击时附加（虚数抗性值/100 × 护甲值 × 该比例）的虚数伤害 (默认: 1.0)")
                    .defineInRange("armorImaginaryScale", 1.0, 0.0, 100.0);
            builder.pop();

            
            builder.comment("帕朵菲利斯饰品配置").push("pado_philipis");
            padoPhilipisSpecialFishChance = builder
                    .comment("钓鱼获得下界之星/龙蛋概率 (默认: 0.0001 = 0.01%)")
                    .defineInRange("specialFishChance", 0.0001, 0.0, 1.0);
            builder.pop();

            builder.comment("掠集之兽饰品配置").push("lueji_zhi_shou");
            luejiZhiShouSpecialFishChance = builder
                    .comment("钓鱼获得下界之星/龙蛋概率 (默认: 0.0001 = 0.01%)")
                    .defineInRange("specialFishChance", 0.0001, 0.0, 1.0);
            builder.pop();

            builder.comment("空梦饰品配置").push("kongmeng");
            kongmengSpecialFishChance = builder
                    .comment("钓鱼获得下界之星/龙蛋概率 (默认: 0.0001 = 0.01%)")
                    .defineInRange("specialFishChance", 0.0001, 0.0, 1.0);
            builder.pop();

            
            builder.comment("帕朵菲利斯系列彩蛋：门/活板门/栅栏门开关时惊吓佩戴者 (帕朵菲利斯 / 掠集之兽 / 空梦)").push("pado_door_easter_egg");
            padoDoorEasterEggEnabled = builder
                    .comment("是否启用该彩蛋 (默认: true)")
                    .define("enabled", true);
            padoDoorEasterEggChance = builder
                    .comment("每次开关对附近每名佩戴者独立判定致死的概率 (默认: 0.1 = 10%)")
                    .defineInRange("chance", 0.1, 0.0, 1.0);
            padoDoorEasterEggRadius = builder
                    .comment("判定半径（格，以门方块位置为中心） (默认: 10.0)")
                    .defineInRange("radius", 10.0, 0.0, 128.0);
            builder.pop();

            
            builder.comment("往世的幻梦饰品配置").push("wangshi_de_huanmeng");
            wangshiDeHuanmengDamageMultiplier = builder
                    .comment("造成伤害概率造成额外伤害的倍率 (默认: 1.5 倍)")
                    .defineInRange("damageMultiplier", 1.5, 0.1, 100.0);
            builder.pop();

            builder.comment("拉之眼饰品配置").push("la_zhi_yan");
            laZhiYanDamageMultiplier = builder
                    .comment("造成伤害概率造成额外伤害的倍率 (默认: 2.0 倍)")
                    .defineInRange("damageMultiplier", 2.0, 0.1, 100.0);
            builder.pop();

            builder.comment("往世的幻梦·夜之瞳饰品配置").push("ye_zhi_tong");
            yeZhiTongDamageMultiplier = builder
                    .comment("造成伤害概率造成额外伤害的倍率 (默认: 1.8 倍)")
                    .defineInRange("damageMultiplier", 1.8, 0.1, 100.0);
            builder.pop();

            
            builder.comment("饰品互斥配置（格式：物品1,物品2 表示互斥）").push("curio_conflicts");
            curioConflicts = builder
                    .comment("互斥饰品组列表，每组用逗号分隔的物品注册名表示互斥关系")
                    .defineList("conflictGroups", 
                        List.of(
                            "tcc:heaven_fire_judgment,tcc:heaven_fire_apocalypse",
                            "tcc:soldier_basic_tag,tcc:soldier_specific_tag",
                            "tcc:tactical_reload,tcc:tactical_reload_prime",
                            "tcc:burst_reload,tcc:burst_reload_prime",
                            "tcc:tandem_magazine,tcc:tandem_magazine_prime",
                            "tcc:shotgun_expansion,tcc:shotgun_expansion_prime",
                            "tcc:magazine_boost,tcc:magazine_boost_prime",
                            "tcc:rifling,tcc:merged_rifling",
                            "tcc:sword_wind,tcc:sword_wind_prime",
                            "tcc:blaze_storm,tcc:blaze_storm_prime",
                            "tcc:oppression_point,tcc:oppression_point_prime",
                            "tcc:chamber,tcc:chamber_prime",
                            "tcc:close_range_shot,tcc:close_combat_prime",
                            "tcc:lethal_crit,tcc:critical_delay",
                            "tcc:thunder_barrel,tcc:thunder_barrel_prime,tcc:critical_delay",
                            "tcc:pistol_mastery,tcc:pistol_mastery_prime,tcc:critical_delay",
                            "tcc:argon_scope,tcc:gilded_argon_scope",
                            "tcc:destruction,tcc:destruction_prime",
                            "tcc:weakness_mastery,tcc:weakness_mastery_prime",
                            "tcc:hydraulic_crosshair,tcc:gilded_hydraulic_crosshair",
                            "tcc:steel_slash,tcc:sacrifice_steel,tcc:gilded_steel_slash",
                            "tcc:gilded_split_chamber,tcc:split_chamber",
                            "tcc:gilded_infernal_chamber,tcc:infernal_chamber",
                            "tcc:gilded_bullet_spread,tcc:bullet_spread"
                        ), 
                        o -> o instanceof String);
            builder.pop();

            
            builder.comment("融合升级系统配置（饰品等级升级）").push("fusion_upgrade");
            fusionEbcCommon = builder
                    .comment("COMMON 稀有度 EBC（基础内融核心消耗）(默认: 10)")
                    .defineInRange("ebc_common", 10, 1, 10000);
            fusionEbcUncommon = builder
                    .comment("UNCOMMON 稀有度 EBC (默认: 20)")
                    .defineInRange("ebc_uncommon", 20, 1, 10000);
            fusionEbcRare = builder
                    .comment("RARE 稀有度 EBC (默认: 30)")
                    .defineInRange("ebc_rare", 30, 1, 10000);
            fusionEbcEpic = builder
                    .comment("EPIC 稀有度 EBC (默认: 40)")
                    .defineInRange("ebc_epic", 40, 1, 10000);
            fusionMaxLevelCommon = builder
                    .comment("COMMON 稀有度封顶等级 (默认: 10)")
                    .defineInRange("maxLevel_common", 10, 0, 100);
            fusionMaxLevelUncommon = builder
                    .comment("UNCOMMON 稀有度封顶等级 (默认: 10)")
                    .defineInRange("maxLevel_uncommon", 10, 0, 100);
            fusionMaxLevelRare = builder
                    .comment("RARE 稀有度封顶等级 (默认: 12)")
                    .defineInRange("maxLevel_rare", 12, 0, 100);
            fusionMaxLevelEpic = builder
                    .comment("EPIC 稀有度封顶等级 (默认: 12)")
                    .defineInRange("maxLevel_epic", 12, 0, 100);
            fusionVesselCapacity = builder
                    .comment("融合容器容量上限（默认: 655200 = 4 × EPIC满级消耗）")
                    .defineInRange("fusionVesselCapacity", 655200, 1, Integer.MAX_VALUE);
            fusionEbcRift = builder
                    .comment("RIFT 稀有度（裂罅）EBC，与传说一致 (默认: 40)")
                    .defineInRange("ebc_rift", 40, 1, 10000);
            fusionMaxLevelRift = builder
                    .comment("RIFT 稀有度（裂罅）封顶等级 (默认: 12)")
                    .defineInRange("maxLevel_rift", 12, 0, 100);
            levelScaleAttributeBlacklist = builder
                    .comment("不参与融合等级缩放的属性注册名（开关 / 阈值类属性，例如 taa:explosion_enabled 这种 > 2.0 视为开启的）",
                             "默认值：taa:explosion_enabled, taa:ignitefire, taa:silencenew, taa:explosion_knockbacknew, taa:explosion_destroy_blocknew")
                    .defineListAllowEmpty("level_scale_blacklist",
                            List.of("taa:explosion_enabled", "taa:ignitefire", "taa:silencenew",
                                    "taa:explosion_knockbacknew", "taa:explosion_destroy_blocknew"),
                            o -> o instanceof String);
            builder.pop();

            builder.comment("裂罅战利品生成配置").push("riven_loot");
            rivenNetherChance = builder
                    .comment("下界要塞/堡垒遗迹中出现未揭秘裂罅的几率（默认: 0.05 = 5%）")
                    .defineInRange("netherChance", 0.05, 0.0, 1.0);
            rivenEndChance = builder
                    .comment("末地城战利品箱中出现未揭秘裂罅的几率（默认: 0.05 = 5%）")
                    .defineInRange("endChance", 0.05, 0.0, 1.0);
            rivenAncientCityChance = builder
                    .comment("远古城市战利品箱中出现未揭秘裂罅的几率（默认: 0.04 = 4%）")
                    .defineInRange("ancientCityChance", 0.04, 0.0, 1.0);
            rivenAncientCityIsNetherRatio = builder
                    .comment("远古城市是否沿用下界倍率（默认: true）")
                    .define("ancientCityIsNetherRatio", true);
            builder.pop();

            builder.comment("裂罅词条掷点配置").push("riven_roll");
            rivenNegativeChance = builder
                    .comment("每条词条单独判定为负面的几率（默认: 0.30）；一条裂罅至多一条负面")
                    .defineInRange("negativeChance", 0.30, 0.0, 1.0);
            builder.pop();
            builder.comment("裂罅循环费用配置").push("riven_cost");
            rivenCostBase = builder
                    .comment("首次循环的赤毒价格（默认: 900）")
                    .defineInRange("rivenCostBase", 900, 0, Integer.MAX_VALUE);
            rivenCostIncrement = builder
                    .comment("每循环一次增加的价格（默认: 260）")
                    .defineInRange("rivenCostIncrement", 260, 0, Integer.MAX_VALUE);
            rivenCostMaxIncrements = builder
                    .comment("价格增量最多叠加的次数，达到后价格固定在上限（默认: 10）")
                    .defineInRange("rivenCostMaxIncrements", 10, 0, 1000);
            rivenCostCap = builder
                    .comment("单次循环价格的上限，锁定翻倍发生在上限之后（默认: 3500）")
                    .defineInRange("rivenCostCap", 3500, 1, Integer.MAX_VALUE);
            rivenMaxLocks = builder
                    .comment("最多可同时锁定的词条数，读取时钳制到 1~3（默认: 3）")
                    .defineInRange("rivenMaxLocks", 3, 1, 99);
            builder.pop();

            
            builder.comment("融合容器战利品生成配置").push("fusion_vessel_loot");
            fusionVesselNetherMin = builder
                    .comment("下界要塞/堡垒遗迹中融合容器包含的内融核心最小数量（默认: 10000）")
                    .defineInRange("netherMin", 10000, 1, Integer.MAX_VALUE);
            fusionVesselNetherMax = builder
                    .comment("下界要塞/堡垒遗迹中融合容器包含的内融核心最大数量（默认: 22760）")
                    .defineInRange("netherMax", 22760, 1, Integer.MAX_VALUE);
            fusionVesselEndMin = builder
                    .comment("末地城中融合容器包含的内融核心最小数量（默认: 10000）")
                    .defineInRange("endMin", 10000, 1, Integer.MAX_VALUE);
            fusionVesselEndMax = builder
                    .comment("末地城中融合容器包含的内融核心最大数量（默认: 55520）")
                    .defineInRange("endMax", 55520, 1, Integer.MAX_VALUE);
            fusionVesselNetherChance = builder
                    .comment("下界要塞/堡垒遗迹中出现融合容器的几率（0~1，默认: 0.05 = 5%）")
                    .defineInRange("netherChance", 0.05, 0.0, 1.0);
            fusionVesselEndChance = builder
                    .comment("末地城战利品箱中出现融合容器的几率（0~1，默认: 0.05 = 5%）")
                    .defineInRange("endChance", 0.05, 0.0, 1.0);
            builder.pop();

            builder.comment("泰辛工作台商店配置").push("teshin_shop");
            shopCurrencyItem = builder
                    .comment("商店货币物品的注册名（默认: minecraft:netherite_scrap = 下界合金碎片）。",
                            "改成别的物品后，商品价格数字不变，只是扣取的物品换成它；显示名同样取该物品自身的译名。",
                            "写不存在或未注册的物品名时按默认的下界合金碎片处理。")
                    .define("currencyItem", "minecraft:netherite_scrap");
            builder.pop();
        }
    }
    
    public static void registerConfigs() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, COMMON_SPEC);
    }

    /** 配置载入/重载后重建派生数据。只认 COMMON，避免 CLIENT/SERVER 事件触发无谓重建。 */
    public static void onConfigChanged(ModConfigEvent event) {
        if (event.getConfig().getSpec() != COMMON_SPEC) {
            return;
        }
        reloadDerivedData();
        LOGGER.debug("[TCC] COMMON 配置已{}，派生数据已重建", event instanceof ModConfigEvent.Reloading ? "重载" : "载入");
    }

    /**
     * 重建依赖配置的数据：饰品互斥表、效果保护开关。
     * 效果数值不在这里，它们在各自 effect 的 VALUE_PER_LEVEL 里（注册期读不到配置）。
     */
    public static void reloadDerivedData() {
        BaseCurioItem.reloadConflicts();
        TccEffectGuard.setMapGuardFromConfig();
    }

    /** 客户端收到服务端配置后调用：写盘并让配置立即生效。失败时保留本地配置。 */
    public static void applySyncedConfig(String toml) {
        ModConfig config = findCommonConfig();
        if (config == null || !(config.getConfigData() instanceof CommentedFileConfig fileConfig)) {
            return;
        }
        try {
            Files.writeString(fileConfig.getNioPath(), toml, StandardCharsets.UTF_8);
            fileConfig.load();
            COMMON_SPEC.acceptConfig(fileConfig);
            // acceptConfig 不会触发 ModConfigEvent，依赖配置的静态数据需要显式重建
            reloadDerivedData();
            LOGGER.debug("[TCC] 已应用服务端下发的 COMMON 配置，派生数据已重建");
        } catch (Exception e) {
            // 同步失败时保持本地配置
            LOGGER.debug("[TCC] 应用服务端下发的 COMMON 配置失败，保留本地配置", e);
        }
    }

    /** 取出本 mod 的 COMMON 配置，客户端同步时用它定位配置文件。 */
    private static ModConfig findCommonConfig() {
        Set<ModConfig> configs = ConfigTracker.INSTANCE.configSets().get(ModConfig.Type.COMMON);
        if (configs == null) {
            return null;
        }
        for (ModConfig config : configs) {
            if (TaczCurios.MODID.equals(config.getModId())) {
                return config;
            }
        }
        return null;
    }
}

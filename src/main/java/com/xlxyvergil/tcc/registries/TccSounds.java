package com.xlxyvergil.tcc.registries;

import com.xlxyvergil.tcc.TaczCurios;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class TccSounds {

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, TaczCurios.MODID);

    public static final RegistryObject<SoundEvent> PADO_DOOR_EASTER_EGG_CRY = SOUND_EVENTS.register(
            "pado_door_easter_egg.cry",
            () -> SoundEvent.createVariableRangeEvent(
                    new ResourceLocation(TaczCurios.MODID, "pado_door_easter_egg.cry")));
}

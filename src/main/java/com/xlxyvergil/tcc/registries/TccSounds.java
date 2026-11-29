package com.xlxyvergil.tcc.registries;

import com.xlxyvergil.tcc.TaczCurios;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class TccSounds {

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, TaczCurios.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> PADO_DOOR_EASTER_EGG_CRY = SOUND_EVENTS.register(
            "pado_door_easter_egg.cry",
            () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(TaczCurios.MODID, "pado_door_easter_egg.cry")));
}

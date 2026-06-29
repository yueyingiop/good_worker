package com.yueyingiop.goodworker.sound;

import com.yueyingiop.goodworker.GoodWorker;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class RegistrySounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = 
        DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, GoodWorker.MODID);

    public static final RegistryObject<SoundEvent> MIAO = 
        SOUND_EVENTS.register(
            "miao", 
            () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(GoodWorker.MODID, "miao")
            )
        );

    public static final RegistryObject<SoundEvent> FLARE = 
        SOUND_EVENTS.register(
            "flare", 
            () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(GoodWorker.MODID, "flare")
            )
        );
}

package com.yueyingiop.goodworker.handler;

import com.yueyingiop.goodworker.Config;
import com.yueyingiop.goodworker.GoodWorker;
import com.yueyingiop.goodworker.sound.RegistrySounds;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GoodWorker.MODID, value = Dist.CLIENT)
public class SunEventHandler {
    public static boolean isThunderSun = false;
    private static boolean musicPlayed = false;
    private static int lastDay = -1;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (!Config.FLARE.get()) return; 
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        ClientLevel level = mc.level;
        long dayTime = level.getDayTime();
        int currentDay = (int) (dayTime / 24000L);    // 游戏天数
        boolean isSunrise = (dayTime % 24000L) >= 23000 && (dayTime % 24000L) < 24000; // 接近日出

        // 新的一天开始时（日出瞬间）随机一次概率
        if (isSunrise && currentDay != lastDay) {
            lastDay = currentDay;
            // 1/13 概率开启耀斑彩蛋
            isThunderSun = level.random.nextInt(13) == 0;
            musicPlayed = false;  // 重置音乐播放标记
        }

        // 播放音乐
        if (isThunderSun && !musicPlayed && isSunrise) {
            playFlareMusic(mc);
            musicPlayed = true;
        }
    }

    private static void playFlareMusic(Minecraft mc) {
        // 播放自定义音乐（耀斑）
        mc.getMusicManager().stopPlaying();
        mc.getSoundManager().play(SimpleSoundInstance.forMusic(RegistrySounds.FLARE.get()));
    }

}

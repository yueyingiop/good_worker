package com.yueyingiop.goodworker.network;

import com.yueyingiop.goodworker.GoodWorker;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class RegistryNetwork {
    public static final String NETWORK_VERSION = "1.0";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        ResourceLocation.fromNamespaceAndPath(GoodWorker.MODID, "main"),
        () -> NETWORK_VERSION,
        NETWORK_VERSION::equals,
        NETWORK_VERSION::equals
    );


    public static void registerNetwork() {
        int id = 0;
        CHANNEL.registerMessage(
            id++, 
            ScrollChestPacket.class,
            ScrollChestPacket::encode, 
            ScrollChestPacket::decode, 
            ScrollChestPacket::handle
        );
        CHANNEL.registerMessage(
            id++, 
            RequestNearbyChestsPacket.class,
            RequestNearbyChestsPacket::encode, 
            RequestNearbyChestsPacket::decode, 
            RequestNearbyChestsPacket::handle
        );
        CHANNEL.registerMessage(
            id++, 
            NearbyChestsDataPacket.class,
            NearbyChestsDataPacket::encode, 
            NearbyChestsDataPacket::decode, 
            NearbyChestsDataPacket::handle
        );
        CHANNEL.registerMessage(
            id++, 
            ChestPopupClickPacket.class, 
            ChestPopupClickPacket::encode, 
            ChestPopupClickPacket::decode, 
            ChestPopupClickPacket::handle
        );
        CHANNEL.registerMessage(
            id++, 
            ChestPopupSyncPacket.class, 
            ChestPopupSyncPacket::encode, 
            ChestPopupSyncPacket::decode, 
            ChestPopupSyncPacket::handle
        );
    }
}

package net.kogasachan.kogasa_addiction.network;

import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class PacketHandler {
    private static final String PROTOCOL_VERSION = "6";

    public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(KogasaAddiction.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int packetId = 0;

    public static void register() {
        INSTANCE.messageBuilder(ScreenshotTakenPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ScreenshotTakenPacket::encode)
                .decoder(ScreenshotTakenPacket::new)
                .consumerMainThread(ScreenshotTakenPacket::handle)
                .add();

        INSTANCE.messageBuilder(TenshiAbilityPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(TenshiAbilityPacket::encode)
                .decoder(TenshiAbilityPacket::new)
                .consumerMainThread(TenshiAbilityPacket::handle)
                .add();

        INSTANCE.messageBuilder(TenshiBeaconBlockReplacementPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(TenshiBeaconBlockReplacementPacket::encode)
                .decoder(TenshiBeaconBlockReplacementPacket::new)
                .consumerMainThread(TenshiBeaconBlockReplacementPacket::handle)
                .add();

        INSTANCE.messageBuilder(KeyStatePacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(KeyStatePacket::encode)
                .decoder(KeyStatePacket::new)
                .consumerMainThread(KeyStatePacket::handle)
                .add();

        INSTANCE.messageBuilder(TimestopPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(TimestopPacket::encode)
                .decoder(TimestopPacket::new)
                .consumerMainThread(TimestopPacket::handle)
                .add();

        INSTANCE.messageBuilder(TimestopStatePacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(TimestopStatePacket::encode)
                .decoder(TimestopStatePacket::new)
                .consumerMainThread(TimestopStatePacket::handle)
                .add();

        INSTANCE.messageBuilder(ConfigSyncPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ConfigSyncPacket::encode)
                .decoder(ConfigSyncPacket::new)
                .consumerMainThread(ConfigSyncPacket::handle)
                .add();

        INSTANCE.messageBuilder(HeldItemSyncPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(HeldItemSyncPacket::encode)
                .decoder(HeldItemSyncPacket::new)
                .consumerMainThread(HeldItemSyncPacket::handle)
                .add();

        INSTANCE.messageBuilder(HisouSyncPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(HisouSyncPacket::encode)
                .decoder(HisouSyncPacket::new)
                .consumerMainThread(HisouSyncPacket::handle)
                .add();

        INSTANCE.messageBuilder(AttackModeTogglePacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(AttackModeTogglePacket::encode)
                .decoder(AttackModeTogglePacket::new)
                .consumerMainThread(AttackModeTogglePacket::handle)
                .add();

        INSTANCE.messageBuilder(AttackModeAttackPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(AttackModeAttackPacket::encode)
                .decoder(AttackModeAttackPacket::new)
                .consumerMainThread(AttackModeAttackPacket::handle)
                .add();

        INSTANCE.messageBuilder(AttackModeSyncPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(AttackModeSyncPacket::encode)
                .decoder(AttackModeSyncPacket::new)
                .consumerMainThread(AttackModeSyncPacket::handle)
                .add();

    }
}
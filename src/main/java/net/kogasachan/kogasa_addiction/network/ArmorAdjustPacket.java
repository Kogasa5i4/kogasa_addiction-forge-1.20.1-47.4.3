package net.kogasachan.kogasa_addiction.network;

import net.kogasachan.kogasa_addiction.item.specialization.KogasaArmorSettings;
import net.kogasachan.kogasa_addiction.item.specialization.KogasaSpecialization;
import net.kogasachan.kogasa_addiction.item.specialization.KogasaSpecializations;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** 客户端按 H/J/K 后，对已穿戴的对应护甲做调整。 */
public class ArmorAdjustPacket {

    private final int action;
    private final int containerId;
    private final int slotIndex;

    public ArmorAdjustPacket(int action, int containerId, int slotIndex) {
        this.action = action;
        this.containerId = containerId;
        this.slotIndex = slotIndex;
    }

    public ArmorAdjustPacket(FriendlyByteBuf buf) {
        this.action = buf.readVarInt();
        this.containerId = buf.readVarInt();
        this.slotIndex = buf.readVarInt();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(action);
        buf.writeVarInt(containerId);
        buf.writeVarInt(slotIndex);
    }

    public static void handle(ArmorAdjustPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player != null) {
                apply(player, msg.action, msg.containerId, msg.slotIndex);
            }
        });
        ctx.setPacketHandled(true);
    }

    private static void apply(ServerPlayer player, int action, int containerId, int slotIndex) {
        // 已取消“光标指向物品”的判定，只处理已穿戴护甲。
        ItemStack stack = player.getItemBySlot(switch (action) {
            case 0 -> net.minecraft.world.entity.EquipmentSlot.HEAD;
            case 1 -> net.minecraft.world.entity.EquipmentSlot.LEGS;
            case 2 -> net.minecraft.world.entity.EquipmentSlot.FEET;
            default -> net.minecraft.world.entity.EquipmentSlot.MAINHAND;
        });

        KogasaSpecialization specialization = KogasaSpecializations.specialization(stack);
        if (specialization == null) return;

        switch (action) {
            case 0 -> {
                if (specialization != KogasaSpecialization.GOGGLES) return;
                int effect = KogasaArmorSettings.cycleKogasaGogglesEffect(stack);
                player.displayClientMessage(Component.translatable(
                        "message.kogasa_addiction.kogasa_goggles.effect",
                        Component.translatable(KogasaArmorSettings.gogglesEffectKey(effect))), true);
            }
            case 1 -> {
                if (specialization != KogasaSpecialization.PANTS) return;
                boolean enabled = KogasaArmorSettings.toggleOutfitFlight(stack);
                boolean fullGrowth = net.kogasachan.kogasa_addiction.util.KogasaEquipmentData
                        .getGrowth(stack) >= net.kogasachan.kogasa_addiction.Config.MAX_GROWTH.get();
                if (enabled && fullGrowth) {
                    player.getAbilities().mayfly = true;
                    player.onUpdateAbilities();
                } else if (!enabled && !player.getAbilities().instabuild) {
                    player.getAbilities().mayfly = false;
                    player.getAbilities().flying = false;
                    player.onUpdateAbilities();
                }
                player.displayClientMessage(Component.translatable(
                        "message.kogasa_addiction.reimu_shrine_maiden_outfit.flight",
                        Component.translatable(enabled ? "tooltip.kogasa_addiction.on"
                                : "tooltip.kogasa_addiction.off")), true);
            }
            case 2 -> {
                if (specialization != KogasaSpecialization.GETA) return;
                int stage = KogasaArmorSettings.cycleAyaGetaLevel(stack);
                player.displayClientMessage(Component.translatable(
                        "message.kogasa_addiction.aya_geta.level",
                        stage == 0 ? Component.translatable("tooltip.kogasa_addiction.off")
                                : Component.literal(String.valueOf(stage))), true);
            }
            default -> {
                return;
            }
        }

        player.inventoryMenu.broadcastChanges();
    }
}

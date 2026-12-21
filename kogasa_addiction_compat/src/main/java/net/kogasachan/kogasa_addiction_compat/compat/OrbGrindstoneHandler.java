package net.kogasachan.kogasa_addiction_compat.compat;

import net.kogasachan.kogasa_addiction.util.KogasaOrbs;
import net.kogasachan.kogasa_addiction_compat.KogasaCompatAddon;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.GrindstoneEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Grindstone disenchanting for upgrade orbs: every orb turns into one Rainbow
 * Crystal, with no experience. Only orb inputs are handled here; any other
 * combination falls through to vanilla. Stacks that would exceed one output
 * stack are left to vanilla (which shows no result), so no orb can be voided.
 */
@Mod.EventBusSubscriber(modid = KogasaCompatAddon.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class OrbGrindstoneHandler {

    private OrbGrindstoneHandler() {
    }

    @SubscribeEvent
    public static void onPlaceItem(GrindstoneEvent.OnPlaceItem event) {
        ItemStack top = event.getTopItem();
        ItemStack bottom = event.getBottomItem();
        boolean topOrb = KogasaOrbs.isOrb(top);
        boolean bottomOrb = KogasaOrbs.isOrb(bottom);

        // An orb mixed with anything else is not a valid grindstone use. Cancel instead
        // of letting vanilla disenchant the other item and silently destroy the orb.
        if ((topOrb || bottomOrb) && (!top.isEmpty() && !topOrb || !bottom.isEmpty() && !bottomOrb)) {
            event.setCanceled(true);
            return;
        }

        int count = (topOrb ? top.getCount() : 0) + (bottomOrb ? bottom.getCount() : 0);
        if (count <= 0) return;
        // More than one output stack cannot be displayed. Show no result rather than
        // consuming the inputs; players can split the stacks and retry.
        if (count > 64) {
            event.setCanceled(true);
            return;
        }

        event.setOutput(new ItemStack(CompatRegistry.RAINBOW_CRYSTAL.get(), count));
        event.setXp(0);
    }
}

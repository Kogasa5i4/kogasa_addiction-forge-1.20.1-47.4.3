package net.kogasachan.kogasa_addiction_compat.compat.slashblade;

import net.kogasachan.kogasa_addiction_compat.compat.BlankEquipmentItems;

/** 条件注册：只在 SlashBlade 存在时加载。 */
public final class SlashbladeBlankItems {

    private SlashbladeBlankItems() {
    }

    public static void register() {
        BlankEquipmentItems.BLANK_SLASHBLADE =
                BlankEquipmentItems.BLADES.register("blank_slashblade", BlankSlashbladeItem::new);
    }
}

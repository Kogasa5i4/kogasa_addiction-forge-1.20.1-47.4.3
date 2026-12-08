package net.kogasachan.kogasa_addiction_compat.compat.tacz;

import net.kogasachan.kogasa_addiction_compat.compat.BlankEquipmentItems;

/** 条件注册：只在 TaCZ 存在时加载。 */
public final class TaczBlankItems {

    private TaczBlankItems() {
    }

    public static void register() {
        BlankEquipmentItems.BLANK_GUN = BlankEquipmentItems.GUNS.register("blank_gun", BlankGunItem::new);
    }
}

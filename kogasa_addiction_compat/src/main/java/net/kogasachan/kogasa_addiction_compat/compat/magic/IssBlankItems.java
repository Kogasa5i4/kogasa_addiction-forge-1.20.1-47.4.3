package net.kogasachan.kogasa_addiction_compat.compat.magic;

import net.kogasachan.kogasa_addiction_compat.compat.BlankEquipmentItems;

/** 条件注册：只在 Iron's Spells n Spellbooks 存在时加载。 */
public final class IssBlankItems {

    private IssBlankItems() {
    }

    public static void register() {
        BlankEquipmentItems.BLANK_STAFF =
                BlankEquipmentItems.STAFFS.register("blank_staff", BlankStaffItem::new);
        BlankEquipmentItems.BLANK_SPELLBOOK =
                BlankEquipmentItems.SPELLBOOKS.register("blank_spellbook", BlankSpellbookItem::new);
    }
}

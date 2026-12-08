package net.kogasachan.kogasa_addiction_compat.datagen;

import net.kogasachan.kogasa_addiction_compat.KogasaCompatAddon;
import net.kogasachan.kogasa_addiction_compat.compat.BlankEquipmentItems;
import net.kogasachan.kogasa_addiction_compat.compat.CompatRegistry;
import net.minecraft.data.PackOutput;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;

/**
 * 物品模型（彩虹水晶、兼容手册）。
 */
public class ModItemModelProvider extends ItemModelProvider {

    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, KogasaCompatAddon.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        basicItem(CompatRegistry.RAINBOW_CRYSTAL.get());
        basicItem(CompatRegistry.EQUIPMENT_BLUEPRINT.get());

        if (BlankEquipmentItems.present(BlankEquipmentItems.BLANK_GUN)) {
            withExistingParent("blank_gun", net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("tacz", "item/modern_kinetic_gun"));
        }
        if (BlankEquipmentItems.present(BlankEquipmentItems.BLANK_SLASHBLADE)) {
            withExistingParent("blank_slashblade", net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slashblade", "item/slashblade"));
        }
        if (BlankEquipmentItems.present(BlankEquipmentItems.BLANK_STAFF)) {
            withExistingParent("blank_staff", net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "item/graybeard_staff"));
        }
        if (BlankEquipmentItems.present(BlankEquipmentItems.BLANK_SPELLBOOK)) {
            withExistingParent("blank_spellbook", net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "item/copper_spell_book"));
        }
    }
}

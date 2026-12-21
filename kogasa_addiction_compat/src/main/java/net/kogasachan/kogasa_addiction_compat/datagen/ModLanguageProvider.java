package net.kogasachan.kogasa_addiction_compat.datagen;

import net.kogasachan.kogasa_addiction_compat.KogasaCompatAddon;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.LanguageProvider;

/**
 * 语言文件（en_us / zh_cn 各一份）。
 * {@code zh} 为 true 时写入中文文本，否则写英文。
 */
public class ModLanguageProvider extends LanguageProvider {

    private final boolean zh;

    public ModLanguageProvider(PackOutput output, String locale, boolean zh) {
        super(output, KogasaCompatAddon.MODID, locale);
        this.zh = zh;
    }

    @Override
    protected void addTranslations() {
        if (zh) {
            add("item.kogasa_addiction_compat.rainbow_crystal", "彩虹水晶");
            add("item.kogasa_addiction_compat.equipment_blueprint", "空白装备蓝图");
            add("item.kogasa_addiction_compat.blank_gun", "空白之枪");
            add("item.kogasa_addiction_compat.blank_slashblade", "空白之刀");
            add("item.kogasa_addiction_compat.blank_staff", "空白之杖");
            add("item.kogasa_addiction_compat.blank_spellbook", "空白之书");
            add("tooltip.kogasa_addiction_compat.blank", "默认兼容空白装备：对应基础装备 + 小伞锭合成。");
            add("item.kogasa_addiction_compat.equipment_blueprint.named", "装备蓝图：%s");
            add("tooltip.kogasa_addiction_compat.equipment_blueprint.blank", "空白蓝图：与目标装备在铁砧中合成以写入目标物品");
            add("tooltip.kogasa_addiction_compat.equipment_blueprint.target", "目标装备：%s");
            add("tooltip.kogasa_addiction_compat.equipment_blueprint.usage", "主模组非专业化装备放左、蓝图放右，在铁砧中合成会直接得到目标物品，并继承原装备的成长与能力数据");
            add("tooltip.kogasa_addiction_compat.mimic", "模仿物品：%s");
            add("block.kogasa_addiction_compat.rainbow_ore", "彩虹矿石");
            add("block.kogasa_addiction_compat.ancient_debris_mimic", "远古残骸");
            add("item.kogasa_addiction_compat.ancient_debris_mimic", "远古残骸（？）");
            add("item.kogasa_addiction_compat.rainbow_crystal.tooltip2", "§8丢进熔岩/熔岩炼药锅可转化为随机能力锭");
            add("book.kogasa_addiction_compat.manual.name", "Kogasa Addiction: Compat 手册");
            add("book.kogasa_addiction_compat.entry.blank_equipment.name", "空白兼容装备");
            add("book.kogasa_addiction_compat.entry.blank_equipment.page1", "当对应模组存在时，兼容附属会注册四种空白装备：空白之枪（TaCZ）、空白之刀（SlashBlade）、空白之杖与空白之书（Iron's Spells）。$(br2)空白之枪使用格洛克 17 手枪，空白之刀使用无铭「无名」，空白之杖使用长者手杖，空白之书使用 5 格法术书模板（外观与模型取自初学者日志）：直接继承对应 mod 的物品类，模型、贴图与基础属性都来自这些默认物品。");
            add("book.kogasa_addiction_compat.entry.blank_equipment.page2", "合成：$(br)$(li)空白之枪 = 格洛克 17 + 小伞锭$(li)空白之刀 = 无铭「无名」 + 小伞锭$(li)空白之杖 = 长者手杖 + 小伞锭$(li)空白之书 = 初学者日志 + 小伞锭$(br2)配方中的目标物品会显示 NBT，但匹配时不要求 NBT 完全一致。对应模组未加载时，物品与配方都不会注册。");
            add("book.kogasa_addiction_compat.entry.blank_equipment.page3", "空白装备直接继承对应 mod 的真实物品类，属于本模组原生装备，因而会正常获得 TaCZ / SlashBlade / Iron's Spells 的模型、渲染器与使用逻辑。它们也实现 IKogasaEquipment，原生属性与吸收/成长带来的属性会统一合并到同一套属性行。");
            add("book.kogasa_addiction_compat.manual.landing", "这个附属让成长、强化、封印与属性机制可以作用到其他模组的工具、武器与护甲上；兼容总开关默认关闭，开启后可作用于白名单装备。空白装备属于本模组原生装备，始终可用；用蓝图模仿得到的装备带兼容标记，也不受总开关影响。");
            add("book.kogasa_addiction_compat.category.compat.name", "兼容机制");
            add("book.kogasa_addiction_compat.category.compat.desc", "兼容总开关、蓝图模仿、彩虹水晶与升级宝珠联动。");
            add("book.kogasa_addiction_compat.entry.overview.name", "兼容是怎么生效的");
            add("book.kogasa_addiction_compat.entry.overview.page1", "兼容总开关在配置文件 $(6)compat.enableCompatEquipment$(0)，默认关闭。关闭时只对本模组原生装备（含空白装备）生效；开启后，以下白名单物品才会应用本模组机制：$(li)本模组自己的装备；$(li)数据包写进 $(6)#kogasa_addiction_compat:compatible$(0) 标签的物品。$(br2)用蓝图模仿得到的装备带兼容标记，始终生效、不受总开关影响。没有继承原版武器/工具基类的通用装备，可以用 $(6)compat.genericEquipment$(0) 列表放行。");
            add("book.kogasa_addiction_compat.entry.overview.page2", "蓝图模仿：$(br)$(li)空白蓝图 + 目标装备（铁砧，左蓝图右目标）→ 写入目标的蓝图$(br)$(li)本模组非专业化装备 + 带目标的蓝图 → 得到目标装备本身$(br2)产物保留目标物品的模型、属性与使用逻辑，同时继承原装备的成长值、强化与能力 NBT，并打上兼容标记。再次与另一张蓝图合成时只替换目标物品，仍然沿用最初装备的数据。");
            add("book.kogasa_addiction_compat.entry.overview.page3", "模仿产物就是目标物品本身：外观、耐久与使用行为由目标物品决定，属性以目标物品的原生属性为底，再叠加本模组的成长/强化增量；成长与能力行由兼容层接管。空白装备则把原生与吸收带来的属性统一合并。");
            add("book.kogasa_addiction_compat.entry.rainbow_crystal.name", "彩虹矿石与彩虹水晶");
            add("book.kogasa_addiction_compat.entry.rainbow_crystal.page1", "彩虹矿石只在高空生成（Y 坐标 128 以上），外观和生成方式参考铁矿石，挖掘需要石镐或更好。破坏后用精准采集会掉落矿石本体，否则掉落 1 个彩虹水晶。");
            add("book.kogasa_addiction_compat.entry.rainbow_crystal.page2", "把彩虹水晶丢进$(6)熔岩$(0)或$(6)熔岩炼药锅$(0)，会按配置概率（默认 100%%）转化为随机一种能力锭。$(br2)转化概率与开关在 $(6)rainbow$(0) 配置段里。");
            add("book.kogasa_addiction_compat.entry.upgrade_orb.name", "升级宝珠的附属联动");
            add("book.kogasa_addiction_compat.entry.upgrade_orb.page1", "兼容附属为升级宝珠增加了砂轮回收与药水宝珠：$(li)$(6)砂轮$(0)：仅放入升级宝珠（总数不超过 64），每颗会变成 1 颗彩虹水晶；混入其它物品或数量超过 64 时会取消。$(li)$(6)药水宝珠$(0)：用 1 颗彩虹水晶和 1 瓶带有效果的药水（普通、喷溅或滞留均可）无序合成。$(br2)药水宝珠不带属性，也没有百分比；其效果按滞留药水折算时长，即原时长除以 4，即时效果仍保持即时。$(br2)药水宝珠同样要在铁砧中吸收，并占用一次强化次数。");
            add("book.kogasa_addiction_compat.entry.upgrade_orb.page2", "药水宝珠被吸收后会随对应装备触发：$(li)$(6)武器$(0)：主手直接命中目标时，对目标施加全部效果。$(li)$(6)工具$(0)：破坏方块后，对自己施加全部效果。$(li)$(6)护甲$(0)：自动维持效果；当剩余时间低于阈值（最长 10 秒与总时长一半中的较小者）时补满。$(br2)触发时会按所施加效果的时长消耗装备耐久：约每 10 秒消耗 1 点，最少 1 点。护甲只在需要续时并成功获得效果时消耗耐久；瞬时效果不会由护甲触发。$(br2)药水效果同样会列在装备的“宝珠效果：”提示中。");
            add("tooltip.kogasa_addiction_compat.potion_orb.trigger", "攻击时赋予受击者，挖掘方块后赋予自己；作为盔甲穿戴时，效果剩余不足 10 秒会消耗耐久续满");
            add("tooltip.kogasa_addiction_compat.potion_orb.cost", "每次触发按效果的持续秒数 / 10 消耗耐久（不足 1 点按 1 点计）");
        } else {
            add("item.kogasa_addiction_compat.rainbow_crystal", "Rainbow Crystal");
            add("item.kogasa_addiction_compat.equipment_blueprint", "Blank Equipment Blueprint");
            add("item.kogasa_addiction_compat.blank_gun", "Blank Gun");
            add("item.kogasa_addiction_compat.blank_slashblade", "Blank Blade");
            add("item.kogasa_addiction_compat.blank_staff", "Blank Staff");
            add("item.kogasa_addiction_compat.blank_spellbook", "Blank Spellbook");
            add("tooltip.kogasa_addiction_compat.blank", "Default-compatible blank equipment: craft from the matching base item and a Kogasa Ingot.");
            add("item.kogasa_addiction_compat.equipment_blueprint.named", "Equipment Blueprint: %s");
            add("tooltip.kogasa_addiction_compat.equipment_blueprint.blank", "Blank blueprint: combine with target equipment in an anvil to store its ID");
            add("tooltip.kogasa_addiction_compat.equipment_blueprint.target", "Target equipment: %s");
            add("tooltip.kogasa_addiction_compat.equipment_blueprint.usage", "Put Kogasa non-specialized equipment on the left and the blueprint on the right in an anvil to get the target item with the source equipment's data");
            add("tooltip.kogasa_addiction_compat.mimic", "Mimic of: %s");
            add("block.kogasa_addiction_compat.rainbow_ore", "Rainbow Ore");
            add("block.kogasa_addiction_compat.ancient_debris_mimic", "Ancient Debris");
            add("item.kogasa_addiction_compat.ancient_debris_mimic", "Ancient Debris (?)");
            add("item.kogasa_addiction_compat.rainbow_crystal.tooltip2", "§8Drop into lava / lava cauldron to convert into a random ability ingot");
            add("book.kogasa_addiction_compat.manual.name", "Kogasa Addiction: Compat Manual");
            add("book.kogasa_addiction_compat.entry.blank_equipment.name", "Blank Compat Equipment");
            add("book.kogasa_addiction_compat.entry.blank_equipment.page1", "When the matching mod is present, the compat addon registers four blank items: Blank Gun (TaCZ), Blank Blade (SlashBlade), Blank Staff and Blank Spellbook (Iron's Spells).$(br2)Blank Gun uses the Glock 17, Blank Blade uses Anonymity -Nameless-, Blank Staff uses the Graybeard Staff, and Blank Spellbook uses a 5-slot spellbook template (model/texture from the Copper Spell Book). They directly extend the corresponding mod item class, inheriting its model, texture and base attributes.");
            add("book.kogasa_addiction_compat.entry.blank_equipment.page2", "Recipes:$(br)$(li)Blank Gun = Glock 17 + Kogasa Ingot$(li)Blank Blade = Anonymity -Nameless- + Kogasa Ingot$(li)Blank Staff = Graybeard Staff + Kogasa Ingot$(li)Blank Spellbook = Copper Spell Book + Kogasa Ingot$(br2)The recipe displays the target item's NBT but does not require an exact NBT match. If the matching mod is not loaded, the item and recipe are not registered.");
            add("book.kogasa_addiction_compat.entry.blank_equipment.page3", "Blank equipment directly extends the matching mod item class and counts as native Kogasa equipment, so it keeps the native TaCZ / SlashBlade / Iron's Spells model, renderer and use logic. It also implements IKogasaEquipment, so native and absorbed/growth attributes are merged into one set of attribute lines.");
            add("book.kogasa_addiction_compat.manual.landing", "This addon lets growth, reinforcement, sealing and attribute mechanics apply to other mods' tools, weapons and armor. The master switch is off by default; when enabled it applies to whitelisted equipment. Blank equipment is native Kogasa equipment and always works; blueprint mimics carry a compat marker and always work too.");
            add("book.kogasa_addiction_compat.category.compat.name", "Compatibility");
            add("book.kogasa_addiction_compat.category.compat.desc", "Master switch, blueprint mimics, the rainbow crystal and upgrade orb features.");
            add("book.kogasa_addiction_compat.entry.overview.name", "How compatibility works");
            add("book.kogasa_addiction_compat.entry.overview.page1", "The master switch is $(6)compat.enableCompatEquipment$(0) (disabled by default). When disabled, only native Kogasa equipment (including blank equipment) is affected. When enabled, these whitelisted items get Kogasa mechanics: $(li)Kogasa's own equipment; $(li)items added to the $(6)#kogasa_addiction_compat:compatible$(0) item tag by a datapack.$(br2)Blueprint mimics carry a compat marker and always work, regardless of the switch. Items without a vanilla weapon/tool base class can be allowed through the $(6)compat.genericEquipment$(0) list.");
            add("book.kogasa_addiction_compat.entry.overview.page2", "Blueprint mimic:$(br)$(li)Blank blueprint + target equipment (anvil, blueprint left / target right) -> blueprint storing the target$(br)$(li)Kogasa non-specialized equipment + blueprint -> the target item itself$(br2)The result keeps the target item's model, attributes and use logic, while inheriting the source equipment's growth, reinforcement and ability NBT and a compat marker. Applying another blueprint only replaces the target item and keeps the original source data.");
            add("book.kogasa_addiction_compat.entry.overview.page3", "A mimic result is the target item itself: appearance, durability and use behavior come from the target item. Its native attributes form the base, with Kogasa growth/reinforcement deltas on top; growth and ability lines are handled by the compat layer. Blank equipment merges native and absorbed attributes into one set.");
            add("book.kogasa_addiction_compat.entry.rainbow_crystal.name", "Rainbow Ore & Crystal");
            add("book.kogasa_addiction_compat.entry.rainbow_crystal.page1", "Rainbow ore only generates high up (above Y 128), following iron ore's style, and needs a stone pickaxe or better. Without silk touch it drops 1 rainbow crystal.");
            add("book.kogasa_addiction_compat.entry.rainbow_crystal.page2", "Drop a rainbow crystal into $(6)lava$(0) or a $(6)lava cauldron$(0) to convert it into a random ability ingot, with a configurable chance (100%% by default).$(br2)See the $(6)rainbow$(0) config section.");
            add("book.kogasa_addiction_compat.entry.upgrade_orb.name", "Upgrade Orbs: Add-on Features");
            add("book.kogasa_addiction_compat.entry.upgrade_orb.page1", "The compat add-on adds grindstone recycling and potion orbs to Upgrade Orbs:$(li)$(6)Grindstone$(0): put only Upgrade Orbs into it (up to 64 total) and each one becomes a Rainbow Crystal; mixing other items or exceeding 64 cancels this.$(li)$(6)Potion orbs$(0): craft one Rainbow Crystal with one effect-bearing potion (regular, splash, or lingering) in any order.$(br2)Potion orbs have no attribute and no percentage. Their effects use lingering-potion duration, i.e. the original duration divided by four; instant effects remain instant.$(br2)Like any orb, a potion orb must be absorbed in an anvil and uses one reinforcement count.");
            add("book.kogasa_addiction_compat.entry.upgrade_orb.page2", "Once absorbed, a potion orb triggers with the equipment:$(li)$(6)Weapons$(0): direct main-hand hits apply all effects to the target.$(li)$(6)Tools$(0): breaking a block applies all effects to you.$(li)$(6)Armor$(0): effects are kept active and refreshed when their remaining time falls below the lower of 10 seconds or half the full duration.$(br2)Triggering consumes durability according to the effects' durations: about 1 durability per 10 seconds (at least 1). Armor only spends durability when it actually refreshes an effect; instant effects are not triggered by armor.$(br2)Potion effects are also listed under “Orb effects:” on the equipment tooltip.");
            add("tooltip.kogasa_addiction_compat.potion_orb.trigger", "On hit: applied to the target. After mining a block: applied to yourself. On worn armor: consumes durability to refresh the effect when under 10 seconds.");
            add("tooltip.kogasa_addiction_compat.potion_orb.cost", "Each trigger consumes durability equal to the effect's duration in seconds / 10 (minimum 1)");
        }
    }
}

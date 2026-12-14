package net.kogasachan.kogasa_addiction.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = KogasaAddiction.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class KeyInit {

    public static final String KEY_CATEGORY = "key.categories.kogasa_addiction";

    public static final KeyMapping TIMESTOP_KEY = new KeyMapping(
            "key.kogasa_addiction.timestop",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_X,
            KEY_CATEGORY
    );

    // ===== tooltip 提示键（默认仍是 Shift / Ctrl / Alt，可在“控制”里改） =====

    public static final KeyMapping TOOLTIP_REINFORCEMENT_KEY = new KeyMapping(
            "key.kogasa_addiction.tooltip_reinforcement",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_LEFT_SHIFT,
            KEY_CATEGORY
    );

    public static final KeyMapping TOOLTIP_GROWTH_KEY = new KeyMapping(
            "key.kogasa_addiction.tooltip_growth",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_LEFT_CONTROL,
            KEY_CATEGORY
    );

    public static final KeyMapping TOOLTIP_ABILITY_KEY = new KeyMapping(
            "key.kogasa_addiction.tooltip_ability",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_LEFT_ALT,
            KEY_CATEGORY
    );

    // ===== 新增功能键 =====

    public static final KeyMapping TOOLTIP_DETAIL_KEY = new KeyMapping(
            "key.kogasa_addiction.tooltip_detail",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_K,
            KEY_CATEGORY
    );

    public static final KeyMapping TOOLTIP_ENCHANT_TOGGLE_KEY = new KeyMapping(
            "key.kogasa_addiction.tooltip_enchant_toggle",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_J,
            KEY_CATEGORY
    );

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(TIMESTOP_KEY);
        event.register(TOOLTIP_REINFORCEMENT_KEY);
        event.register(TOOLTIP_GROWTH_KEY);
        event.register(TOOLTIP_ABILITY_KEY);
        event.register(TOOLTIP_DETAIL_KEY);
        event.register(TOOLTIP_ENCHANT_TOGGLE_KEY);
    }

    /**
     * “按住”检测：普通键直接看 KeyMapping；若绑定的是修饰键，左右两个都算按下，
     * 保持和原版 Shift/Ctrl/Alt 行为一致。
     */
    public static boolean isHolding(KeyMapping mapping) {
        if (mapping.isDown()) {
            return true;
        }
        InputConstants.Key key = mapping.getKey();
        if (key.getType() != InputConstants.Type.KEYSYM) {
            return false;
        }
        long window = Minecraft.getInstance().getWindow().getWindow();
        int code = key.getValue();
        if (code == GLFW.GLFW_KEY_LEFT_SHIFT || code == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            return InputConstants.isKeyDown(window, GLFW.GLFW_KEY_LEFT_SHIFT)
                    || InputConstants.isKeyDown(window, GLFW.GLFW_KEY_RIGHT_SHIFT);
        }
        if (code == GLFW.GLFW_KEY_LEFT_CONTROL || code == GLFW.GLFW_KEY_RIGHT_CONTROL) {
            return InputConstants.isKeyDown(window, GLFW.GLFW_KEY_LEFT_CONTROL)
                    || InputConstants.isKeyDown(window, GLFW.GLFW_KEY_RIGHT_CONTROL);
        }
        if (code == GLFW.GLFW_KEY_LEFT_ALT || code == GLFW.GLFW_KEY_RIGHT_ALT) {
            return InputConstants.isKeyDown(window, GLFW.GLFW_KEY_LEFT_ALT)
                    || InputConstants.isKeyDown(window, GLFW.GLFW_KEY_RIGHT_ALT);
        }
        return false;
    }
}

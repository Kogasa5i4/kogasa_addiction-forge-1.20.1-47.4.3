package net.kogasachan.kogasa_addiction.event.client;

/** 服务端同步到客户端的气质/HUD 数据。 */
public final class HisouClientData {

    public static volatile boolean visible = false;
    public static volatile int temperament = 0;
    public static volatile int max = 100;
    public static volatile int awakeningTicks = 0;
    public static volatile int cooldownTicks = 0;

    private HisouClientData() {
    }

    public static void accept(boolean visible, int temperament, int max,
                              int awakeningTicks, int cooldownTicks) {
        HisouClientData.visible = visible;
        HisouClientData.temperament = temperament;
        HisouClientData.max = Math.max(1, max);
        HisouClientData.awakeningTicks = Math.max(0, awakeningTicks);
        HisouClientData.cooldownTicks = Math.max(0, cooldownTicks);
    }
}

package net.kogasachan.kogasa_addiction.event.client;

/** 客户端侧持有的攻击模式状态，由 S2C 包写入。 */
public final class AttackModeClientData {

    private static volatile boolean attackMode = false;

    private AttackModeClientData() {
    }

    public static boolean isAttackMode() {
        return attackMode;
    }

    public static void accept(boolean active) {
        attackMode = active;
    }

    public static void reset() {
        attackMode = false;
    }
}

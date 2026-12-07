package net.kogasachan.kogasa_addiction.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.kogasachan.kogasa_addiction.Config;
import net.kogasachan.kogasa_addiction.event.common.KogasaHisouHandler;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** {@code /kogasa temperament ...}：读取与调整绯想天衣气质。 */
public final class KogasaHisouCommands {

    private KogasaHisouCommands() {
    }

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        LiteralArgumentBuilder<CommandSourceStack> temperament = Commands.literal("temperament")
                .requires(KogasaCommandSupport.ADMIN);

        temperament.then(Commands.literal("get")
                .executes(ctx -> get(ctx, self(ctx)))
                .then(Commands.argument("target", EntityArgument.player())
                        .executes(ctx -> get(ctx, EntityArgument.getPlayer(ctx, "target")))));

        temperament.then(Commands.literal("set")
                .then(Commands.argument("value", IntegerArgumentType.integer(0, 10000))
                        .executes(ctx -> set(ctx, self(ctx), IntegerArgumentType.getInteger(ctx, "value")))
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> set(ctx, EntityArgument.getPlayer(ctx, "target"),
                                        IntegerArgumentType.getInteger(ctx, "value"))))));

        temperament.then(Commands.literal("add")
                .then(Commands.argument("value", IntegerArgumentType.integer(-10000, 10000))
                        .executes(ctx -> add(ctx, self(ctx), IntegerArgumentType.getInteger(ctx, "value")))
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> add(ctx, EntityArgument.getPlayer(ctx, "target"),
                                        IntegerArgumentType.getInteger(ctx, "value"))))));

        temperament.then(Commands.literal("reset")
                .executes(ctx -> reset(ctx, self(ctx)))
                .then(Commands.argument("target", EntityArgument.player())
                        .executes(ctx -> reset(ctx, EntityArgument.getPlayer(ctx, "target")))));

        root.then(temperament);
    }

    private static ServerPlayer self(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        return ctx.getSource().getPlayerOrException();
    }

    private static int get(CommandContext<CommandSourceStack> ctx, ServerPlayer player) {
        ctx.getSource().sendSuccess(() -> Component.translatable(
                "commands.kogasa_addiction.hisou.get",
                player.getDisplayName(),
                KogasaHisouHandler.getTemperament(player),
                Config.HISOU_TEMPERAMENT_MAX.get()), false);
        return KogasaHisouHandler.getTemperament(player);
    }

    private static int set(CommandContext<CommandSourceStack> ctx, ServerPlayer player, int value) {
        KogasaHisouHandler.setTemperament(player, value);
        int result = KogasaHisouHandler.getTemperament(player);
        ctx.getSource().sendSuccess(() -> Component.translatable(
                "commands.kogasa_addiction.hisou.set",
                player.getDisplayName(), result), false);
        return result;
    }

    private static int add(CommandContext<CommandSourceStack> ctx, ServerPlayer player, int amount) {
        KogasaHisouHandler.setTemperament(player,
                KogasaHisouHandler.getTemperament(player) + amount);
        int result = KogasaHisouHandler.getTemperament(player);
        ctx.getSource().sendSuccess(() -> Component.translatable(
                "commands.kogasa_addiction.hisou.add",
                player.getDisplayName(), result), false);
        return result;
    }

    private static int reset(CommandContext<CommandSourceStack> ctx, ServerPlayer player) {
        KogasaHisouHandler.setTemperament(player, 0);
        ctx.getSource().sendSuccess(() -> Component.translatable(
                "commands.kogasa_addiction.hisou.reset",
                player.getDisplayName()), false);
        return 0;
    }
}

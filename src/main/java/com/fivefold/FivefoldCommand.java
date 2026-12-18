package com.fivefold;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

/**
 * /fivefold status
 * /fivefold <locks|peeler|chestcarry|stacks|rope> <true|false>
 * /fivefold stacksize <1-1000000>
 * /fivefold ropelength <1-256>
 */
public final class FivefoldCommand {
    private FivefoldCommand() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            LiteralArgumentBuilder<ServerCommandSource> root = CommandManager.literal("fivefold")
                    .requires(s -> s.hasPermissionLevel(2) || s.getServer().isSingleplayer());
            root.executes(ctx -> status(ctx.getSource()));
            root.then(CommandManager.literal("status").executes(ctx -> status(ctx.getSource())));

            for (String feature : new String[] {"locks", "peeler", "chestcarry", "stacks", "rope"}) {
                root.then(CommandManager.literal(feature)
                        .then(CommandManager.argument("enabled", BoolArgumentType.bool())
                                .executes(ctx -> {
                                    boolean value = BoolArgumentType.getBool(ctx, "enabled");
                                    set(feature, value);
                                    FivefoldConfig.save();
                                    ctx.getSource().sendFeedback(
                                            () -> Text.literal("Fivefold: " + feature + " is now "
                                                    + (value ? "ENABLED" : "DISABLED")), true);
                                    return 1;
                                })));
            }

            root.then(CommandManager.literal("stacksize")
                    .then(CommandManager.argument("size", IntegerArgumentType.integer(1, 1_000_000))
                            .executes(ctx -> {
                                FivefoldConfig.get().stackSize = IntegerArgumentType.getInteger(ctx, "size");
                                FivefoldConfig.save();
                                ctx.getSource().sendFeedback(() -> Text.literal(
                                        "Fivefold: max stack size is now " + FivefoldConfig.get().stackSize
                                                + " (existing stacks are not changed; hoppers still cap at 99)."), true);
                                return 1;
                            })));

            root.then(CommandManager.literal("ropelength")
                    .then(CommandManager.argument("blocks", IntegerArgumentType.integer(1, 256))
                            .executes(ctx -> {
                                FivefoldConfig.get().ropeMaxLength = IntegerArgumentType.getInteger(ctx, "blocks");
                                FivefoldConfig.save();
                                ctx.getSource().sendFeedback(() -> Text.literal(
                                        "Fivefold: rope ladder max length is now "
                                                + FivefoldConfig.get().ropeMaxLength), true);
                                return 1;
                            })));

            dispatcher.register(root);
        });
    }

    private static void set(String feature, boolean v) {
        FivefoldConfig c = FivefoldConfig.get();
        switch (feature) {
            case "locks" -> c.keysAndLocks = v;
            case "peeler" -> c.logPeeler = v;
            case "chestcarry" -> c.chestCarrying = v;
            case "stacks" -> c.stackSizeEnabled = v;
            case "rope" -> c.ropeLadder = v;
            default -> { }
        }
    }

    private static int status(ServerCommandSource src) {
        FivefoldConfig c = FivefoldConfig.get();
        String s = "Fivefold status:\n"
                + " locks (keys & locks): " + c.keysAndLocks + "\n"
                + " peeler (log peeler): " + c.logPeeler + "\n"
                + " chestcarry (silk touch axe): " + c.chestCarrying + "\n"
                + " stacks (stack size " + c.stackSize + "): " + c.stackSizeEnabled + "\n"
                + " rope (rope ladder, max " + c.ropeMaxLength + "): " + c.ropeLadder;
        src.sendFeedback(() -> Text.literal(s), false);
        return 1;
    }
}

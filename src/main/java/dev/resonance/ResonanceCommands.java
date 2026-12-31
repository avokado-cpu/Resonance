package dev.resonance;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Operator-only test utilities for Resonance.
 */
@Mod.EventBusSubscriber(modid = ResonanceMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ResonanceCommands {
    private ResonanceCommands() {
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("resonance")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("cooldown")
                        .then(Commands.literal("reset")
                                .executes(context -> resetAll(context.getSource()))
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(context -> resetPlayer(
                                                context.getSource(),
                                                EntityArgument.getPlayer(context, "player")
                                        ))
                                )
                        )
                )
        );
    }

    private static int resetAll(CommandSourceStack source) {
        TraderCooldownData data = TraderCooldownData.get(source.getServer());
        int removed = data.resetAll();

        source.sendSuccess(
                () -> Component.literal("Resonance: cleared trader cooldowns for " + removed + " player(s)."),
                true
        );
        return 1;
    }

    private static int resetPlayer(CommandSourceStack source, ServerPlayer player) {
        TraderCooldownData data = TraderCooldownData.get(source.getServer());
        boolean removed = data.reset(player.getUUID());

        source.sendSuccess(
                () -> Component.literal(removed
                        ? "Resonance: cleared trader cooldown for " + player.getGameProfile().getName() + "."
                        : "Resonance: " + player.getGameProfile().getName() + " had no saved trader cooldown."),
                true
        );
        return 1;
    }
}

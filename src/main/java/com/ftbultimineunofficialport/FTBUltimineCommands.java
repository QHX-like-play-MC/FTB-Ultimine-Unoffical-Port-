package com.ftbultimineunofficialport;

import com.mojang.brigadier.CommandDispatcher;
import dev.architectury.networking.NetworkManager;
import com.ftbultimineunofficialport.net.EditConfigPacket;
import com.ftbultimineunofficialport.net.EditConfigPacket.ConfigType;
import net.fabricmc.fabric.api.permission.v1.PermissionContext;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public class FTBUltimineCommands {
    public static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registry, Commands.CommandSelection selection) {
        dispatcher.register(Commands.literal("ftbultimineunofficialport")
                .then(Commands.literal("serverconfig")
                        .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                        .executes(context -> {
                            NetworkManager.sendToPlayer(context.getSource().getPlayerOrException(), new EditConfigPacket(ConfigType.SERVER));
                            return 1;
                        })
                )
                .then(Commands.literal("clientconfig")
                        .requires(PermissionPredicates.custom(ctx -> ctx.type() == PermissionContext.Type.PLAYER, false))
                        .executes(context -> {
                            NetworkManager.sendToPlayer(context.getSource().getPlayerOrException(), new EditConfigPacket(ConfigType.CLIENT));
                            return 1;
                        })
                )
                .then(Commands.literal("config")
                        .requires(PermissionPredicates.custom(ctx -> ctx.type() == PermissionContext.Type.PLAYER, false))
                        .executes(context -> {
                            NetworkManager.sendToPlayer(context.getSource().getPlayerOrException(), new EditConfigPacket(ConfigType.CHOOSE));
                            return 1;
                        })
                )
        );
    }
}

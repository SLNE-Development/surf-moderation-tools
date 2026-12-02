package dev.slne.surf.moderation.tools.commands

import dev.jorel.commandapi.kotlindsl.anyExecutor
import dev.jorel.commandapi.kotlindsl.commandAPICommand
import dev.jorel.commandapi.kotlindsl.entitySelectorArgumentOnePlayer
import dev.jorel.commandapi.kotlindsl.getValue
import dev.slne.surf.core.api.SurfCoreApi
import dev.slne.surf.moderation.tools.service.FreezeService
import dev.slne.surf.moderation.tools.util.PermissionRegistry
import org.bukkit.entity.Player

fun unfreezeCommand() = commandAPICommand("unfreeze") {
    entitySelectorArgumentOnePlayer("targetPlayer")
    withPermission(PermissionRegistry.COMMAND_UNFREEZE)

    anyExecutor { sender, args ->
        val targetPlayer: Player by args

        if (!FreezeService.isFrozen(targetPlayer.uniqueId)) {
            SurfCoreApi.sendTranslated(sender, "moderation-tools.unfreeze.not-frozen", "player" to targetPlayer.name)
            return@anyExecutor
        }

        FreezeService.unfreeze(targetPlayer.uniqueId)

        SurfCoreApi.sendTranslated(sender, "moderation-tools.unfreeze.success", "player" to targetPlayer.name)
    }
}
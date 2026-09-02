package rhx.lazy.feature.voidworld

import com.mojang.brigadier.Command
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.network.chat.Component
import rhx.lazy.core.command.LazySubcommand
import rhx.lazy.core.command.serverPlayerOrNull

internal object EncapsulatedSpaceRepairCommand : LazySubcommand {
    override fun attachTo(root: LiteralArgumentBuilder<CommandSourceStack>) {
        root.then(
            Commands
                .literal("debug")
                .requires { source -> source.hasPermission(PERMISSION_LEVEL) }
                .then(
                    Commands
                        .literal("repair_space")
                        .executes(::execute),
                ),
        )
    }

    private fun execute(context: CommandContext<CommandSourceStack>): Int {
        val player = context.serverPlayerOrNull(PLAYER_ONLY) ?: return 0
        return when (val result = EncapsulatedSpaceService.repairWalls(player)) {
            is EncapsulatedSpaceRepairResult.Success -> {
                val min = result.space.outerMin
                val max = result.space.outerMax
                context.source.sendSuccess(
                    {
                        Component.translatable(
                            RESULT,
                            result.space.shortId,
                            min.x,
                            min.y,
                            min.z,
                            max.x,
                            max.y,
                            max.z,
                            result.checkedBlocks,
                            result.repairedBlocks,
                        )
                    },
                    false,
                )
                Command.SINGLE_SUCCESS
            }
            is EncapsulatedSpaceRepairResult.Failure -> {
                context.source.sendFailure(Component.translatable(result.translationKey))
                0
            }
        }
    }

    private const val PERMISSION_LEVEL = 2
    private const val PLAYER_ONLY = "message.lazy.debug.repair_space.player_only"
    private const val RESULT = "message.lazy.debug.repair_space.result"
}

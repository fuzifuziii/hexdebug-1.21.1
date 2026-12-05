package gay.`object`.hexdebug.networking

import gay.`object`.hexdebug.networking.handler.applyOnClient
import gay.`object`.hexdebug.networking.handler.applyOnServer
import gay.`object`.hexdebug.networking.msg.*
import net.minecraft.server.level.ServerPlayer
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
import net.neoforged.neoforge.network.handling.DirectionalPayloadHandler
import net.neoforged.neoforge.network.registration.PayloadRegistrar

object HexDebugNetworking {
    fun register(event: RegisterPayloadHandlersEvent) {
        val registrar = event.registrar("1")
        registrar.playBidirectional(
            MsgDebugAdapterProxy.type, MsgDebugAdapterProxy.codec,
            DirectionalPayloadHandler(
                { msg, ctx -> msg.applyOnClient(ctx.player()) },
                { msg, ctx -> msg.applyOnServer(ctx.player() as ServerPlayer) },
            ),
        )
        registrar.toServer(MsgSplicingTableActionC2S)
        registrar.toServer(MsgSplicingTableCastHexC2S)
        registrar.toServer(MsgSplicingTableGetDataC2S)
        registrar.toServer(MsgSplicingTableNewStaffPatternC2S)
        registrar.toServer(MsgSplicingTableSelectIndexC2S)

        registrar.toClient(MsgDebuggerStateS2C)
        registrar.toClient(MsgEvaluatorClientInfoS2C)
        registrar.toClient(MsgEvaluatorStateS2C)
        registrar.toClient(MsgPrintDebuggerStatusS2C)
        registrar.toClient(MsgSplicingTableNewDataS2C)
        registrar.toClient(MsgSplicingTableNewStaffPatternS2C)
        registrar.toClient(MsgSyncConfigS2C)
    }

    private fun <T : HexDebugMessageC2S> PayloadRegistrar.toServer(message: HexDebugMessageCompanion<T>) {
        playToServer(message.type, message.codec) { msg, ctx -> msg.applyOnServer(ctx.player() as ServerPlayer) }
    }

    private fun <T : HexDebugMessageS2C> PayloadRegistrar.toClient(message: HexDebugMessageCompanion<T>) {
        playToClient(message.type, message.codec) { msg, ctx -> msg.applyOnClient(ctx.player()) }
    }
}

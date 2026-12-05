package gay.`object`.hexdebug.networking.msg

import gay.`object`.hexdebug.HexDebug
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.server.level.ServerPlayer
import net.neoforged.neoforge.network.PacketDistributor
import net.neoforged.neoforge.network.registration.NetworkRegistry

sealed interface HexDebugMessage : CustomPacketPayload

sealed interface HexDebugMessageC2S : HexDebugMessage {
    fun sendToServer() {
        PacketDistributor.sendToServer(this)
    }
}

sealed interface HexDebugMessageS2C : HexDebugMessage {
    fun sendToPlayer(player: ServerPlayer) {
        val connection = player.connection ?: return
        if (NetworkRegistry.hasChannel(connection, type().id())) {
            PacketDistributor.sendToPlayer(player, this)
        }
    }

    fun sendToPlayers(players: Iterable<ServerPlayer>) {
        players.forEach(::sendToPlayer)
    }
}

abstract class HexDebugMessageCompanion<T : HexDebugMessage>(name: String) {
    val type = CustomPacketPayload.Type<T>(HexDebug.id(name))
    val codec: StreamCodec<RegistryFriendlyByteBuf, T> = StreamCodec.of({ buf, msg -> msg.encode(buf) }, ::decode)

    protected abstract fun decode(buf: RegistryFriendlyByteBuf): T

    protected abstract fun T.encode(buf: RegistryFriendlyByteBuf)
}

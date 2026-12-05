package gay.`object`.hexdebug.networking.msg

import gay.`object`.hexdebug.config.HexDebugServerConfig
import net.minecraft.network.RegistryFriendlyByteBuf

data class MsgSyncConfigS2C(val serverConfig: HexDebugServerConfig.ServerConfig) : HexDebugMessageS2C {
    override fun type() = Companion.type

    companion object : HexDebugMessageCompanion<MsgSyncConfigS2C>("sync_config") {
        override fun decode(buf: RegistryFriendlyByteBuf) = MsgSyncConfigS2C(
            serverConfig = HexDebugServerConfig.ServerConfig().also { it.decode(buf) },
        )

        override fun MsgSyncConfigS2C.encode(buf: RegistryFriendlyByteBuf) {
            serverConfig.encode(buf)
        }
    }
}

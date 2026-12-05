package gay.`object`.hexdebug.networking.msg

import net.minecraft.network.RegistryFriendlyByteBuf

data class MsgDebugAdapterProxy(val content: String) : HexDebugMessageC2S, HexDebugMessageS2C {
    override fun type() = Companion.type

    companion object : HexDebugMessageCompanion<MsgDebugAdapterProxy>("debug_adapter_proxy") {
        override fun decode(buf: RegistryFriendlyByteBuf) = MsgDebugAdapterProxy(
            buf.readUtf(),
        )

        override fun MsgDebugAdapterProxy.encode(buf: RegistryFriendlyByteBuf) {
            buf.writeUtf(content)
        }
    }
}

package gay.`object`.hexdebug.networking.msg

import gay.`object`.hexdebug.items.DebuggerItem.DebugState
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.RegistryFriendlyByteBuf

data class MsgDebuggerStateS2C(val debugStates: Map<Int, DebugState>) : HexDebugMessageS2C {
    constructor(threadId: Int, debugState: DebugState) : this(mapOf(threadId to debugState))

    override fun type() = Companion.type

    companion object : HexDebugMessageCompanion<MsgDebuggerStateS2C>("debugger_state") {
        override fun decode(buf: RegistryFriendlyByteBuf) = MsgDebuggerStateS2C(
            buf.readMap(FriendlyByteBuf::readInt) { it.readEnum(DebugState::class.java) },
        )

        override fun MsgDebuggerStateS2C.encode(buf: RegistryFriendlyByteBuf) {
            buf.writeMap(debugStates, FriendlyByteBuf::writeInt, FriendlyByteBuf::writeEnum)
        }
    }
}

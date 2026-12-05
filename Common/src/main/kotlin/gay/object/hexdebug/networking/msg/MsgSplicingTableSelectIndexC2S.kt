package gay.`object`.hexdebug.networking.msg

import net.minecraft.network.RegistryFriendlyByteBuf

data class MsgSplicingTableSelectIndexC2S(
    val index: Int,
    val hasShiftDown: Boolean,
    val isIota: Boolean,
) : HexDebugMessageC2S {
    override fun type() = Companion.type

    companion object : HexDebugMessageCompanion<MsgSplicingTableSelectIndexC2S>("splicing_table/select_index") {
        override fun decode(buf: RegistryFriendlyByteBuf) = MsgSplicingTableSelectIndexC2S(
            index = buf.readInt(),
            hasShiftDown = buf.readBoolean(),
            isIota = buf.readBoolean(),
        )

        override fun MsgSplicingTableSelectIndexC2S.encode(buf: RegistryFriendlyByteBuf) {
            buf.writeInt(index)
            buf.writeBoolean(hasShiftDown)
            buf.writeBoolean(isIota)
        }
    }
}

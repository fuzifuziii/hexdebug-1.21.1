package gay.`object`.hexdebug.networking.msg

import net.minecraft.network.RegistryFriendlyByteBuf

class MsgSplicingTableCastHexC2S : HexDebugMessageC2S {
    override fun type() = Companion.type

    companion object : HexDebugMessageCompanion<MsgSplicingTableCastHexC2S>("splicing_table/cast_hex") {
        override fun decode(buf: RegistryFriendlyByteBuf) = MsgSplicingTableCastHexC2S()

        override fun MsgSplicingTableCastHexC2S.encode(buf: RegistryFriendlyByteBuf) {}
    }
}

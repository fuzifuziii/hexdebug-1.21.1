package gay.`object`.hexdebug.networking.msg

import net.minecraft.network.RegistryFriendlyByteBuf

/** Asks the server to send a [MsgSplicingTableNewDataS2C] packet. */
class MsgSplicingTableGetDataC2S : HexDebugMessageC2S {
    override fun type() = Companion.type

    companion object : HexDebugMessageCompanion<MsgSplicingTableGetDataC2S>("splicing_table/get_data") {
        override fun decode(buf: RegistryFriendlyByteBuf) = MsgSplicingTableGetDataC2S()

        override fun MsgSplicingTableGetDataC2S.encode(buf: RegistryFriendlyByteBuf) {}
    }
}

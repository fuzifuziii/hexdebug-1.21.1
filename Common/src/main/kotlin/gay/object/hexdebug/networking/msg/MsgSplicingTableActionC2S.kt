package gay.`object`.hexdebug.networking.msg

import gay.`object`.hexdebug.splicing.SplicingTableAction
import net.minecraft.network.RegistryFriendlyByteBuf

/** Requests the server to run a splicing table action. */
data class MsgSplicingTableActionC2S(val action: SplicingTableAction) : HexDebugMessageC2S {
    override fun type() = Companion.type

    companion object : HexDebugMessageCompanion<MsgSplicingTableActionC2S>("splicing_table/action") {
        override fun decode(buf: RegistryFriendlyByteBuf) = MsgSplicingTableActionC2S(
            action = buf.readEnum(SplicingTableAction::class.java),
        )

        override fun MsgSplicingTableActionC2S.encode(buf: RegistryFriendlyByteBuf) {
            buf.writeEnum(action)
        }
    }
}

package gay.`object`.hexdebug.networking.msg

import at.petrak.hexcasting.api.casting.math.HexPattern
import net.minecraft.network.RegistryFriendlyByteBuf

/** Requests the server to run a splicing table action. */
data class MsgSplicingTableNewStaffPatternC2S(
    val pattern: HexPattern,
    val index: Int,
) : HexDebugMessageC2S {
    override fun type() = Companion.type

    companion object : HexDebugMessageCompanion<MsgSplicingTableNewStaffPatternC2S>("splicing_table/draw_pattern") {
        override fun decode(buf: RegistryFriendlyByteBuf) = MsgSplicingTableNewStaffPatternC2S(
            pattern = HexPattern.STREAM_CODEC.decode(buf),
            index = buf.readInt(),
        )

        override fun MsgSplicingTableNewStaffPatternC2S.encode(buf: RegistryFriendlyByteBuf) {
            HexPattern.STREAM_CODEC.encode(buf, pattern)
            buf.writeInt(index)
        }
    }
}

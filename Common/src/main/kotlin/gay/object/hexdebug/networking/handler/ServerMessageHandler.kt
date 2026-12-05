package gay.`object`.hexdebug.networking.handler

import gay.`object`.hexdebug.adapter.DebugAdapterManager
import gay.`object`.hexdebug.gui.splicing.SplicingTableMenu
import gay.`object`.hexdebug.networking.msg.*
import net.minecraft.server.level.ServerPlayer

fun HexDebugMessageC2S.applyOnServer(player: ServerPlayer) {
    when (this) {
        is MsgDebugAdapterProxy -> {
            DebugAdapterManager[player]?.launcher?.handleMessage(content)
        }

        is MsgSplicingTableActionC2S -> {
            val menu = SplicingTableMenu.getInstance(player) ?: return
            menu.table.runAction(action, player)
        }

        is MsgSplicingTableGetDataC2S -> {
            SplicingTableMenu.getInstance(player)?.sendData(player)
        }

        is MsgSplicingTableNewStaffPatternC2S -> {
            val menu = SplicingTableMenu.getInstance(player) ?: return
            val resolutionType = menu.table.drawPattern(player, pattern, index)
            MsgSplicingTableNewStaffPatternS2C(resolutionType, index).sendToPlayer(player)
        }

        is MsgSplicingTableSelectIndexC2S -> {
            val menu = SplicingTableMenu.getInstance(player) ?: return
            menu.table.selectIndex(
                player = player,
                index = index,
                hasShiftDown = hasShiftDown,
                isIota = isIota,
            )
        }

        is MsgSplicingTableCastHexC2S -> {
            val menu = SplicingTableMenu.getInstance(player) ?: return
            menu.table.castHex(player)
        }
    }
}

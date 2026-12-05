package gay.`object`.hexdebug.neoforge

import gay.`object`.hexdebug.HexDebugClient
import gay.`object`.hexdebug.gui.splicing.SplicingTableScreen
import gay.`object`.hexdebug.registry.HexDebugItems
import gay.`object`.hexdebug.registry.HexDebugMenus
import gay.`object`.hexdebug.resources.splicing.SplicingTableIotasResourceReloadListener
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModContainer
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent
import net.neoforged.neoforge.client.gui.IConfigScreenFactory

object NeoForgeHexDebugClient {
    fun register(bus: IEventBus, container: ModContainer) {
        container.registerExtensionPoint(IConfigScreenFactory::class.java, IConfigScreenFactory { _, parent ->
            HexDebugClient.getConfigScreen(parent)
        })
        bus.addListener { event: FMLClientSetupEvent ->
            event.enqueueWork {
                HexDebugItems.registerItemProperties()
                HexDebugClient.init()
            }
        }
        bus.addListener { event: RegisterMenuScreensEvent ->
            event.register(HexDebugMenus.SPLICING_TABLE.value, ::SplicingTableScreen)
        }
        bus.addListener { event: RegisterClientReloadListenersEvent ->
            event.registerReloadListener(SplicingTableIotasResourceReloadListener)
        }
    }
}

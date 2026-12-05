package gay.`object`.hexdebug.neoforge

import gay.`object`.hexdebug.HexDebug
import gay.`object`.hexdebug.neoforge.datagen.HexDebugDatagen
import gay.`object`.hexdebug.networking.HexDebugNetworking
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLDedicatedServerSetupEvent
import net.neoforged.fml.loading.FMLEnvironment

@Mod(HexDebug.MODID)
class NeoForgeHexDebug(bus: IEventBus, container: ModContainer) {
    init {
        HexDebug.init(bus)
        bus.addListener(HexDebugNetworking::register)
        bus.addListener(HexDebugDatagen::gatherData)
        bus.addListener { _: FMLDedicatedServerSetupEvent -> HexDebug.initServer() }
        if (FMLEnvironment.dist.isClient) {
            NeoForgeHexDebugClient.register(bus, container)
        }
    }
}

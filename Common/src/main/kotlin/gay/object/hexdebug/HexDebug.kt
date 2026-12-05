package gay.`object`.hexdebug

import gay.`object`.hexdebug.adapter.DebugAdapterManager
import gay.`object`.hexdebug.config.HexDebugServerConfig
import gay.`object`.hexdebug.registry.*
import net.minecraft.resources.ResourceLocation
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.RegisterEvent
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

object HexDebug {
    const val MODID = "hexdebug"

    @JvmField
    val LOGGER: Logger = LogManager.getLogger(MODID)

    fun init(bus: IEventBus) {
        LOGGER.info("HexDebug <3 HexBug")
        HexDebugServerConfig.init()
        val registries = listOf(
            HexDebugBlocks,
            HexDebugBlockEntities,
            HexDebugComponents,
            HexDebugItems,
            HexDebugRecipeSerializers,
            HexDebugCreativeTabs,
            HexDebugMenus,
            HexDebugActions,
            HexDebugContinuationTypes,
            HexDebugIotaTypes,
        )
        registries.forEach { register(bus, it) }
        DebugAdapterManager.init()
    }

    fun initServer() {
        LOGGER.info("Infesting your server with HexBugs...")
        HexDebugServerConfig.initServer()
    }

    @JvmStatic
    fun id(path: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(MODID, path)

    private fun <T : Any> register(bus: IEventBus, registrar: HexDebugRegistrar<T>) {
        bus.addListener { event: RegisterEvent ->
            event.register(registrar.registryKey) { helper -> registrar.init(helper::register) }
        }
    }
}

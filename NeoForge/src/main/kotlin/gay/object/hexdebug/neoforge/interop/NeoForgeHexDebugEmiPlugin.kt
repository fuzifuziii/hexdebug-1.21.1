package gay.`object`.hexdebug.neoforge.interop

import dev.emi.emi.api.EmiEntrypoint
import dev.emi.emi.api.EmiPlugin
import dev.emi.emi.api.EmiRegistry
import gay.`object`.hexdebug.interop.HexDebugEmiPlugin

@EmiEntrypoint
class NeoForgeHexDebugEmiPlugin : EmiPlugin {
    override fun register(registry: EmiRegistry) {
        HexDebugEmiPlugin.register(registry)
    }
}

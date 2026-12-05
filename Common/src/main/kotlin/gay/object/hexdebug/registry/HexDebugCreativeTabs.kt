package gay.`object`.hexdebug.registry

import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.world.item.CreativeModeTab

object HexDebugCreativeTabs : HexDebugRegistrar<CreativeModeTab>(
    Registries.CREATIVE_MODE_TAB,
    { BuiltInRegistries.CREATIVE_MODE_TAB },
) {
    val HEX_DEBUG = make("hexdebug") {
        icon { HexDebugItems.DEBUGGER.value.noIconsInstance }
        displayItems { parameters, output ->
            for (entry in listOf(HexDebugItems.DEBUGGER, HexDebugItems.QUENCHED_DEBUGGER)) {
                val item = entry.value
                output.accept(item.applyDefaults(item.defaultInstance, parameters.holders()))
            }
            output.accept(HexDebugItems.EVALUATOR)
            output.accept(HexDebugItems.QUENCHED_EVALUATOR)
            output.accept(HexDebugBlocks.SPLICING_TABLE)
            output.accept(HexDebugBlocks.ENLIGHTENED_SPLICING_TABLE)
            output.accept(HexDebugBlocks.FOCUS_HOLDER)
        }
    }

    @Suppress("SameParameterValue")
    private fun make(name: String, action: CreativeModeTab.Builder.() -> Unit) = register(name) {
        CreativeModeTab.builder().title(Component.translatable("itemGroup.$name")).apply(action).build()
    }
}

package gay.`object`.hexdebug.neoforge.datagen

import gay.`object`.hexdebug.datagen.tags.HexDebugActionTags
import gay.`object`.hexdebug.datagen.tags.HexDebugBlockTags
import gay.`object`.hexdebug.datagen.tags.HexDebugItemTags
import net.minecraft.data.loot.LootTableProvider
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets
import net.neoforged.neoforge.data.event.GatherDataEvent

object HexDebugDatagen {
    fun gatherData(event: GatherDataEvent) {
        val output = event.generator.packOutput
        val lookup = event.lookupProvider
        val helper = event.existingFileHelper

        event.generator.addProvider(event.includeClient(), HexDebugBlockModels(output, helper))
        event.generator.addProvider(event.includeClient(), HexDebugItemModels(output, helper))
        event.generator.addProvider(event.includeServer(), HexDebugRecipes(output, lookup))
        event.generator.addProvider(event.includeServer(), LootTableProvider(
            output, setOf(),
            listOf(LootTableProvider.SubProviderEntry(::HexDebugBlockLootTables, LootContextParamSets.BLOCK)),
            lookup,
        ))
        event.generator.addProvider(event.includeServer(), HexDebugActionTags(output, lookup))
        event.generator.addProvider(event.includeServer(), HexDebugBlockTags(output, lookup))
        event.generator.addProvider(event.includeServer(), HexDebugItemTags(output, lookup))
    }
}

package gay.`object`.hexdebug.neoforge.datagen

import gay.`object`.hexdebug.registry.HexDebugBlocks
import net.minecraft.core.HolderLookup
import net.minecraft.data.loot.BlockLootSubProvider
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.level.block.Block

class HexDebugBlockLootTables(registries: HolderLookup.Provider) : BlockLootSubProvider(setOf(), FeatureFlags.DEFAULT_FLAGS, registries) {
    override fun generate() {
        nameableBlockEntity(HexDebugBlocks.SPLICING_TABLE.value)
        nameableBlockEntity(HexDebugBlocks.ENLIGHTENED_SPLICING_TABLE.value)
        dropSelf(HexDebugBlocks.FOCUS_HOLDER.value)
    }

    override fun getKnownBlocks(): MutableIterable<Block> {
        return HexDebugBlocks.entries.map { it.value }.toMutableList()
    }

    private fun nameableBlockEntity(block: Block) {
        add(block, createNameableBlockEntityTable(block))
    }
}

package gay.`object`.hexdebug.recipes

import gay.`object`.hexdebug.items.DebuggerItem
import gay.`object`.hexdebug.registry.HexDebugItems
import gay.`object`.hexdebug.registry.HexDebugRecipeSerializers
import net.minecraft.core.HolderLookup
import net.minecraft.core.RegistryAccess
import net.minecraft.world.item.crafting.CraftingInput
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.item.crafting.ShapedRecipe

class FlyswatterQuenchingShapedRecipe(base: ShapedRecipe) : ShapedRecipe(
    base.group, base.category(), base.pattern, base.getResultItem(RegistryAccess.EMPTY), base.showNotification(),
) {
    override fun assemble(input: CraftingInput, registries: HolderLookup.Provider): ItemStack {
        val original = input.items().firstOrNull {
            it.`is`(HexDebugItems.DEBUGGER.value) || it.`is`(HexDebugItems.EVALUATOR.value)
        }
        return super.assemble(input, registries).also { result ->
            original?.let { result.applyComponents(it.componentsPatch) }
            (result.item as? DebuggerItem)?.applyDefaults(result, registries)
        }
    }

    override fun getSerializer() = HexDebugRecipeSerializers.FLYSWATTER_QUENCHING.value

    class Serializer : RecipeSerializer<FlyswatterQuenchingShapedRecipe> {
        private val codec = ShapedRecipe.Serializer.CODEC.xmap(::FlyswatterQuenchingShapedRecipe) { it }
        private val streamCodec = ShapedRecipe.Serializer.STREAM_CODEC.map(::FlyswatterQuenchingShapedRecipe) { it }

        override fun codec() = codec

        override fun streamCodec() = streamCodec
    }
}

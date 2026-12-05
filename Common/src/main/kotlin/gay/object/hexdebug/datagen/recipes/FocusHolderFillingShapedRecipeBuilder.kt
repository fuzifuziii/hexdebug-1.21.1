package gay.`object`.hexdebug.datagen.recipes

import gay.`object`.hexdebug.recipes.FocusHolderFillingShapedRecipe
import gay.`object`.hexdebug.registry.HexDebugBlocks
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.data.recipes.RecipeOutput
import net.minecraft.data.recipes.ShapedRecipeBuilder
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike

class FocusHolderFillingShapedRecipeBuilder(
    category: RecipeCategory,
    result: ItemLike,
    private val resultInner: ItemLike,
    count: Int = 1,
) : ShapedRecipeBuilder(category, result, count) {
    override fun save(output: RecipeOutput, recipeId: ResourceLocation) {
        if (result !== HexDebugBlocks.FOCUS_HOLDER.item) {
            throw IllegalStateException("Expected result item to be ${HexDebugBlocks.FOCUS_HOLDER.id} but got $result")
        }
        super.save(ShapedRecipeOutput(output) { FocusHolderFillingShapedRecipe(it, ItemStack(resultInner)) }, recipeId)
    }
}

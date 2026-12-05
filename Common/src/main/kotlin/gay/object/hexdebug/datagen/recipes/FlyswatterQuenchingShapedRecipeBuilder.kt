package gay.`object`.hexdebug.datagen.recipes

import gay.`object`.hexdebug.recipes.FlyswatterQuenchingShapedRecipe
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.data.recipes.RecipeOutput
import net.minecraft.data.recipes.ShapedRecipeBuilder
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.ItemLike

class FlyswatterQuenchingShapedRecipeBuilder(
    category: RecipeCategory,
    result: ItemLike,
    count: Int = 1,
) : ShapedRecipeBuilder(category, result, count) {
    override fun save(output: RecipeOutput, recipeId: ResourceLocation) {
        super.save(ShapedRecipeOutput(output, ::FlyswatterQuenchingShapedRecipe), recipeId)
    }
}

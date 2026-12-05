package gay.`object`.hexdebug.datagen.recipes

import net.minecraft.advancements.AdvancementHolder
import net.minecraft.data.recipes.RecipeOutput
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.ShapedRecipe
import net.neoforged.neoforge.common.conditions.ICondition

internal class ShapedRecipeOutput(
    private val output: RecipeOutput,
    private val transform: (ShapedRecipe) -> ShapedRecipe,
) : RecipeOutput {
    override fun advancement() = output.advancement()

    override fun accept(id: ResourceLocation, recipe: Recipe<*>, advancement: AdvancementHolder?, vararg conditions: ICondition) {
        output.accept(id, transform(recipe as ShapedRecipe), advancement, *conditions)
    }
}

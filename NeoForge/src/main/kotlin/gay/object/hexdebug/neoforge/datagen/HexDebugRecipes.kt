package gay.`object`.hexdebug.neoforge.datagen

import at.petrak.hexcasting.api.advancements.HexAdvancementTriggers
import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.api.mod.HexTags
import at.petrak.hexcasting.common.lib.HexBlocks
import at.petrak.hexcasting.common.lib.HexItems
import at.petrak.hexcasting.common.recipe.BrainsweepRecipe
import at.petrak.hexcasting.common.recipe.ingredient.brainsweep.VillagerIngredient
import at.petrak.hexcasting.common.recipe.ingredient.state.StateIngredientBlock
import at.petrak.hexcasting.datagen.HexAdvancements
import gay.`object`.hexdebug.HexDebug
import gay.`object`.hexdebug.datagen.recipes.FlyswatterQuenchingShapedRecipeBuilder
import gay.`object`.hexdebug.datagen.recipes.FocusHolderFillingShapedRecipeBuilder
import gay.`object`.hexdebug.items.DebuggerItem
import gay.`object`.hexdebug.registry.HexDebugBlocks
import gay.`object`.hexdebug.registry.HexDebugItems
import net.minecraft.advancements.Criterion
import net.minecraft.advancements.AdvancementRequirements
import net.minecraft.advancements.AdvancementRewards
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.data.recipes.RecipeOutput
import net.minecraft.data.recipes.RecipeProvider
import net.minecraft.data.recipes.ShapedRecipeBuilder
import net.minecraft.world.entity.npc.VillagerProfession
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.ItemLike
import java.util.concurrent.CompletableFuture

class HexDebugRecipes(output: PackOutput, private val lookup: CompletableFuture<HolderLookup.Provider>) :
    RecipeProvider(output, lookup) {
    override fun buildRecipes(writer: RecipeOutput) {
        val enlightenment = Criterion(HexAdvancementTriggers.OVERCAST_TRIGGER.get(), HexAdvancements.ENLIGHTEN)
        // debugger
        flyswatter(HexDebugItems.DEBUGGER, Items.GOLD_INGOT, HexItems.ARTIFACT.get())
            .unlockedBy("has_item", has(HexTags.Items.STAVES))
            .save(writer)

        quenchedFlyswatter(HexDebugItems.QUENCHED_DEBUGGER, HexDebugItems.DEBUGGER)
            .unlockedBy("enlightenment", enlightenment)
            .save(writer)

        // evaluator
        flyswatter(HexDebugItems.EVALUATOR, HexBlocks.SLATE_BLOCK.get())
            .unlockedBy("has_item", has(HexTags.Items.STAVES))
            .save(writer)

        quenchedFlyswatter(HexDebugItems.QUENCHED_EVALUATOR, HexDebugItems.EVALUATOR)
            .unlockedBy("enlightenment", enlightenment)
            .save(writer)

        // splicing table
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, HexDebugBlocks.SPLICING_TABLE)
            .define('P', HexBlocks.EDIFIED_PLANKS.get())
            .define('C', HexItems.CHARGED_AMETHYST.get())
            .define('A', Items.AMETHYST_SHARD)
            .define('F', HexItems.FOCUS.get())
            .define('S', HexBlocks.SLATE_BLOCK.get())
            .define('G', Items.GOLD_INGOT)
            .pattern("PCP")
            .pattern("AFA")
            .pattern("SGS")
            .unlockedBy("has_item", has(HexItems.FOCUS.get()))
            .save(writer)

        // enlightened splicing table
        val brainsweepId = HexDebug.id("brainsweep/enlightened_splicing_table")
        val brainsweep = BrainsweepRecipe(
            StateIngredientBlock(HexDebugBlocks.SPLICING_TABLE.block),
            VillagerIngredient(VillagerProfession.TOOLSMITH, null, 3),
            MediaConstants.CRYSTAL_UNIT * 10,
            HexDebugBlocks.ENLIGHTENED_SPLICING_TABLE.block.defaultBlockState(),
        )
        writer.accept(
            brainsweepId, brainsweep,
            writer.advancement()
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(brainsweepId))
                .addCriterion("enlightenment", enlightenment)
                .rewards(AdvancementRewards.Builder.recipe(brainsweepId))
                .requirements(AdvancementRequirements.Strategy.OR)
                .build(brainsweepId.withPrefix("recipes/")),
        )

        // empty focus holder
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, HexDebugBlocks.FOCUS_HOLDER)
            .define('S', HexBlocks.SLATE_BLOCK.get())
            .define('G', Items.GOLD_NUGGET)
            .pattern("GSG")
            .pattern("S S")
            .pattern("GSG")
            .unlockedBy("has_item", has(HexItems.FOCUS.get()))
            .save(writer)

        // existing focus holder with new focus
        FocusHolderFillingShapedRecipeBuilder(RecipeCategory.MISC, HexDebugBlocks.FOCUS_HOLDER, HexItems.FOCUS.get())
            .define('G', Items.GLOWSTONE)
            .define('L', Items.LEATHER)
            .define('P', Items.PAPER)
            .define('A', HexItems.CHARGED_AMETHYST.get())
            .define('H', HexDebugBlocks.FOCUS_HOLDER)
            .pattern("HL ")
            .pattern("PAP")
            .pattern(" LG")
            .unlockedBy("has_item", has(HexItems.FOCUS.get()))
            .save(writer, HexDebug.id("focus_holder_filling_shaped/focus"))
    }

    @Suppress("SameParameterValue")
    private fun flyswatter(result: ItemLike, handle: ItemLike) = flyswatter(result, handle, handle)

    // thwack!
    private fun flyswatter(result: ItemLike, lowerHandle: ItemLike, upperHandle: ItemLike): ShapedRecipeBuilder {
        val stack = ItemStack(result)
        (stack.item as? DebuggerItem)?.applyDefaults(stack, lookup.join())
        return ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, stack)
            .define('L', lowerHandle)
            .define('U', upperHandle)
            .define('C', HexItems.CHARGED_AMETHYST.get())
            .pattern(" CC")
            .pattern(" UC")
            .pattern("L  ")
    }

    private fun quenchedFlyswatter(result: ItemLike, flyswatter: ItemLike) =
        FlyswatterQuenchingShapedRecipeBuilder(RecipeCategory.TOOLS, result)
            .define('F', flyswatter)
            .define('Q', HexItems.QUENCHED_SHARD.get())
            .pattern(" Q ")
            .pattern("QFQ")
            .pattern(" Q ")
}

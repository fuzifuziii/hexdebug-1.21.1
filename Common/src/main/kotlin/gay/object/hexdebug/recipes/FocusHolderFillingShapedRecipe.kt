package gay.`object`.hexdebug.recipes

import com.mojang.serialization.codecs.RecordCodecBuilder
import gay.`object`.hexdebug.items.FocusHolderBlockItem.Companion.hasIotaStack
import gay.`object`.hexdebug.items.FocusHolderBlockItem.Companion.setIotaStack
import gay.`object`.hexdebug.registry.HexDebugBlocks
import gay.`object`.hexdebug.registry.HexDebugRecipeSerializers
import net.minecraft.core.RegistryAccess
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.CraftingInput
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.item.crafting.ShapedRecipe
import net.minecraft.world.level.Level

class FocusHolderFillingShapedRecipe(
    private val base: ShapedRecipe,
    val resultInner: ItemStack,
) : ShapedRecipe(
    base.group, base.category(), base.pattern,
    base.getResultItem(RegistryAccess.EMPTY).copy().setIotaStack(resultInner), base.showNotification(),
) {
    override fun matches(input: CraftingInput, level: Level): Boolean {
        if (!super.matches(input, level)) return false
        for (ingredient in input.items()) {
            // don't allow filling a holder that's already filled
            if (ingredient.`is`(HexDebugBlocks.FOCUS_HOLDER.item) && ingredient.hasIotaStack) {
                return false
            }
        }
        return true
    }

    override fun getSerializer() = HexDebugRecipeSerializers.FOCUS_HOLDER_FILLING_SHAPED.value

    class Serializer : RecipeSerializer<FocusHolderFillingShapedRecipe> {
        private val codec = RecordCodecBuilder.mapCodec<FocusHolderFillingShapedRecipe> { instance ->
            instance.group(
                ShapedRecipe.Serializer.CODEC.forGetter(FocusHolderFillingShapedRecipe::base),
                ItemStack.STRICT_CODEC.fieldOf("result_inner").forGetter(FocusHolderFillingShapedRecipe::resultInner),
            ).apply(instance, ::FocusHolderFillingShapedRecipe)
        }
        private val streamCodec = StreamCodec.composite(
            ShapedRecipe.Serializer.STREAM_CODEC, FocusHolderFillingShapedRecipe::base,
            ItemStack.STREAM_CODEC, FocusHolderFillingShapedRecipe::resultInner,
            ::FocusHolderFillingShapedRecipe,
        )

        override fun codec() = codec

        override fun streamCodec() = streamCodec
    }
}

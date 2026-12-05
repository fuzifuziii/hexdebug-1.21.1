package gay.`object`.hexdebug.blocks.focusholder

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.level.storage.loot.LootParams
import net.minecraft.world.level.storage.loot.parameters.LootContextParams
import net.minecraft.world.phys.BlockHitResult

@Suppress("OVERRIDE_DEPRECATION")
class FocusHolderBlock(properties: Properties) : BaseEntityBlock(properties) {
    override fun codec(): MapCodec<FocusHolderBlock> = CODEC

    init {
        registerDefaultState(
            getStateDefinition().any()
                .setValue(HAS_ITEM, false)
        )
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        builder.add(HAS_ITEM)
    }

    override fun newBlockEntity(pos: BlockPos, state: BlockState) = FocusHolderBlockEntity(pos, state)

    override fun getRenderShape(state: BlockState) = RenderShape.MODEL

    override fun useItemOn(
        stack: ItemStack,
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hand: InteractionHand,
        hit: BlockHitResult
    ): ItemInteractionResult {
        if (player.isShiftKeyDown || hand != InteractionHand.MAIN_HAND) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION
        if (stack.isEmpty) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
        if (!FocusHolderBlockEntity.isValidItem(stack)) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION

        val blockEntity = getBlockEntity(level, pos) ?: return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION
        swapItem(level, player, blockEntity, stack)
        return ItemInteractionResult.sidedSuccess(level.isClientSide)
    }

    override fun useWithoutItem(state: BlockState, level: Level, pos: BlockPos, player: Player, hit: BlockHitResult): InteractionResult {
        if (player.isShiftKeyDown) return InteractionResult.PASS
        val blockEntity = getBlockEntity(level, pos) ?: return InteractionResult.PASS
        if (blockEntity.isEmpty) return InteractionResult.PASS
        swapItem(level, player, blockEntity, ItemStack.EMPTY)
        return InteractionResult.sidedSuccess(level.isClientSide)
    }

    private fun swapItem(level: Level, player: Player, blockEntity: FocusHolderBlockEntity, newStack: ItemStack) {
        if (!level.isClientSide) {
            player.setItemInHand(InteractionHand.MAIN_HAND, blockEntity.iotaStack)
            blockEntity.iotaStack = newStack
            blockEntity.sync()
        }
    }

    override fun playerWillDestroy(level: Level, pos: BlockPos, state: BlockState, player: Player): BlockState {
        // if broken in creative, drop with contents
        getBlockEntity(level, pos)?.let { blockEntity ->
            if (!level.isClientSide && !blockEntity.isEmpty && player.isCreative) {
                val stack = ItemStack(this)
                blockEntity.saveToItem(stack, level.registryAccess())
                ItemEntity(level, pos.x + 0.5, pos.y + 0.5, pos.z + 0.5, stack).run {
                    setDefaultPickUpDelay()
                    level.addFreshEntity(this)
                }
            }
        }
        return super.playerWillDestroy(level, pos, state, player)
    }

    override fun getCloneItemStack(level: LevelReader, pos: BlockPos, state: BlockState): ItemStack {
        val stack = super.getCloneItemStack(level, pos, state)
        getBlockEntity(level, pos)?.saveToItem(stack, level.registryAccess())
        return stack
    }

    override fun getDrops(state: BlockState, params: LootParams.Builder): MutableList<ItemStack> {
        @Suppress("DEPRECATION")
        val lootTableDrops = super.getDrops(state, params)

        val blockEntity = params.getBlockEntity<FocusHolderBlockEntity>()
        if (blockEntity == null || blockEntity.isEmpty) {
            // drop without NBT (ie. stackable with newly crafted items) if not holding an item
            return lootTableDrops
        }

        if (lootTableDrops.isEmpty()) {
            // block was destroyed; just drop the contained item
            return blockEntity.stacks
        }

        val stack = ItemStack(this)
        blockEntity.saveToItem(stack, params.level.registryAccess())
        return mutableListOf(stack)
    }

    override fun hasAnalogOutputSignal(state: BlockState) = true

    override fun getAnalogOutputSignal(state: BlockState, level: Level, pos: BlockPos) =
        getBlockEntity(level, pos)?.analogOutputSignal ?: 0

    companion object {
        private val CODEC = simpleCodec(::FocusHolderBlock)
        val HAS_ITEM: BooleanProperty = BooleanProperty.create("has_item")

        fun getBlockEntity(level: BlockGetter, pos: BlockPos) = level.getBlockEntity(pos) as? FocusHolderBlockEntity
    }
}

inline fun <reified T : BlockEntity> LootParams.Builder.getBlockEntity(): T? {
    return getOptionalParameter(LootContextParams.BLOCK_ENTITY) as? T
}

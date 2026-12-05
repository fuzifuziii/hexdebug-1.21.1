package gay.object.hexdebug.mixin;

import at.petrak.hexcasting.client.ShiftScrollListener;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import gay.object.hexdebug.config.HexDebugClientConfig;
import gay.object.hexdebug.items.DebuggerItem;
import gay.object.hexdebug.items.base.ShiftScrollable;
import gay.object.hexdebug.registry.HexDebugItems;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// client side
@Mixin(ShiftScrollListener.class)
public abstract class MixinShiftScrollListener {
    @Inject(method = "IsScrollableItem", at = @At("RETURN"), cancellable = true)
    private static void hexdebug$IsScrollableItem(Item item, CallbackInfoReturnable<Boolean> cir) {
        var isCtrl = Minecraft.getInstance().options.keySprint.isDown();
        if (item instanceof ShiftScrollable scrollable && scrollable.canShiftScroll(isCtrl)) {
            cir.setReturnValue(true);
        }
    }

    @WrapOperation(
        method = "onScroll(DZZ)Z",
        at = @At(value = "INVOKE", target = "Lat/petrak/hexcasting/client/ShiftScrollListener;IsScrollableItem(Lnet/minecraft/world/item/Item;)Z", ordinal = 0),
        remap = false
    )
    private static boolean hexdebug$preferOffhandIfNotDebugging(Item mainHand, Operation<Boolean> isScrollable) {
        var player = Minecraft.getInstance().player;
        if (player != null
            && HexDebugClientConfig.getConfig().getSmartDebuggerSneakScroll()
            && mainHand == HexDebugItems.DEBUGGER.getValue()
            && !DebuggerItem.isDebugging(player.getMainHandItem())
            && isScrollable.call(player.getOffhandItem().getItem())
        ) {
            return false;
        }
        return isScrollable.call(mainHand);
    }
}

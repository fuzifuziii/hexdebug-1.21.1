package gay.object.hexdebug.mixin;

import at.petrak.hexcasting.api.casting.iota.Iota;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.CommonHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CommonHooks.class, remap = false)
public abstract class MixinCommonHooks {
    @Inject(method = "overridesEqualsAndHashCode", at = @At("HEAD"), cancellable = true, require = 0)
    private static void hexdebug$validateIota(Class<?> type, CallbackInfoReturnable<Boolean> cir) {
        // Iota already implements equals and requires hashCode. NeoForge's dev-only reflection
        // also resolves Iota.displayWithMaxWidth's client-side Font parameter on dedicated servers.
        if (FMLEnvironment.dist.isDedicatedServer() && Iota.class.isAssignableFrom(type)) {
            cir.setReturnValue(true);
        }
    }
}

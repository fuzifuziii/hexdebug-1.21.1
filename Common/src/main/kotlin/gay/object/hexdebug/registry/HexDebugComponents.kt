package gay.`object`.hexdebug.registry

import com.mojang.serialization.Codec
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.network.codec.ByteBufCodecs

object HexDebugComponents : HexDebugRegistrar<DataComponentType<*>>(
    Registries.DATA_COMPONENT_TYPE,
    { BuiltInRegistries.DATA_COMPONENT_TYPE },
) {
    val STEP_MODE = register("step_mode") {
        DataComponentType.builder<Int>().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build()
    }

    val THREAD_ID = register("thread_id") {
        DataComponentType.builder<Int>().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build()
    }

    val HIDE_ICONS = register("hide_icons") {
        DataComponentType.builder<Boolean>().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build()
    }
}

package gay.object.hexdebug.api.splicing;

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import at.petrak.hexcasting.common.lib.hex.HexIotaTypes;
import gay.object.hexdebug.HexDebug;
import gay.object.hexdebug.utils.ExtensionsKt;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A client-side representation of an iota in the Splicing Table's main list.
 * <br>
 * NOTE: Consumers should not construct this class themselves, as its fields may change at any time.
 * All constructors are annotated with {@link ApiStatus.Internal} to indicate this.
 * @param tag The iota encoded by Hex Casting's typed codec.
 * @param display The formatted iota for use in tooltips. For patterns (including those nested in
 *                lists), this is the pattern's name as calculated on the server, so that per-world
 *                patterns and special handlers can be displayed with their actual names instead of
 *                just the raw angle signature.
 * @param hexpatternSource The iota converted to a plain string in {@code .hexpattern} format.
 * @param index The index of this iota in the list.
 * @param depth The number of unclosed Introspection patterns preceding this iota.
 */
public record SplicingTableIotaClientView(
    @NotNull CompoundTag tag,
    @NotNull Component display,
    @NotNull String hexpatternSource,
    int index,
    int depth,
    boolean isSubIota
) {
    @ApiStatus.Internal
    public SplicingTableIotaClientView {}

    @ApiStatus.Internal
    public SplicingTableIotaClientView(
        @NotNull CompoundTag tag,
        @NotNull Component display,
        @NotNull String hexpatternSource,
        int index,
        int depth
    ) {
        this(tag, display, hexpatternSource, index, depth, false);
    }

    @ApiStatus.Internal
    public SplicingTableIotaClientView(
        @NotNull Iota iota,
        @NotNull CastingEnvironment env,
        int index,
        int depth
    ) {
        this(
            encodeTag(iota, env.getWorld().registryAccess()),
            ExtensionsKt.displayWithPatternName(iota, env),
            ExtensionsKt.toHexpatternSource(iota, env),
            index,
            depth
        );
    }

    @Nullable
    public Tag getData() {
        if (tag.contains("list", Tag.TAG_LIST)) return tag.get("list");
        if (tag.contains("value")) return tag.get("value");
        return tag;
    }

    @Nullable
    public IotaType<?> getIotaType() {
        var id = ResourceLocation.tryParse(tag.getString("type"));
        return id != null ? HexIotaTypes.REGISTRY.get(id) : null;
    }

    @ApiStatus.Internal
    @NotNull
    public Component decodeDisplay(@NotNull HolderLookup.Provider registries) {
        return decodeDisplay(tag, registries);
    }

    private static Component decodeDisplay(CompoundTag tag, HolderLookup.Provider registries) {
        return IotaType.TYPED_CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag)
            .result().map(Iota::display).orElseGet(IotaType::brokenIota);
    }

    @ApiStatus.Internal
    @NotNull
    public static CompoundTag encodeTag(@NotNull Iota iota, HolderLookup.Provider registries) {
        return (CompoundTag) IotaType.TYPED_CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), iota)
            .resultOrPartial(error -> HexDebug.LOGGER.warn("Failed to encode an iota for the splicing table: {}", error))
            .orElseGet(CompoundTag::new);
    }

    @ApiStatus.Internal
    @NotNull
    public static SplicingTableIotaClientView subIota(@NotNull CompoundTag tag, HolderLookup.Provider registries) {
        return new SplicingTableIotaClientView(
            tag,
            decodeDisplay(tag, registries),
            "",
            0,
            0,
            true
        );
    }
}

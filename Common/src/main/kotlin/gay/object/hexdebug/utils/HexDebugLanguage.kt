package gay.`object`.hexdebug.utils

import at.petrak.hexcasting.api.HexAPI
import gay.`object`.hexdebug.HexDebug
import net.minecraft.locale.Language
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.contents.TranslatableContents
import java.util.IllegalFormatException
import java.util.Locale
import java.util.Optional

/** Resolves plain text for the debug adapter and exports without changing Minecraft's global language. */
internal enum class HexDebugLanguage(private val code: String) {
    ENGLISH("en_us"),
    RUSSIAN("ru_ru");

    private val translations: Map<String, String> by lazy {
        buildMap {
            if (this@HexDebugLanguage == RUSSIAN) putAll(ENGLISH.translations)
            for ((owner, namespace) in listOf(HexAPI::class.java to "hexcasting", HexDebug::class.java to HexDebug.MODID)) {
                owner.getResourceAsStream("/assets/$namespace/lang/$code.json")?.use { stream ->
                    Language.loadFromJson(stream) { key, text -> put(key, text) }
                }
            }
        }
    }

    fun debuggerText(key: String, vararg args: Any): String =
        render(Component.translatable("hexdebug.dap.$key", *args))

    fun render(component: Component): String = buildString {
        val contents = component.contents
        if (contents is TranslatableContents) {
            val template = translations[contents.key]
                ?: Language.getInstance().getOrDefault(contents.key, contents.fallback ?: contents.key)
            val args = contents.args.map { if (it is Component) render(it) else it }.toTypedArray()
            append(try {
                String.format(Locale.ROOT, template, *args)
            } catch (_: IllegalFormatException) {
                template
            })
        } else {
            contents.visit { text ->
                append(text)
                Optional.empty<Unit>()
            }
        }
        component.siblings.forEach { append(render(it)) }
    }

    companion object {
        fun forLocale(locale: String?): HexDebugLanguage = when (locale?.substringBefore('-')?.substringBefore('_')?.lowercase()) {
            "ru" -> RUSSIAN
            else -> ENGLISH
        }
    }
}

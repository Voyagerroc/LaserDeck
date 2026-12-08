package com.voyagerroc.laserdeck.ptt

import android.content.Context

/**
 * Text for code that has no Context of its own: the on-screen system log,
 * transport status and error messages raised from the audio/link layers.
 *
 * Every user-visible sentence lives in strings.xml (English fallback in
 * values/, Turkish in values-tr/). [init] is called from the service and the
 * activity; the application resources follow the per-app language, so a line
 * is written in the language that is active when it is produced.
 *
 * In plain JVM unit tests there is no Context: [of] then returns a stable
 * placeholder instead of throwing, so the logic under test keeps running.
 */
object Txt {
    @Volatile
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun of(id: Int, vararg args: Any?): String {
        val c = appContext ?: return "#$id" + if (args.isEmpty()) "" else args.joinToString(prefix = " [", postfix = "]")
        return if (args.isEmpty()) c.getString(id) else c.getString(id, *args)
    }
}

package com.voyagerroc.laserdeck.ptt.update

import android.app.Activity
import android.view.View
import android.widget.Button
import android.widget.TextView
import kotlinx.coroutines.CoroutineScope

/**
 * Play dağıtımı: uygulama içi güncelleme YOK.
 *
 * Güncellemeleri yalnızca Google Play yapar. Bu sürümde INTERNET izni ve
 * UpdateChecker bulunmaz; güncelleme şeridi hep gizli kalır.
 */
object UpdatePrompt {
    @Suppress("UNUSED_PARAMETER")
    fun start(
        activity: Activity,
        scope: CoroutineScope,
        banner: View,
        text: TextView,
        button: Button,
        dismiss: TextView
    ) {
        banner.visibility = View.GONE
    }
}

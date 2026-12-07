package com.voyagerroc.laserdeck.ptt.call

/**
 * Ön plan servisi (FGS) tipi ve gelen çağrı ekranı kararları.
 *
 * Saf işlevler: Android'e dokunmaz, JVM testinde doğrudan sınanır
 * (ForegroundPolicyTest). PttService yalnızca bu kararları uygular.
 */
object ForegroundPolicy {

    /** ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE (API 29). */
    const val TYPE_CONNECTED_DEVICE = 0x10

    /** ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE (API 30). */
    const val TYPE_MICROPHONE = 0x80

    private const val SDK_R = 30
    private const val SDK_U = 34

    /** Mikrofon tipini eklemeyi kim istiyor. */
    enum class Trigger {
        /** Çağrı durumu kendiliğinden değişti (karşı taraf aradı, yanıtladı...). */
        STATE_CHANGE,

        /** Kullanıcı arama başlattı (ekrandaki ARA düğmesi). */
        USER_PLACE_CALL,

        /** Kullanıcı yanıtladı (ekrandaki ya da bildirimdeki YANITLA). */
        USER_ANSWER,

        /** Uygulama ön plana geldi (onResume). */
        UI_VISIBLE
    }

    /** Bu çağrı durumunda mikrofon gerçekten kullanılıyor/kullanılacak mı. */
    fun callUsesMicrophone(state: CallState): Boolean =
        state is CallState.Dialing || state is CallState.Active

    /**
     * Mikrofon tipini şimdi eklemeye çalışmalı mıyız?
     *
     * Android 14+ "while-in-use" kuralı: microphone tipli FGS ancak uygulama
     * ön plandayken ya da kullanıcı etkileşiminin (bildirim eylemi dahil)
     * hemen ardından başlatılabilir/yükseltilebilir. Gelen çağrı çalarken
     * uygulama çoğunlukla arka plandadır; o anda denemek SecurityException
     * verir ve mikrofon zaten kullanılmıyordur. Bu yüzden:
     *  - Incoming: asla (yanıtlanınca USER_ANSWER ile eklenir)
     *  - kullanıcı eylemi: her zaman
     *  - kendiliğinden değişim / ön plana dönüş: yalnızca uygulama görünürken
     *    ve çağrı mikrofonu kullanıyorsa.
     */
    fun shouldAddMicrophone(state: CallState, trigger: Trigger, uiVisible: Boolean): Boolean =
        when (trigger) {
            Trigger.USER_PLACE_CALL -> true
            Trigger.USER_ANSWER -> state is CallState.Incoming || state is CallState.Active
            Trigger.STATE_CHANGE, Trigger.UI_VISIBLE ->
                uiVisible && callUsesMicrophone(state)
        }

    /** Çağrı bittiğinde mikrofon tipi bırakılmalı mı (gereksiz yere kalmasın). */
    fun shouldDropMicrophone(state: CallState, micTypeActive: Boolean): Boolean =
        micTypeActive && (state is CallState.Idle || state is CallState.Ended)

    /** startForeground'a verilecek tip maskesi. API 29'a bilinmeyen bit gönderilmez. */
    fun serviceTypes(sdkInt: Int, withMicrophone: Boolean): Int {
        var types = TYPE_CONNECTED_DEVICE
        if (withMicrophone && sdkInt >= SDK_R) types = types or TYPE_MICROPHONE
        return types
    }

    /**
     * Gelen çağrıda tam ekran intent kullanılabilir mi. API 34+ izin
     * kullanıcı/Play tarafından geri alınabilir; o zaman heads-up bildirime düşülür.
     */
    fun useFullScreenIntent(sdkInt: Int, canUseFullScreenIntent: Boolean): Boolean =
        sdkInt < SDK_U || canUseFullScreenIntent

    /** Kullanıcıya "tam ekran çağrı iznini aç" önerisi gösterilmeli mi. */
    fun shouldPromptFullScreenIntent(
        sdkInt: Int,
        canUseFullScreenIntent: Boolean,
        dismissed: Boolean
    ): Boolean = sdkInt >= SDK_U && !canUseFullScreenIntent && !dismissed
}

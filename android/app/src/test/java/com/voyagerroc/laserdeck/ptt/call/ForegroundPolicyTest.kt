package com.voyagerroc.laserdeck.ptt.call

import com.voyagerroc.laserdeck.ptt.audio.CallAudioSession
import com.voyagerroc.laserdeck.ptt.call.ForegroundPolicy.Trigger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ForegroundPolicyTest {

    private val incoming = CallState.Incoming("B")
    private val dialing = CallState.Dialing("B", remoteRinging = false)
    private val active = CallState.Active("B", 0L, 1, CallAudioSession.Effects())
    private val ended = CallState.Ended(CallState.Reason.HUNG_UP)

    @Test
    fun `incoming call never adds microphone type on its own`() {
        // Android 14+: arka planda çalan gelen çağrıda microphone FGS reddedilir.
        assertFalse(ForegroundPolicy.shouldAddMicrophone(incoming, Trigger.STATE_CHANGE, uiVisible = false))
        assertFalse(ForegroundPolicy.shouldAddMicrophone(incoming, Trigger.STATE_CHANGE, uiVisible = true))
        assertFalse(ForegroundPolicy.shouldAddMicrophone(incoming, Trigger.UI_VISIBLE, uiVisible = true))
    }

    @Test
    fun `user answer adds microphone even from the notification`() {
        assertTrue(ForegroundPolicy.shouldAddMicrophone(incoming, Trigger.USER_ANSWER, uiVisible = false))
        assertTrue(ForegroundPolicy.shouldAddMicrophone(incoming, Trigger.USER_ANSWER, uiVisible = true))
        // Çağrı yokken "yanıtla" bir şey açmaz.
        assertFalse(ForegroundPolicy.shouldAddMicrophone(CallState.Idle, Trigger.USER_ANSWER, uiVisible = true))
    }

    @Test
    fun `user placing a call adds microphone`() {
        assertTrue(ForegroundPolicy.shouldAddMicrophone(CallState.Idle, Trigger.USER_PLACE_CALL, uiVisible = true))
    }

    @Test
    fun `background state change does not try microphone, foreground does`() {
        assertFalse(ForegroundPolicy.shouldAddMicrophone(active, Trigger.STATE_CHANGE, uiVisible = false))
        assertTrue(ForegroundPolicy.shouldAddMicrophone(active, Trigger.STATE_CHANGE, uiVisible = true))
        assertTrue(ForegroundPolicy.shouldAddMicrophone(dialing, Trigger.UI_VISIBLE, uiVisible = true))
        assertFalse(ForegroundPolicy.shouldAddMicrophone(ended, Trigger.UI_VISIBLE, uiVisible = true))
        assertFalse(ForegroundPolicy.shouldAddMicrophone(CallState.Idle, Trigger.UI_VISIBLE, uiVisible = true))
    }

    @Test
    fun `microphone type is dropped when the call ends`() {
        assertTrue(ForegroundPolicy.shouldDropMicrophone(CallState.Idle, micTypeActive = true))
        assertTrue(ForegroundPolicy.shouldDropMicrophone(ended, micTypeActive = true))
        assertFalse(ForegroundPolicy.shouldDropMicrophone(active, micTypeActive = true))
        assertFalse(ForegroundPolicy.shouldDropMicrophone(CallState.Idle, micTypeActive = false))
    }

    @Test
    fun `service type mask respects api levels`() {
        assertEquals(0x10, ForegroundPolicy.serviceTypes(29, withMicrophone = true))
        assertEquals(0x10, ForegroundPolicy.serviceTypes(34, withMicrophone = false))
        assertEquals(0x10 or 0x80, ForegroundPolicy.serviceTypes(30, withMicrophone = true))
        assertEquals(0x10 or 0x80, ForegroundPolicy.serviceTypes(36, withMicrophone = true))
    }

    @Test
    fun `type constants match the platform`() {
        // Derleme zamanı sabitleri: android.jar taslağında da gerçek değerleri taşır.
        assertEquals(
            android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE,
            ForegroundPolicy.TYPE_CONNECTED_DEVICE
        )
        assertEquals(
            android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE,
            ForegroundPolicy.TYPE_MICROPHONE
        )
    }

    @Test
    fun `full screen intent falls back when permission revoked`() {
        assertTrue(ForegroundPolicy.useFullScreenIntent(33, canUseFullScreenIntent = false))
        assertTrue(ForegroundPolicy.useFullScreenIntent(34, canUseFullScreenIntent = true))
        assertFalse(ForegroundPolicy.useFullScreenIntent(34, canUseFullScreenIntent = false))
    }

    @Test
    fun `full screen prompt shown once on api 34+ when revoked`() {
        assertTrue(ForegroundPolicy.shouldPromptFullScreenIntent(34, canUseFullScreenIntent = false, dismissed = false))
        assertFalse(ForegroundPolicy.shouldPromptFullScreenIntent(34, canUseFullScreenIntent = false, dismissed = true))
        assertFalse(ForegroundPolicy.shouldPromptFullScreenIntent(34, canUseFullScreenIntent = true, dismissed = false))
        assertFalse(ForegroundPolicy.shouldPromptFullScreenIntent(33, canUseFullScreenIntent = false, dismissed = false))
    }
}

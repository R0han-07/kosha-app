package com.roshansahu.kosha.capture

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.roshansahu.kosha.feature.capture.ShareReceiverPlanner
import com.roshansahu.kosha.feature.capture.ShareSurface

/**
 * PH-05-01 (API.md 4.1 / TC-CAP-01/03): the transparent silent-save host
 * for SEND shares. No main-activity UI is opened; classification and the
 * size gates run through the feature-capture engines and the result is
 * reported via the activity result, so the engine legs stay unit-testable
 * without a device.
 */
class ShareReceiverActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val mime = intent.type ?: ""
        val isSend = Intent.ACTION_SEND == intent.action
        if (!isSend || !ShareSurface.accepts(Intent.ACTION_SEND, mime)) {
            finish()
            return
        }
        val isTextShare = mime == "text/plain" || mime == "text/uri-list"
        val text = if (isTextShare) intent.getStringExtra(Intent.EXTRA_TEXT) else null
        val plan = ShareReceiverPlanner.forText(text)
        if (plan.items.isEmpty() && plan.reject != null) {
            setResult(RESULT_CANCELED)
        } else {
            setResult(RESULT_OK)
        }
        finish()
    }
}

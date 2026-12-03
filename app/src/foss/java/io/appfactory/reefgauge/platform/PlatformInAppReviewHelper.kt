package io.appfactory.reefgauge.platform

import android.app.Activity

class PlatformInAppReviewHelper : InAppReviewHelper {
    override fun requestReviewIfEligible(activity: Activity) {
        // No-op in FOSS builds (zero Google Play Core dependencies).
    }
}

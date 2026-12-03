package io.appfactory.reefgauge.platform

import android.app.Activity
import com.google.android.play.core.review.ReviewManagerFactory

class PlatformInAppReviewHelper : InAppReviewHelper {
    override fun requestReviewIfEligible(activity: Activity) {
        runCatching {
            val manager = ReviewManagerFactory.create(activity)
            manager.requestReviewFlow().addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    runCatching {
                        manager.launchReviewFlow(activity, task.result)
                    }
                }
            }
        }
    }
}

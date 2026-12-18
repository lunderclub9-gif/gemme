package com.example.game

/**
 * Frequency policy for optional interstitials. The game currently ships with ads disabled:
 * no AdMob SDK, App ID or ad unit IDs are configured, so [DisabledAdGate] is always used.
 * This policy exists so a future real integration cannot show ads during gameplay, dialogue
 * or the first chapter, and cannot exceed the agreed frequency cap.
 */
object AdPolicy {
    const val MIN_CHAPTERS_PER_INTERSTITIAL = 3
    const val MIN_INTERVAL_MILLIS = 10 * 60 * 1000L

    fun canShowInterstitial(
        completedChapters: Int,
        lastInterstitialAtMillis: Long,
        nowMillis: Long,
    ): Boolean {
        if (completedChapters < MIN_CHAPTERS_PER_INTERSTITIAL) return false
        if (lastInterstitialAtMillis <= 0L) return true
        if (nowMillis < lastInterstitialAtMillis) return false
        return nowMillis - lastInterstitialAtMillis >= MIN_INTERVAL_MILLIS
    }

    /** Number of completed chapters should be a multiple of the cap when an ad is shown. */
    fun isNaturalChapterTransition(completedChapters: Int): Boolean =
        completedChapters > 0 && completedChapters % MIN_CHAPTERS_PER_INTERSTITIAL == 0
}

/** Integration point for optional ads. Ads are never required to play, retry or progress. */
interface AdGate {
    val adsEnabled: Boolean
    /** Called only on natural chapter transitions, never during gameplay. */
    fun onChapterCompleted(completedChapters: Int, nowMillis: Long): Boolean
    fun release() {}
}

/** Default gate. No ad network is initialised and nothing is ever shown. */
object DisabledAdGate : AdGate {
    override val adsEnabled: Boolean get() = false
    private var lastShownAt = 0L

    override fun onChapterCompleted(completedChapters: Int, nowMillis: Long): Boolean {
        if (!adsEnabled) return false
        if (!AdPolicy.isNaturalChapterTransition(completedChapters)) return false
        if (!AdPolicy.canShowInterstitial(completedChapters, lastShownAt, nowMillis)) return false
        lastShownAt = nowMillis
        return true
    }
}

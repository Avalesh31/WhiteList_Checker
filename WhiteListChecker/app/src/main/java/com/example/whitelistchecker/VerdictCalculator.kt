package com.example.whitelistchecker

enum class VerdictColor {
    GREEN,
    YELLOW,
    RED
}

data class VerdictInput(
    val whiteAvailablePercent: Int,
    val blackBlockedPercent: Int,
    val keyWhiteAvailable: Int,
    val keyWhiteTotal: Int
)

data class VerdictResult(
    val verdict: VerdictColor,
    val keyWhiteUnavailable: Int
)

fun calculateVerdict(input: VerdictInput): VerdictResult {
    val whitePercent = input.whiteAvailablePercent.coerceIn(0, 100)
    val blackPercent = input.blackBlockedPercent.coerceIn(0, 100)
    val keyTotal = input.keyWhiteTotal.coerceAtLeast(0)
    val keyAvailable = input.keyWhiteAvailable.coerceIn(0, keyTotal)
    val keyUnavailable = keyTotal - keyAvailable

    val keyGreen = keyAvailable == keyTotal || (keyTotal >= 7 && keyAvailable >= 6)
    val keyYellow = keyUnavailable in 1..2
    val keyRed = keyUnavailable >= 3

    val verdict = when {
        keyRed || whitePercent < 65 || blackPercent < 60 -> VerdictColor.RED
        whitePercent >= 88 && blackPercent >= 85 && keyGreen -> VerdictColor.GREEN
        whitePercent in 65..87 || blackPercent in 60..84 || keyYellow -> VerdictColor.YELLOW
        else -> VerdictColor.RED
    }

    return VerdictResult(
        verdict = verdict,
        keyWhiteUnavailable = keyUnavailable
    )
}

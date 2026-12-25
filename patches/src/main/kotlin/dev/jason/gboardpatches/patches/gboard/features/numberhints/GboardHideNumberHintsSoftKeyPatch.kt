package dev.jason.gboardpatches.patches.gboard.features.numberhints

import dev.jason.gboardpatches.patches.gboard.shared.GboardSoftKeyFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardSoftKeyFamilyFeaturePatch

internal val gboardHideNumberHintsSoftKeyPatch = gboardSoftKeyFamilyFeaturePatch(
    description = "Hide QWERTY number hints after SoftKeyView bind while retaining long-press actions.",
    feature = GboardSoftKeyFamilyFeature.HIDE_NUMBER_HINTS,
)

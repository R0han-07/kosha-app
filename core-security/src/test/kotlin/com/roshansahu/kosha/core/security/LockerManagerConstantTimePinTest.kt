package com.roshansahu.kosha.core.security

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Source-level pin: the three verifier compares in LockerManager
 * (unlock, VAL-56 configure, change, disable) must call MessageDigest.isEqual —
 * the constant-time comparison the threat model relies on (TH-03:
 * timing side-channel). A functional test cannot observe constant-time
 * behaviour (Arrays.equals returns the same boolean), so the mutant that
 * swaps the compare is killed HERE, by asserting the call sites:
 * every `verifier` comparison uses MessageDigest.isEqual and none uses
 * Arrays.equals / contentEquals. Mutation evidence: swapping the unlock
 * compare to Arrays.equals made this test fail while the functional
 * suite stayed green — that survival is exactly why this pin exists.
 */
class LockerManagerConstantTimePinTest {
    @Test
    fun `verifier compares use MessageDigest-dot-isEqual and never Arrays equals`() {
        val src =
            java.io
                .File(
                    "src/main/kotlin/com/roshansahu/kosha/core/security/LockerManager.kt",
                ).readText()
        val compareCount = Regex("MessageDigest\\.isEqual\\(").findAll(src).count()
        assertTrue(
            "expected 4 MessageDigest.isEqual call sites (unlock, VAL-56, change, disable), found $compareCount",
            compareCount == 4,
        )
        assertTrue(
            "verifier must never be compared with Arrays.equals",
            !Regex("Arrays\\.equals\\(").containsMatchIn(src),
        )
        assertTrue(
            "verifier must never be compared with contentEquals",
            !Regex("contentEquals\\(").containsMatchIn(src),
        )
    }
}

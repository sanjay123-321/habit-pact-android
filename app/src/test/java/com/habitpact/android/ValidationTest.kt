package com.habitpact.android

import com.habitpact.android.data.remote.PactDto
import com.habitpact.android.ui.auth.Validation
import com.habitpact.android.ui.home.streakHint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidationTest {

    @Test
    fun register_rejectsShortUsername() {
        assertNotNull(Validation.register("ab", "a@b.com", "password1"))
    }

    @Test
    fun register_rejectsBadEmail() {
        assertNotNull(Validation.register("sanjay", "not-an-email", "password1"))
    }

    @Test
    fun register_rejectsShortPassword() {
        assertNotNull(Validation.register("sanjay", "a@b.com", "short"))
    }

    @Test
    fun register_acceptsValidInput() {
        assertNull(Validation.register("sanjay", "sanjay@example.com", "password1"))
    }

    @Test
    fun pact_rejectsPactWithYourself() {
        assertNotNull(Validation.pact("Sanjay", "Read", myUsername = "sanjay"))
    }

    @Test
    fun pact_acceptsValidInput() {
        assertNull(Validation.pact("priya", "Read 20 minutes", myUsername = "sanjay"))
    }

    private fun pact(me: Boolean, partner: Boolean) = PactDto(
        id = 1, habitName = "Read", partnerUsername = "priya", streakCount = 3,
        startDate = "2026-12-01", checkedInToday = me, partnerCheckedInToday = partner,
    )

    @Test
    fun streakHint_bothCheckedIn() {
        assertEquals("You both checked in today. Streak is safe.", streakHint(pact(me = true, partner = true)))
    }

    @Test
    fun streakHint_waitingOnPartner() {
        assertTrue(streakHint(pact(me = true, partner = false)).contains("Waiting for priya"))
    }

    @Test
    fun streakHint_yourTurn() {
        assertTrue(streakHint(pact(me = false, partner = true)).contains("Your turn"))
    }
}

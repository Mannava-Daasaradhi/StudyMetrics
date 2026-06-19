package com.studytrack.india.domain.usecase.subject

import com.studytrack.india.domain.model.Subject
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Mid-year opening-balance validation shared by Create/Update subject use cases. */
class BaselineValidationTest {

    @Test
    fun `zero held and zero attended is valid (no baseline)`() {
        assertTrue(isValidBaseline(priorHeld = 0, priorAttended = 0))
    }

    @Test
    fun `attended equal to held is valid (perfect attendance)`() {
        assertTrue(isValidBaseline(priorHeld = 40, priorAttended = 40))
    }

    @Test
    fun `partial attendance is valid`() {
        assertTrue(isValidBaseline(priorHeld = 80, priorAttended = 60))
    }

    @Test
    fun `attended greater than held is invalid`() {
        assertFalse(isValidBaseline(priorHeld = 50, priorAttended = 51))
    }

    @Test
    fun `negative values are invalid`() {
        assertFalse(isValidBaseline(priorHeld = -1, priorAttended = 0))
        assertFalse(isValidBaseline(priorHeld = 10, priorAttended = -1))
    }

    @Test
    fun `held above the sanity cap is invalid`() {
        assertFalse(isValidBaseline(priorHeld = Subject.MAX_PRIOR_SESSIONS + 1, priorAttended = 0))
    }

    @Test
    fun `held attended only with no held is invalid`() {
        // Attended without a held denominator can't be a valid baseline.
        assertFalse(isValidBaseline(priorHeld = 0, priorAttended = 5))
    }
}

package com.smartaction.app.domain.usecase

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class CheckSensitiveDataUseCaseTest {

    private lateinit var useCase: CheckSensitiveDataUseCase

    @Before
    fun setup() {
        useCase = CheckSensitiveDataUseCase()
    }

    @Test
    fun `detects credit card numbers`() {
        val text = "My card is 4532 1234 5678 9010"
        assertTrue(useCase(text))
    }

    @Test
    fun `detects credit card without spaces`() {
        val text = "Card: 4532123456789010"
        assertTrue(useCase(text))
    }

    @Test
    fun `detects SSN`() {
        val text = "SSN: 123-45-6789"
        assertTrue(useCase(text))
    }

    @Test
    fun `allows normal text`() {
        val text = "Find pizza near me"
        assertFalse(useCase(text))
    }

    @Test
    fun `allows numbers that are not sensitive`() {
        val text = "Call me at 555-1234"
        assertFalse(useCase(text))
    }

    @Test
    fun `handles empty text`() {
        val text = ""
        assertFalse(useCase(text))
    }
}

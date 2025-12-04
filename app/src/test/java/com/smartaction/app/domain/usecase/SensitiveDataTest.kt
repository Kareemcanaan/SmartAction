package com.smartaction.app.domain.usecase

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for CheckSensitiveDataUseCase
 * Tests the domain layer's ability to detect sensitive information
 */
class SensitiveDataTest {

    private lateinit var checkSensitiveDataUseCase: CheckSensitiveDataUseCase

    @Before
    fun setup() {
        checkSensitiveDataUseCase = CheckSensitiveDataUseCase()
    }

    @Test
    fun `Scenario A - detects fake credit card number as unsafe`() {
        // Given: A string with a fake credit card number
        val text = "4532 1234 5678 9012"
        
        // When: Checking if it contains sensitive data
        val isSensitive = checkSensitiveDataUseCase(text)
        
        // Then: It should return true (unsafe - contains sensitive data)
        assertTrue("Credit card should be detected as sensitive", isSensitive)
    }

    @Test
    fun `Scenario B - normal string is safe`() {
        // Given: A normal string
        val text = "Hello world"
        
        // When: Checking if it contains sensitive data
        val isSensitive = checkSensitiveDataUseCase(text)
        
        // Then: It should return false (safe - no sensitive data)
        assertFalse("Normal text should be safe", isSensitive)
    }

    @Test
    fun `Scenario C - detects fake SSN as unsafe`() {
        // Given: A string with a fake SSN
        val text = "123-45-6789"
        
        // When: Checking if it contains sensitive data
        val isSensitive = checkSensitiveDataUseCase(text)
        
        // Then: It should return true (unsafe - contains sensitive data)
        assertTrue("SSN should be detected as sensitive", isSensitive)
    }

    @Test
    fun `detects credit card in sentence context`() {
        val text = "My credit card number is 4532 1234 5678 9012 please help"
        assertTrue("Credit card in sentence should be detected", checkSensitiveDataUseCase(text))
    }

    @Test
    fun `detects SSN in sentence context`() {
        val text = "My SSN is 123-45-6789 for verification"
        assertTrue("SSN in sentence should be detected", checkSensitiveDataUseCase(text))
    }

    @Test
    fun `allows phone numbers`() {
        val text = "Call me at 555-123-4567"
        assertFalse("Phone numbers should be allowed", checkSensitiveDataUseCase(text))
    }

    @Test
    fun `allows addresses`() {
        val text = "123 Main Street, New York"
        assertFalse("Addresses should be allowed", checkSensitiveDataUseCase(text))
    }

    @Test
    fun `handles empty string`() {
        val text = ""
        assertFalse("Empty string should be safe", checkSensitiveDataUseCase(text))
    }

    @Test
    fun `handles whitespace only`() {
        val text = "   "
        assertFalse("Whitespace should be safe", checkSensitiveDataUseCase(text))
    }
}

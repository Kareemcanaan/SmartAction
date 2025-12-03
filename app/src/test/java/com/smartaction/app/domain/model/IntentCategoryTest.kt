package com.smartaction.app.domain.model

import org.junit.Assert.*
import org.junit.Test

class IntentCategoryTest {

    @Test
    fun `parses NAVIGATION correctly`() {
        assertEquals(IntentCategory.NAVIGATION, IntentCategory.fromString("NAVIGATION"))
        assertEquals(IntentCategory.NAVIGATION, IntentCategory.fromString("navigation"))
        assertEquals(IntentCategory.NAVIGATION, IntentCategory.fromString(" Navigation "))
    }

    @Test
    fun `parses SHOPPING correctly`() {
        assertEquals(IntentCategory.SHOPPING, IntentCategory.fromString("SHOPPING"))
        assertEquals(IntentCategory.SHOPPING, IntentCategory.fromString("shopping"))
    }

    @Test
    fun `parses CODING correctly`() {
        assertEquals(IntentCategory.CODING, IntentCategory.fromString("CODING"))
        assertEquals(IntentCategory.CODING, IntentCategory.fromString("coding"))
    }

    @Test
    fun `defaults to GENERAL for unknown input`() {
        assertEquals(IntentCategory.GENERAL, IntentCategory.fromString("unknown"))
        assertEquals(IntentCategory.GENERAL, IntentCategory.fromString(""))
        assertEquals(IntentCategory.GENERAL, IntentCategory.fromString("random text"))
    }

    @Test
    fun `parses GENERAL explicitly`() {
        assertEquals(IntentCategory.GENERAL, IntentCategory.fromString("GENERAL"))
        assertEquals(IntentCategory.GENERAL, IntentCategory.fromString("general"))
    }
}

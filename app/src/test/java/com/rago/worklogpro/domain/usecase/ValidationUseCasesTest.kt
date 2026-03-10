package com.rago.worklogpro.domain.usecase

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidationUseCasesTest {

    private val validateEmail = ValidateEmailUseCase()
    private val validatePassword = ValidatePasswordUseCase()

    @Test
    fun `email with empty string returns error`() {
        val result = validateEmail("")
        assertFalse(result.successful)
        assertNotNull(result.errorMessage)
    }

    @Test
    fun `email without at symbol returns error`() {
        val result = validateEmail("testexample.com")
        assertFalse(result.successful)
    }

    @Test
    fun `valid email returns success`() {
        val result = validateEmail("test@example.com")
        assertTrue(result.successful)
    }

    @Test
    fun `password too short returns error`() {
        val result = validatePassword("123a")
        assertFalse(result.successful)
    }

    @Test
    fun `password without numbers returns error`() {
        val result = validatePassword("abcdefgh")
        assertFalse(result.successful)
    }

    @Test
    fun `valid password returns success`() {
        val result = validatePassword("password123")
        assertTrue(result.successful)
    }
}

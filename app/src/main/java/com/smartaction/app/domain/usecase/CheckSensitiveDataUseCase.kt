package com.smartaction.app.domain.usecase

class CheckSensitiveDataUseCase {
    
    private val creditCardRegex = Regex(
        "\\b(?:\\d[ -]*?){13,19}\\b"
    )
    
    private val ssnRegex = Regex(
        "\\b\\d{3}-\\d{2}-\\d{4}\\b"
    )
    
    operator fun invoke(text: String): Boolean {
        return creditCardRegex.containsMatchIn(text) || 
               ssnRegex.containsMatchIn(text)
    }
}

package com.habitpact.android.ui.auth

/** Input checks done on the phone before calling the server. Returns an error message or null. */
object Validation {

    private val EMAIL = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    fun login(username: String, password: String): String? = when {
        username.isBlank() -> "Enter your username."
        password.isBlank() -> "Enter your password."
        else -> null
    }

    fun register(username: String, email: String, password: String): String? = when {
        username.trim().length < 3 -> "Username must be at least 3 characters."
        !EMAIL.matches(email.trim()) -> "Enter a valid email address."
        password.length < 8 -> "Password must be at least 8 characters."
        else -> null
    }

    fun pact(partnerUsername: String, habitName: String, myUsername: String): String? = when {
        habitName.isBlank() -> "Give the habit a name."
        habitName.trim().length > 60 -> "Keep the habit name under 60 characters."
        partnerUsername.isBlank() -> "Enter your partner's username."
        partnerUsername.trim().equals(myUsername, ignoreCase = true) -> "You can't make a pact with yourself."
        else -> null
    }
}

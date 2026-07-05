package model.auth

data class PasswordChangeLog(
    val oldPass: String = "******",
    val timestamp: Long = 0L,
    val dateString: String = ""
)
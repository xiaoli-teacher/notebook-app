package com.example.myapplication1.utils

import org.mindrot.jbcrypt.BCrypt

fun hashPassword(password: String): String {
    return BCrypt.hashpw(password, BCrypt.gensalt())
}

fun checkPassword(inputPassword: String, storedHash: String): Boolean {
    return BCrypt.checkpw(inputPassword, storedHash)
}
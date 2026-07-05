package com.example.parcial_sebastiangranoblesardila.viewmodel

sealed class AuthState {
    object IDLE : AuthState()
    object LOADING : AuthState()
    object SUCCESS : AuthState()
    object ERROR : AuthState()
}

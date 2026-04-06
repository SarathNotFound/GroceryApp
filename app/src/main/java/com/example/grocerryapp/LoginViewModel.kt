package com.example.grocerryapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class LoginViewModel : ViewModel() {

    private val _loginStatus = MutableLiveData<LoginResult>()
    val loginStatus: LiveData<LoginResult> = _loginStatus

    fun login(username: String, password: String) {
        if (username.isEmpty() || password.isEmpty()) {
            _loginStatus.value = LoginResult.Error("Fields cannot be empty")
            return
        }

        if (username == "admin" && password == "admin123") {
            _loginStatus.value = LoginResult.Success
        } else {
            _loginStatus.value = LoginResult.Error("Invalid credentials")
        }
    }

    sealed class LoginResult {
        object Success : LoginResult()
        data class Error(val message: String) : LoginResult()
    }
}
package com.polet.apilogin

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.polet.apilogin.databinding.LoginActivityBinding
import com.polet.apilogin.LoginRequest
import com.polet.apilogin.LoginResponse
import com.polet.apilogin.ApiClient
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: LoginActivityBinding
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = DataBindingUtil.setContentView(this, R.layout.login_activity)
        binding.lifecycleOwner = this
        binding.viewModel = viewModel

        viewModel.loginSuccess.observe(this) { response ->
            response?.let {
                val intent = Intent(this, MainActivity::class.java)
                intent.putExtra("usuario", it.usuario)
                startActivity(intent)
                finish()
            }
        }
    }
}

class LoginViewModel : ViewModel() {

    val username = androidx.databinding.ObservableField("")
    val password = androidx.databinding.ObservableField("")

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>(null)
    val errorMessage: LiveData<String?> = _errorMessage

    private val _loginSuccess = MutableLiveData<LoginResponse?>(null)
    val loginSuccess: LiveData<LoginResponse?> = _loginSuccess

    fun login() {
        val user = username.get() ?: ""
        val pass = password.get() ?: ""

        if (user.isEmpty() || pass.isEmpty()) {
            _errorMessage.value = "Usuario y contraseña son requeridos"
            return
        }

        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.apiService.login(LoginRequest(user, pass))
                }

                _isLoading.postValue(false)
                _loginSuccess.postValue(response)

            } catch (e: retrofit2.HttpException) {
                _isLoading.postValue(false)
                _errorMessage.postValue("Error ${e.code()}: Credenciales incorrectas")
            } catch (e: Exception) {
                _isLoading.postValue(false)
                _errorMessage.postValue("Error de conexión: ${e.message}")
            }
        }
    }
}
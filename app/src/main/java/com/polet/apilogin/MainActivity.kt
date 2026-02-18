package com.polet.apilogin

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.polet.apilogin.databinding.MainActivityBinding

// ACTIVITY
class MainActivity : AppCompatActivity() {

    private lateinit var binding: MainActivityBinding
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // DataBinding
        binding = DataBindingUtil.setContentView(this, R.layout.main_activity)
        binding.lifecycleOwner = this
        binding.viewModel = viewModel

        // Recibir el usuario que viene del Login
        val usuario = intent.getSerializableExtra("usuario") as? Usuario
        viewModel.setUserData(usuario)

        // Observar cuando cierre sesión
        viewModel.logoutEvent.observe(this) { shouldLogout ->
            if (shouldLogout) {
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
    }
}

// VIEW MODEL (DENTRO DEL MISMO ARCHIVO)
class MainViewModel : ViewModel() {

    private val _userName = MutableLiveData("Usuario")
    val userName: LiveData<String> = _userName

    private val _logoutEvent = MutableLiveData(false)
    val logoutEvent: LiveData<Boolean> = _logoutEvent

    fun setUserData(usuario: Usuario?) {
        usuario?.let {
            _userName.value = it.nombre
        }
    }

    fun logout() {
        _logoutEvent.value = true
    }
}
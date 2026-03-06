package com.example.siceboy.ui.theme

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.siceboy.data.repository.AlumnoRepository
import com.example.siceboy.viewmodels.AuthViewModel
import com.example.siceboy.viewmodels.CalificacionesViewModel
import com.example.siceboy.viewmodels.CargaViewModel
import com.example.siceboy.viewmodels.KardexViewModel
import com.example.siceboy.viewmodels.PerfilViewModel

class AppViewModelFactory(
    private val appContext: Context,
    private val repository: AlumnoRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                AuthViewModel(appContext) as T
            }
            modelClass.isAssignableFrom(PerfilViewModel::class.java) -> {
                PerfilViewModel(appContext, repository) as T
            }
            modelClass.isAssignableFrom(KardexViewModel::class.java) -> {
                KardexViewModel(appContext, repository) as T
            }
            modelClass.isAssignableFrom(CargaViewModel::class.java) -> {
                CargaViewModel(appContext, repository) as T
            }
            modelClass.isAssignableFrom(CalificacionesViewModel::class.java) -> {
                CalificacionesViewModel(appContext, repository) as T
            }
            else -> throw IllegalArgumentException("Clase ViewModel desconocida: ${modelClass.name}")
        }
    }
}
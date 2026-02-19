package com.example.siceboy.ui.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.siceboy.data.repository.AlumnoRepository
import com.example.siceboy.viewmodels.*

class AppViewModelFactory(
    private val repository: AlumnoRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                AuthViewModel(repository) as T
            }
            modelClass.isAssignableFrom(PerfilViewModel::class.java) -> {
                PerfilViewModel(repository) as T
            }
            modelClass.isAssignableFrom(KardexViewModel::class.java) -> {
                KardexViewModel(repository) as T
            }
            modelClass.isAssignableFrom(CargaViewModel::class.java) -> {
                CargaViewModel(repository) as T
            }
            modelClass.isAssignableFrom(CalificacionesViewModel::class.java) -> {
                CalificacionesViewModel(repository) as T
            }
            else -> throw IllegalArgumentException("Clase ViewModel desconocida: ${modelClass.name}")
        }
    }
}
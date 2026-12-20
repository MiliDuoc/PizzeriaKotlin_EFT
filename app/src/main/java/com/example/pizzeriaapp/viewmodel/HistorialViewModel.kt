package com.example.pizzeriaapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pizzeriaapp.datos.RepositorioPizzeria
import com.example.pizzeriaapp.di.Dependencias

class HistorialViewModel(private val repo:RepositorioPizzeria):ViewModel() {
    val eventos = repo.eventos
    companion object { val Factory:ViewModelProvider.Factory=viewModelFactory {initializer{HistorialViewModel(Dependencias.repositorio)}} }
}

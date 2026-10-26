package com.example.starwarsrandomcharacter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CharacterViewModel(private val repository: Repository): ViewModel(){
    private val _uiState = MutableStateFlow<CharacterUiState>(CharacterUiState.Idle)
    val uiState: StateFlow<CharacterUiState> = _uiState.asStateFlow()



    fun loadRandomCharacter() {
        if (_uiState.value is CharacterUiState.Loading) {
            return
        }
        _uiState.value = CharacterUiState.Loading
        viewModelScope.launch {
            try {
                val character = repository.getRandomCharacter()
                _uiState.value = CharacterUiState.Success(character)
            } catch (e: Exception) {
                _uiState.value = CharacterUiState.Error(e.message ?: "Неизвестная ошибка")
            }
        }
    }
}

class CharacterViewModelFactory(
    private val repository: Repository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CharacterViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CharacterViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

sealed class CharacterUiState {
    object Idle : CharacterUiState()
    object Loading : CharacterUiState()
    data class Success(val character: Pair<Int,Character>) : CharacterUiState()
    data class Error(val message: String) : CharacterUiState()
}
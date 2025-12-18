package com.abhinav.points

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlayerViewModel(private val repository: PlayerRepository) : ViewModel() {
    // Use stateIn to convert Flow to StateFlow

    private val _targetPoints = MutableStateFlow(100)
    val targetPoints: StateFlow<Int> = _targetPoints.asStateFlow()

    val allPlayers = repository.allPlayers.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    fun addPlayer(name: String, points: Int = 0) = viewModelScope.launch {
        repository.insert(Player(name = name, points = points))
    }

    fun updatePlayer(player: Player) = viewModelScope.launch {
        val validatedPlayer = player.copy(points = maxOf(0,player.points))
        repository.update(validatedPlayer)
    }

    fun deletePlayer(id: Int) = viewModelScope.launch {
        repository.deletePlayer(id)
    }

    fun setTargetPoints(points: Int) {
        _targetPoints.value = points
    }

    fun checkForWinner(player: Player, newPoints: Int): Boolean {
        return newPoints >= _targetPoints.value
    }

    fun checkForWinner(player: Player): Boolean {
        return player.points >= _targetPoints.value
    }

    fun deleteAllPlayers()=viewModelScope.launch {
        repository.deleteAllPlayers()
    }



    fun resetAllPoints()= viewModelScope.launch {
        repository.resetAllPoints()
    }
}
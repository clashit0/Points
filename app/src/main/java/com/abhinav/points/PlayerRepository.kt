package com.abhinav.points

import kotlinx.coroutines.flow.Flow

class PlayerRepository (private val playerDao : PlayersDao){
    val allPlayers : Flow<List<Player>> = playerDao.getAllPlayers()


    suspend fun insert(player: Player){
        playerDao.insert(player)
    }

    suspend fun update(player: Player){
        playerDao.update(player)
    }

    fun getPlayer(id:Int):Flow<Player?>{
        return playerDao.getPlayerById(id)

    }

    suspend fun deletePlayer(id:Int){
        return playerDao.deletePlayerById(id)
    }

    suspend fun deleteAllPlayers() {
        playerDao.deleteAllPlayers()
    }

    suspend fun resetAllPoints(){
        playerDao.resetAllPoints()
    }
}
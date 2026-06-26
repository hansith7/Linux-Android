package com.example.data

import kotlinx.coroutines.flow.Flow

class DistroRepository(private val distroDao: DistroDao) {
    val allDistros: Flow<List<DistroEntity>> = distroDao.getAllDistros()

    fun getDistroById(id: Int): Flow<DistroEntity?> = distroDao.getDistroById(id)

    suspend fun insertDistro(distro: DistroEntity): Long = distroDao.insertDistro(distro)

    suspend fun deleteDistro(distro: DistroEntity) = distroDao.deleteDistro(distro)

    suspend fun deleteDistroById(id: Int) = distroDao.deleteDistroById(id)
}

package cr.ac.utn.avistacr.domain.repository

import cr.ac.utn.avistacr.domain.model.Sighting

interface ISightingRepository {
    suspend fun getSightings(): List<Sighting>
    suspend fun getById(id: Long): Sighting?
    suspend fun addSighting(sighting: Sighting)
    suspend fun updateSighting(sighting: Sighting)
    suspend fun deleteSighting(id: Long)
}
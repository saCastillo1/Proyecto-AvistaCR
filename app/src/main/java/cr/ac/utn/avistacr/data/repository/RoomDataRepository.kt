package cr.ac.utn.avistacr.data.repository

import cr.ac.utn.avistacr.data.local.SightingDao
import cr.ac.utn.avistacr.data.local.toEntity
import cr.ac.utn.avistacr.domain.model.Sighting
import cr.ac.utn.avistacr.domain.repository.ISightingRepository

class RoomDataRepository(private val dao: SightingDao) : ISightingRepository {

    override suspend fun getSightings(): List<Sighting> = dao.getAll().map { it.toDomain() }

    override suspend fun getById(id: Long): Sighting? = dao.getById(id)?.toDomain()

    override suspend fun addSighting(sighting: Sighting) {
        dao.insert(sighting.copy(id = 0).toEntity())
    }

    override suspend fun updateSighting(sighting: Sighting) {
        dao.update(sighting.toEntity())
    }

    override suspend fun deleteSighting(id: Long) {
        dao.deleteById(id)
    }
}

package cr.ac.utn.avistacr.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.avistacr.domain.model.AnimalType
import cr.ac.utn.avistacr.domain.model.Location
import cr.ac.utn.avistacr.domain.model.Province
import cr.ac.utn.avistacr.domain.model.Sighting

@Entity(tableName = "tbl_sightings")
data class SightingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val species: String = "",
    val scientificName: String = "",
    val type: String = "",
    val dateMillis: Long = 0,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val placeName: String = "",
    val province: String = "",
    val notes: String = "",
    val photoUri: String? = null
) {
    fun toDomain() = Sighting(
        id = id,
        species = species,
        scientificName = scientificName,
        type = AnimalType.valueOf(type),
        dateMillis = dateMillis,
        location = Location(
            latitude = latitude,
            longitude = longitude,
            placeName = placeName,
            province = Province.valueOf(province)
        ),
        notes = notes,
        photoUri = photoUri
    )
}

fun Sighting.toEntity() = SightingEntity(
    id = id,
    species = species,
    scientificName = scientificName,
    type = type.name,
    dateMillis = dateMillis,
    latitude = location.latitude,
    longitude = location.longitude,
    placeName = location.placeName,
    province = location.province.name,
    notes = notes,
    photoUri = photoUri
)

package cr.ac.utn.avistacr.data.repository

import android.content.Context
import cr.ac.utn.avistacr.data.local.AppDatabase
import cr.ac.utn.avistacr.domain.repository.ISightingRepository

object RepositoryProvider {
    fun getSightingRepository(context: Context): ISightingRepository =
        RoomDataRepository(AppDatabase.getInstance(context).sightingDao())
}

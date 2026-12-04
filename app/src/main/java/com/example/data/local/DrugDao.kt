package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.DrugEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DrugDao {
    @Query("SELECT * FROM drugs ORDER BY isFeaturedDocDrug DESC, isAiGenerated DESC, name ASC")
    fun observeAllDrugs(): Flow<List<DrugEntity>>

    @Query("SELECT COUNT(*) FROM drugs WHERE isAiGenerated = 0")
    suspend fun getSeedDrugCount(): Int

    @Query("SELECT COUNT(*) FROM drugs WHERE id = 'gliclazida' AND targetCellType = 'CELULA_BETA_PANCREATICA'")
    suspend fun isExpandedCellSeeded(): Int

    @Query("SELECT COUNT(*) FROM drugs WHERE id = 'fostamatinibe' AND primaryOrgan = 'BACO'")
    suspend fun isEndocrineAtlasSeeded(): Int

    @Query("SELECT COUNT(*) FROM drugs WHERE isFeaturedDocDrug = 1 AND cellBiochemSteps = ''")
    suspend fun countFeaturedWithoutSteps(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(drugs: List<DrugEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDrug(drug: DrugEntity)

    @Query("DELETE FROM drugs WHERE id = :id AND isAiGenerated = 1")
    suspend fun deleteCustomDrug(id: String)
}

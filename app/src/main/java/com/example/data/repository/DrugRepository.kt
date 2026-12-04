package com.example.data.repository

import com.example.data.local.DrugDao
import com.example.data.model.DrugEntity
import com.example.data.seed.AntimicrobialDrugs
import com.example.data.seed.CnsDrugs
import com.example.data.seed.EndoOncoDrugs
import com.example.data.seed.EndocrineExocrineDrugs
import com.example.data.seed.ExpandedHumanCellDrugs
import com.example.data.seed.ExpandedMicrobeDrugs
import com.example.data.seed.FeaturedAndTbDrugs
import com.example.data.seed.ToxAndClinicalDrugs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class DrugRepository(private val drugDao: DrugDao) {
    val allDrugs: Flow<List<DrugEntity>> = drugDao.observeAllDrugs()

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        val fullSeed = FeaturedAndTbDrugs.items +
            AntimicrobialDrugs.items +
            CnsDrugs.items +
            EndoOncoDrugs.items +
            ToxAndClinicalDrugs.items +
            ExpandedHumanCellDrugs.items +
            ExpandedMicrobeDrugs.items +
            EndocrineExocrineDrugs.items
        if (drugDao.getSeedDrugCount() != fullSeed.size ||
            drugDao.isExpandedCellSeeded() == 0 ||
            drugDao.isEndocrineAtlasSeeded() == 0 ||
            drugDao.countFeaturedWithoutSteps() > 0
        ) {
            drugDao.insertAll(fullSeed)
        }
    }

    suspend fun saveCustomDrug(drug: DrugEntity) = withContext(Dispatchers.IO) {
        drugDao.insertDrug(drug)
    }

    suspend fun deleteCustomDrug(id: String) = withContext(Dispatchers.IO) {
        drugDao.deleteCustomDrug(id)
    }
}

package com.alchemist.detailing.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [ChemicalEntity::class, HistoryEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun chemicalDao(): ChemicalDao
    abstract fun historyDao(): HistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "detailing_alchemist.db"
                )
                    .addCallback(SeedCallback())
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }

        private class SeedCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                db.beginTransaction()
                try {
                    seedChemicals().forEach { c ->
                        db.execSQL(
                            "INSERT INTO chemicals(name,brand,category,volumeMl,remainingMl,priceTenge,defaultRatio,notes) VALUES(?,?,?,?,?,?,?,?)",
                            arrayOf<Any>(c.name, c.brand, c.category, c.volumeMl, c.remainingMl, c.priceTenge, c.defaultRatio, c.notes)
                        )
                    }
                    db.setTransactionSuccessful()
                } finally {
                    db.endTransaction()
                }
            }
        }

        fun seedChemicals(): List<ChemicalEntity> = listOf(
            ChemicalEntity(name = "Green Star", brand = "Koch Chemie", category = "1-? ???? (??????????)", volumeMl = 1000.0, remainingMl = 1000.0, priceTenge = 12000.0, defaultRatio = "1:10"),
            ChemicalEntity(name = "Gentle Snow Foam", brand = "Koch Chemie", category = "1-? ???? (??????????)", volumeMl = 1000.0, remainingMl = 1000.0, priceTenge = 14000.0, defaultRatio = "1:50"),
            ChemicalEntity(name = "CherryBomb", brand = "Shine Systems", category = "1-? ???? (??????????)", volumeMl = 750.0, remainingMl = 750.0, priceTenge = 6500.0, defaultRatio = "1:10"),
            ChemicalEntity(name = "IronOff", brand = "Shine Systems", category = "????? / ?????", volumeMl = 750.0, remainingMl = 750.0, priceTenge = 7500.0, defaultRatio = "1:1"),
            ChemicalEntity(name = "LeatherCleaner", brand = "Shine Systems", category = "????? / APC", volumeMl = 750.0, remainingMl = 750.0, priceTenge = 6000.0, defaultRatio = "1:5"),
            ChemicalEntity(name = "G2", brand = "Leraton", category = "2-? ???? (??????)", volumeMl = 1000.0, remainingMl = 1000.0, priceTenge = 8500.0, defaultRatio = "1:10"),
            ChemicalEntity(name = "M2", brand = "Leraton", category = "?????? / ???? / ?????????", volumeMl = 500.0, remainingMl = 500.0, priceTenge = 5500.0, defaultRatio = "1:100"),
            ChemicalEntity(name = "P1 APC", brand = "Leraton", category = "????? / APC", volumeMl = 1000.0, remainingMl = 1000.0, priceTenge = 7000.0, defaultRatio = "1:10"),
            ChemicalEntity(name = "Soda Blast", brand = "Foam Heroes", category = "1-? ???? (??????????)", volumeMl = 1000.0, remainingMl = 1000.0, priceTenge = 9000.0, defaultRatio = "1:10"),
            ChemicalEntity(name = "Bug Off", brand = "Foam Heroes", category = "2-? ???? (??????)", volumeMl = 500.0, remainingMl = 500.0, priceTenge = 5000.0, defaultRatio = "1:5"),
            ChemicalEntity(name = "Active Foam Effect", brand = "Grass", category = "1-? ???? (??????????)", volumeMl = 1000.0, remainingMl = 1000.0, priceTenge = 4500.0, defaultRatio = "1:8"),
            ChemicalEntity(name = "Q2M WetCoat", brand = "Gyeon", category = "?????? / ???? / ?????????", volumeMl = 1000.0, remainingMl = 1000.0, priceTenge = 16000.0, defaultRatio = "READY")
        )
    }
}

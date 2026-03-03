package com.example.moneysaved

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [Transacao::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transacaoDao(): TransacaoDao
}
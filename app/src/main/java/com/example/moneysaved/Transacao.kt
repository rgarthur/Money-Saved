package com.example.moneysaved

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "tabela_transacoes")
data class Transacao(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val descricao: String,
    val valor: Double,
    val data: Long, // Guardaremos o timestamp para facilitar o filtro por mês
    val categoria: String,
    val tipo: String // "Entrada" ou "Saída"
)
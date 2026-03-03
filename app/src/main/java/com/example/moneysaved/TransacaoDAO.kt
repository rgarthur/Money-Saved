package com.example.moneysaved

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TransacaoDao {

    // ADICIONAR
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(transacao: Transacao)

    // ATUALIZAR
    @Update
    suspend fun atualizar(transacao: Transacao)

    // DELETAR
    @Delete
    suspend fun deletar(transacao: Transacao)

    // LISTAR (Filtro por mês usando os timestamps de início e fim)
    @Query("SELECT * FROM tabela_transacoes ORDER BY data DESC")
    //fun listarPorMes(inicio: Long, fim: Long): Flow<List<Transacao>>
    fun listarTudo(): Flow<List<Transacao>>
}
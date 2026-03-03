package com.example.moneysaved

import java.time.YearMonth
import java.time.ZoneId

object DataUtils {
    fun obterIntervaloMes(mes: Int, ano: Int): Pair<Long, Long> {
        val yearMonth = YearMonth.of(ano, mes)

        // Início do mês (ex: 01/03/2026 00:00:00)
        val inicio = yearMonth.atDay(1)
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        // Fim do mês (ex: 31/03/2026 23:59:59)
        val fim = yearMonth.atEndOfMonth()
            .atTime(23, 59, 59)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        return Pair(inicio, fim)
    }

    fun obterTimestampAtual(): Long = System.currentTimeMillis()
}
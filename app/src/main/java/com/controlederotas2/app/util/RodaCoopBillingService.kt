package com.controlederotas2.app.util

import android.content.Context
import kotlin.math.abs

// Serviço simplificado - estrutura pronta para integração futura via HTTP
// As chamadas HTTP reais serão implementadas em momento posterior
// ou através de WorkManager em background.

object RodaCoopBillingService {

    // URLs do portal RodaCoop (para implementação futura)
    private const val LOGIN_URL = "https://canalcomunicacaorodacoop.com.br/Intranet/Login?act=3"
    private const val FATURAMENTO_URL = "https://canalcomunicacaorodacoop.com.br/Intranet/Pages/Gestao/rdCoop/FaturamentoCooperado"

    // Credenciais nao ficam no codigo. Login futuro deve usar apenas
    // configuracao local/segura informada pelo usuario.

    // Chaves SharedPreferences
    private const val PREF_LOGADO = "rodaoop_logado"
    private const val PREF_ULTIMA_ATUALIZACAO = "rodaoop_last_update"
    private const val PREF_FATURAMENTO_BRUTO = "rodaoop_billing_gross"
    private const val PREF_MES_BASE = "rodaoop_billing_month"
    private const val PREF_LEMBRETE = "rodaoop_lembrete"

    // --- MÉTODOS SIMPLIFICADOS (placeholders) ---

    /** Verifica se há dados salvos (modo simulado) */
    fun hasRecentBilling(context: Context): Boolean {
        return SharedPrefs.getBoolean(context, PREF_ULTIMA_ATUALIZACAO, false)
    }

    /** Salva dados do faturamento (modo simulado) */
    suspend fun updateBillingData(context: Context, gross: Double, monthYear: String?) {
        SharedPrefs.setBoolean(context, PREF_ULTIMA_ATUALIZACAO, true)
        SharedPrefs.setDouble(context, PREF_FATURAMENTO_BRUTO, gross)
        SharedPrefs.setString(context, PREF_MES_BASE, monthYear ?: "Desconhecido")
        SharedPrefs.setBoolean(context, PREF_LOGADO, true)
    }

    /** Retorna faturamento bruto salvo */
    fun getSavedGross(context: Context): Double {
        return SharedPrefs.getDouble(context, PREF_FATURAMENTO_BRUTO, 0.0)
    }

    /** Retorna mês base salvo */
    fun getSavedMonth(context: Context): String? {
        val month = SharedPrefs.getString(context, PREF_MES_BASE, "")
        return if (month.isNotEmpty()) month else null
    }

    /** Retorna se usuário marcou "lembrar" */
    fun getRememberLogin(context: Context): Boolean {
        return SharedPrefs.getBoolean(context, PREF_LEMBRETE, false)
    }

    /** Salva preferência de lembrar login */
    fun setRememberLogin(context: Context, remember: Boolean) {
        SharedPrefs.setBoolean(context, PREF_LEMBRETE, remember)
    }

    /** Formata valor assinado */
    fun formatSignedValue(value: Double): String {
        val sign = when {
            value > 0.005 -> "+"
            value < -0.005 -> "−"
            else -> ""
        }
        val formatted = abs(value).toString().replace(".", ",")
        return "$sign R\$ $formatted"
    }

    /** Status de comparação */
    enum class ComparisonState {
        MORE, LESS, EQUAL
    }

    /** Compara faturamento local vs RodaCoop */
    fun compareBilling(mine: Double, rodaCoop: Double?): ComparisonState? {
        return rodaCoop?.let { roda ->
            val diff = roda - mine
            when {
                diff > 0.005 -> ComparisonState.MORE
                diff < -0.005 -> ComparisonState.LESS
                else -> ComparisonState.EQUAL
            }
        }
    }
}
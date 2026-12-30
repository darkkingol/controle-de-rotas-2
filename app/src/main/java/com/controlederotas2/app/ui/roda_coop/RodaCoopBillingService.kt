package com.controlederotas2.app.ui.roda_coop

// Serviço simplificado - estrutura pronta para integração futura via HTTP
// As chamadas HTTP reais serão implementadas em momento posterior
// ou através de WorkManager em background.

object RodaCoopBillingService {

    // URLs do portal RodaCoop (para implementação futura)
    private const val LOGIN_URL = "https://canalcomunicacaorodacoop.com.br/Intranet/Login?act=3"
    private const val FATURAMENTO_URL = "https://canalcomunicacaorodacoop.com.br/Intranet/Pages/Gestao/rdCoop/FaturamentoCooperado"

    // Credenciais (para ser substituído por SharedPreferences/SecureStorage em produção)
    const val LOGIN = "Diego.almeida"
    const val SENHA = "Di110.787"

    // Chaves SharedPreferences
    private const val PREF_LOGADO = "rodaoop_logado"
    private const val PREF_ULTIMA_ATUALIZACAO = "rodaoop_last_update"
    private const val PREF_FATURAMENTO_BRUTO = "rodaoop_billing_gross"
    private const val PREF_MES_BASE = "rodaoop_billing_month"

    // --- MÉTODOS SIMPLIFICADOS (placeholders) ---

    /** Verifica se há dados salvos (modo simulado) */
    fun hasRecentBilling(context: Context): Boolean {
        SharedPrefs.getBoolean(context, PREF_ULTIMA_ATUALIZACAO, false)
    }

    /** Salva dados do faturamento (modo simulado) */
    suspend fun updateBillingData(context: Context, gross: Double, monthYear: String?) {
        SharedPrefs.setBoolean(context, PREF_ULTIMA_ATUALIZACAO, true)
        SharedPrefs.setDouble(context, PREF_FATURAMENTO_BRUTO, gross)
        SharedPrefs.setString(context, PREF_MES_BASE, monthYear ?: "Desconhecido")
        SharedPrefs.setBoolean(context, PREF_LOGADO, true)
    }

    /** Formata valor assinado */
    fun formatSignedValue(value: Double): String {
        val sign = when {
            value > 0.005 -> "+"
            value < -0.005 -> "−"
            else -> ""
        }
        val formatted = value.abs().toString().replace(".", ",")
        "$signR$ $formatted"
    }

    /** Status de comparação */
    enum class ComparisonState {
        MORE, LESS, EQUAL
    }

    /** Compara faturamento local vs RodaCoop */
    fun compareBilling(mine: Double, rodaCoop: Double?): ComparisonState? {
        rodaCoop?.let { roda ->
            val diff = roda - mine
            return when {
                diff > 0.005 -> ComparisonState.MORE
                diff < -0.005 -> ComparisonState.LESS
                else -> ComparisonState.EQUAL
            }
        }
        null
    }
}
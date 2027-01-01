package com.controlederotas2.app.data.remote

import com.controlederotas2.app.domain.canApproveInPortal
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.cookies.HttpCookies
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.client.statement.request
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import java.net.URLEncoder

sealed class PortalResult<out T> {
    data class Success<T>(val data: T) : PortalResult<T>()
    data object InvalidCredentials : PortalResult<Nothing>()
    data class Error(val message: String) : PortalResult<Nothing>()
}

interface RodaCoopGateway {
    suspend fun fetchTrips(username: String, password: String): PortalResult<List<PortalTrip>>
    suspend fun approveTrip(
        username: String,
        password: String,
        trip: PortalTrip
    ): PortalResult<Unit>
}

class RodaCoopPortalClient : RodaCoopGateway {

    override suspend fun fetchTrips(
        username: String,
        password: String
    ): PortalResult<List<PortalTrip>> {
        val client = newClient()
        return try {
            val loginResult = login(client, username, password)
            if (loginResult != null) return loginResult

            val pageResponse = client.get(FATURAMENTO_URL) {
                portalHeaders(FATURAMENTO_URL)
            }
            val html = pageResponse.bodyAsText()
            if (isLoginResponse(pageResponse, html)) {
                return PortalResult.InvalidCredentials
            }
            parseBillingPage(html)
        } catch (e: Exception) {
            PortalResult.Error(NETWORK_ERROR)
        } finally {
            client.close()
        }
    }

    override suspend fun approveTrip(
        username: String,
        password: String,
        trip: PortalTrip
    ): PortalResult<Unit> {
        if (!canApproveInPortal(trip)) {
            return PortalResult.Error("Viagem não está disponível para aprovação.")
        }
        val client = newClient()
        return try {
            val loginResult = login(client, username, password)
            if (loginResult != null) return loginResult

            val firstPage = client.get(FATURAMENTO_URL) {
                portalHeaders(FATURAMENTO_URL)
            }
            val firstHtml = firstPage.bodyAsText()
            if (isLoginResponse(firstPage, firstHtml)) {
                return PortalResult.InvalidCredentials
            }
            val firstParsed = parseBillingPage(firstHtml)
            val tripsBefore = when (firstParsed) {
                is PortalResult.Success -> firstParsed.data
                is PortalResult.Error -> return firstParsed
                PortalResult.InvalidCredentials -> return PortalResult.InvalidCredentials
            }
            val eligible = tripsBefore.firstOrNull {
                it.portalHandle == trip.portalHandle && canApproveInPortal(it)
            } ?: return PortalResult.Error("Viagem não está disponível para aprovação.")

            val hidden = RodaCoopHtmlParser.parseHiddenInputs(firstHtml)

            val asmxResponse = client.post(ASMX_URL) {
                portalHeaders(FATURAMENTO_URL)
                header("X-Requested-With", "XMLHttpRequest")
                contentType(ContentType.parse("application/json; charset=utf-8"))
                setBody(buildAsmxBody(eligible.portalHandle))
            }
            val asmxBody = asmxResponse.bodyAsText()
            val asmxResult = parseAsmxResponse(asmxBody)
            if (asmxResult is PortalResult.Error) {
                return asmxResult
            }

            val formFields = linkedMapOf<String, String>()
            formFields.putAll(hidden)
            formFields[APPROVE_HANDLE_FIELD] = eligible.portalHandle.toString()
            formFields[APPROVE_CONFIRM_FIELD] = "Confirmar"
            client.post(FATURAMENTO_URL) {
                portalHeaders(FATURAMENTO_URL)
                contentType(ContentType.parse("application/x-www-form-urlencoded; charset=UTF-8"))
                setBody(buildUrlEncodedForm(formFields))
            }

            val afterPage = client.get(FATURAMENTO_URL) {
                portalHeaders(FATURAMENTO_URL)
            }
            val afterHtml = afterPage.bodyAsText()
            if (isLoginResponse(afterPage, afterHtml)) {
                return PortalResult.InvalidCredentials
            }
            val afterParsed = parseBillingPage(afterHtml)
            val tripsAfter = when (afterParsed) {
                is PortalResult.Success -> afterParsed.data
                is PortalResult.Error -> return afterParsed
                PortalResult.InvalidCredentials -> return PortalResult.InvalidCredentials
            }
            parseApprovalOutcome(tripsAfter, eligible.portalHandle)
        } catch (e: Exception) {
            PortalResult.Error(NETWORK_ERROR)
        } finally {
            client.close()
        }
    }

    private suspend fun login(
        client: HttpClient,
        username: String,
        password: String
    ): PortalResult.InvalidCredentials? {
        val loginPage = client.get(LOGIN_URL) {
            portalHeaders(LOGIN_URL)
        }
        val loginHtml = loginPage.bodyAsText()
        val hidden = RodaCoopHtmlParser.parseHiddenInputs(loginHtml)

        val fields = linkedMapOf<String, String>()
        fields.putAll(hidden)
        fields[LOGIN_EMAIL_FIELD] = username
        fields[LOGIN_PASSWORD_FIELD] = password
        fields[LOGIN_DATABASE_FIELD] = "StandardConnection"
        fields[LOGIN_SUBMIT_FIELD] = "Entrar"

        val loginResponse = client.post(LOGIN_URL) {
            portalHeaders(LOGIN_URL)
            contentType(ContentType.parse("application/x-www-form-urlencoded; charset=UTF-8"))
            setBody(buildUrlEncodedForm(fields))
        }
        val loginResponseHtml = loginResponse.bodyAsText()
        if (containsLoginForm(loginResponseHtml)) {
            return PortalResult.InvalidCredentials
        }
        return null
    }

    private fun newClient(): HttpClient = HttpClient(Android) {
        expectSuccess = false
        install(HttpCookies)
        install(HttpTimeout) {
            requestTimeoutMillis = TIMEOUT_MS
            connectTimeoutMillis = TIMEOUT_MS
            socketTimeoutMillis = TIMEOUT_MS
        }
    }

    private fun io.ktor.client.request.HttpRequestBuilder.portalHeaders(referer: String) {
        header(HttpHeaders.UserAgent, USER_AGENT)
        header("Referer", referer)
        header(HttpHeaders.Accept, "text/html,application/xhtml+xml,application/json;q=0.9,*/*;q=0.8")
        header(HttpHeaders.AcceptLanguage, "pt-BR,pt;q=0.9,en;q=0.8")
    }

    private fun isLoginResponse(response: HttpResponse, html: String): Boolean {
        val url = response.request.url.toString()
        return url.contains("/Login", ignoreCase = true) || containsLoginForm(html)
    }

    private fun containsLoginForm(html: String): Boolean =
        html.contains("txtPassword", ignoreCase = false) ||
            html.contains("txtLoginEmail", ignoreCase = false)

    companion object {
        private const val BASE_URL = "https://canalcomunicacaorodacoop.com.br"
        internal const val LOGIN_URL = "$BASE_URL/Intranet/Login?act=3"
        internal const val FATURAMENTO_URL =
            "$BASE_URL/Intranet/Pages/Gestao/rdCoop/FaturamentoCooperado"
        internal const val ASMX_URL =
            "$BASE_URL/RodacoopScript.asmx/AprovaViagemFaturamento"
        internal const val TABLE_ID = "ContentMain_gridPrefaturaRodacoop"
        internal const val LOGIN_EMAIL_FIELD = "ctl00\$ContentPlaceHolder1\$txtLoginEmail"
        internal const val LOGIN_PASSWORD_FIELD = "ctl00\$ContentPlaceHolder1\$txtPassword"
        internal const val LOGIN_DATABASE_FIELD = "ctl00\$ContentPlaceHolder1\$drpDatabase"
        internal const val LOGIN_SUBMIT_FIELD = "ctl00\$ContentPlaceHolder1\$btnEnter"
        internal const val APPROVE_HANDLE_FIELD = "ctl00\$ContentMain\$hidHandleAprovar"
        internal const val APPROVE_CONFIRM_FIELD = "ctl00\$ContentMain\$btnConfirmaAprovacao"
        private const val USER_AGENT = "Mozilla/5.0"
        private const val TIMEOUT_MS = 30_000L
        internal const val NETWORK_ERROR = "Falha de conexão com o portal RodaCoop."

        internal fun buildAsmxBody(handle: Long): String =
            "{\"pHandle\":\"$handle\"}"

        internal fun parseAsmxResponse(body: String): PortalResult<Unit> {
            val element = runCatching { Json.parseToJsonElement(body.trim()) }.getOrNull()
                ?: return PortalResult.Error("Resposta inesperada do portal RodaCoop.")
            val d = runCatching { element.jsonObject["d"] }.getOrNull()
                ?: return PortalResult.Error("Resposta inesperada do portal RodaCoop.")
            val message = when (d) {
                is JsonArray -> (d.firstOrNull() as? JsonPrimitive)?.contentOrNull
                is JsonPrimitive -> d.contentOrNull
                else -> null
            }
            if (message == null) {
                return PortalResult.Error("Resposta inesperada do portal RodaCoop.")
            }
            return if (message.isBlank()) {
                PortalResult.Success(Unit)
            } else {
                PortalResult.Error(message.trim())
            }
        }

        internal fun buildUrlEncodedForm(fields: Map<String, String>): String =
            fields.entries.joinToString("&") { (key, value) ->
                "${encode(key)}=${encode(value)}"
            }

        private fun encode(value: String): String =
            URLEncoder.encode(value, "UTF-8")

        internal fun parseBillingPage(html: String): PortalResult<List<PortalTrip>> {
            if (!html.contains(TABLE_ID)) {
                return PortalResult.Error("Página de faturamento não reconhecida.")
            }
            val trips = RodaCoopHtmlParser.parseTrips(html)
            if (trips.isEmpty()) {
                return PortalResult.Error(
                    "Nenhuma viagem reconhecida na página do portal RodaCoop."
                )
            }
            return PortalResult.Success(trips)
        }

        internal fun parseApprovalOutcome(
            tripsAfter: List<PortalTrip>,
            portalHandle: Long
        ): PortalResult<Unit> {
            val updated = tripsAfter.firstOrNull { it.portalHandle == portalHandle }
                ?: return PortalResult.Error("Portal não confirmou a aprovação.")
            return if (updated.situacao.equals("Ag Cooperado", ignoreCase = true)) {
                PortalResult.Error("Portal não confirmou a aprovação.")
            } else {
                PortalResult.Success(Unit)
            }
        }
    }
}

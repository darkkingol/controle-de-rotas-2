package com.controlederotas2.app.data.remote

import com.controlederotas2.app.domain.canApproveInPortal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class RodaCoopPortalLogicTest {

    private fun trip(handle: Long = 3428390L, situacao: String = "Ag Cooperado") = PortalTrip(
        date = LocalDate.of(2026, 12, 29),
        routeNumber = "500521435",
        portalHandle = handle,
        situacao = situacao,
        kilometers = 0.0,
        stops = 62,
        total = 294.39
    )

    @Test
    fun buildsAsmxBodyWithHandle() {
        assertEquals("""{"pHandle":"3428390"}""", RodaCoopPortalClient.buildAsmxBody(3428390L))
    }

    @Test
    fun acceptsEmptyAsmxMessageAsSuccess() {
        val result = RodaCoopPortalClient.parseAsmxResponse("""{"d":[""]}""")
        assertTrue(result is PortalResult.Success)
    }

    @Test
    fun convertsNonEmptyAsmxMessageToError() {
        val result = RodaCoopPortalClient.parseAsmxResponse("""{"d":["Viagem já aprovada"]}""")
        assertTrue(result is PortalResult.Error)
        assertEquals("Viagem já aprovada", (result as PortalResult.Error).message)
    }

    @Test
    fun rejectsUnexpectedAsmxResponse() {
        val result = RodaCoopPortalClient.parseAsmxResponse("<html>erro</html>")
        assertTrue(result is PortalResult.Error)
    }

    @Test
    fun buildsUrlEncodedFormPreservingSpecialCharacters() {
        val encoded = RodaCoopPortalClient.buildUrlEncodedForm(
            linkedMapOf(
                "__VIEWSTATE" to "abc+/==",
                "ctl00\$ContentMain\$hidHandleAprovar" to "3428390",
                "ctl00\$ContentMain\$btnConfirmaAprovacao" to "Confirmar"
            )
        )
        assertTrue(encoded.contains("__VIEWSTATE=abc%2B%2F%3D%3D"))
        assertTrue(encoded.contains("ctl00%24ContentMain%24hidHandleAprovar=3428390"))
        assertTrue(encoded.contains("ctl00%24ContentMain%24btnConfirmaAprovacao=Confirmar"))
    }

    @Test
    fun eligibleRowCheckRequiresAgCooperadoAndHandle() {
        assertTrue(canApproveInPortal(trip()))
        assertTrue(!canApproveInPortal(trip(situacao = "Ag Faturamento")))
        assertTrue(!canApproveInPortal(trip(handle = 0L)))
    }

    @Test
    fun approvalOutcomeFailsWhenStatusStillPending() {
        val result = RodaCoopPortalClient.parseApprovalOutcome(listOf(trip()), 3428390L)
        assertTrue(result is PortalResult.Error)
        assertEquals(
            "Portal não confirmou a aprovação.",
            (result as PortalResult.Error).message
        )
    }

    @Test
    fun approvalOutcomeFailsWhenHandleIsAbsent() {
        val absent = RodaCoopPortalClient.parseApprovalOutcome(
            listOf(trip(handle = 9999999L, situacao = "Ag Faturamento")),
            3428390L
        )
        assertTrue(absent is PortalResult.Error)
        assertEquals(
            "Portal não confirmou a aprovação.",
            (absent as PortalResult.Error).message
        )

        val emptyList = RodaCoopPortalClient.parseApprovalOutcome(emptyList(), 3428390L)
        assertTrue(emptyList is PortalResult.Error)
        assertEquals(
            "Portal não confirmou a aprovação.",
            (emptyList as PortalResult.Error).message
        )
    }

    @Test
    fun approvalOutcomeSucceedsWhenStatusChanges() {
        val result = RodaCoopPortalClient.parseApprovalOutcome(
            listOf(trip(situacao = "Ag Faturamento")),
            3428390L
        )
        assertTrue(result is PortalResult.Success)
    }

    @Test
    fun billingPageWithMalformedOnlyRowsIsError() {
        val html = """
            <table id="ContentMain_gridPrefaturaRodacoop">
              <tr class="rows"><td>sem botão reconhecido</td></tr>
            </table>
        """.trimIndent()
        val result = RodaCoopPortalClient.parseBillingPage(html)
        assertTrue(result is PortalResult.Error)
        assertEquals(
            "Nenhuma viagem reconhecida na página do portal RodaCoop.",
            (result as PortalResult.Error).message
        )
    }

    @Test
    fun billingPageWithoutTableIsError() {
        val result = RodaCoopPortalClient.parseBillingPage("<html><body>login</body></html>")
        assertTrue(result is PortalResult.Error)
        assertEquals(
            "Página de faturamento não reconhecida.",
            (result as PortalResult.Error).message
        )
    }

    @Test
    fun billingPageWithValidRowsSucceeds() {
        val fixture = javaClass.classLoader!!.getResourceAsStream("rodacoop_faturamento_fixture.html")
            ?.bufferedReader(Charsets.UTF_8)
            ?.use { it.readText() }
            ?: error("Fixture não encontrada")
        val result = RodaCoopPortalClient.parseBillingPage(fixture)
        assertTrue(result is PortalResult.Success)
        assertEquals(3, (result as PortalResult.Success).data.size)
    }
}

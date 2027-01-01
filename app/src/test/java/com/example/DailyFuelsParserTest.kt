package com.example

import com.example.data.fuel.CountryCatalog
import com.example.data.fuel.DailyFuelsService
import com.example.ui.components.Formatters
import com.example.ui.i18n.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DailyFuelsParserTest {

    @Test
    fun `parses morocco prices from js block and json-ld`() {
        val html = """
            <script type="application/ld+json">
            {
              "dateModified": "2026-12-28",
              "variableMeasured": [
                { "name": "Gasoline Price", "value": 1.37, "unitText": "USD/liter" },
                { "name": "Diesel Price", "value": 1.45, "unitText": "USD/liter" },
                { "name": "Electricity Price", "value": 0.114, "unitText": "USD/kWh" }
              ]
            }
            </script>
            <span id="updated-date">2026-12-28</span>
            <script>
            const USD_PRICES = {
              petrol:   1.37,
              diesel:   1.45,
              lpg:      null,
              ev:       0.114,
              ev_b:     0.104,
              ng:       null,
              ng_b:     null,
              kerosene: null,
              heating:  null};
            </script>
        """.trimIndent()

        val service = DailyFuelsService()
        val morocco = CountryCatalog.countryByCode("MA")
        val parsed = service.parseCountryPage(html, morocco)

        assertEquals(1.37, parsed.petrolUsdPerLiter!!, 0.0001)
        assertEquals(1.45, parsed.dieselUsdPerLiter!!, 0.0001)
        assertEquals(0.114, parsed.evUsdPerKwh!!, 0.0001)
        assertEquals("2026-12-28", parsed.dataDate)
    }

    @Test
    fun `parses table fallback when js and json-ld are missing`() {
        val html = """
            <table>
              <tr>
                <td class="td-fuel">&#9981; Essence</td>
                <td class="td-usd">$1.370</td>
                <td class="td-local" id="loc-petrol">د.م. 14.09</td>
              </tr>
              <tr>
                <td class="td-fuel">Diesel</td>
                <td class="td-usd">$1.450</td>
                <td class="td-local" id="loc-diesel">د.م. 14.92</td>
              </tr>
              <tr>
                <td class="td-fuel">EV</td>
                <td class="td-usd">$0.114</td>
                <td class="td-local" id="loc-ev">د.م. 1.173</td>
              </tr>
            </table>
        """.trimIndent()

        val service = DailyFuelsService()
        val morocco = CountryCatalog.countryByCode("MA")
        val parsed = service.parseCountryPage(html, morocco)

        assertEquals(1.37, parsed.petrolUsdPerLiter!!, 0.0001)
        assertEquals(1.45, parsed.dieselUsdPerLiter!!, 0.0001)
        assertEquals(0.114, parsed.evUsdPerKwh!!, 0.0001)
    }

    @Test
    fun `formats currency with space between symbol and amount`() {
        Formatters.language = AppLanguage.EN
        try {
            assertEquals("MAD 14.09", Formatters.currency(14.09, "MAD"))
            assertEquals("$ 1.37", Formatters.currency(1.37, "$"))
            assertEquals("MAD 14.09", Formatters.fuelUnitPrice(14.09, "MAD"))
            assertEquals("USD 1.370", Formatters.fuelUnitPrice(1.37, "USD"))
            assertEquals("MAD 1.173", Formatters.fuelUnitPrice(1.173, "MAD"))
        } finally {
            Formatters.language = AppLanguage.DEFAULT
        }
    }
}

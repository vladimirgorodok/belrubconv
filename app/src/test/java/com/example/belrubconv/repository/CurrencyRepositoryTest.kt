package com.example.belrubconv.repository

import com.example.belrubconv.data.NationalBankResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CurrencyRepositoryTest {

    private fun rubResponse(scale: Int, officialRate: Double) = NationalBankResponse(
        Cur_ID = 456,
        Cur_Code = "643",
        Cur_Abbreviation = "RUB",
        Cur_Name = "Российских рублей",
        Cur_Name_Bel = "Расійскіх рублёў",
        Cur_Name_Rus = "Российских рублей",
        Cur_Scale = scale,
        Cur_OfficialRate = officialRate,
        Cur_Date = "2026-12-07T00:00:00"
    )

    @Test
    fun rubPerByn_for100RubAt36615Byn_is2731() {
        // НБРБ: 100 RUB = 3.6615 BYN → 1 BYN = 100 / 3.6615 ≈ 27.31 RUB
        val rubPerByn = CurrencyRepository.rubPerByn(rubResponse(scale = 100, officialRate = 3.6615))
        assertEquals(27.31, rubPerByn, 0.01)
    }

    @Test
    fun rubPerByn_handlesScaleOfOne() {
        val rubPerByn = CurrencyRepository.rubPerByn(rubResponse(scale = 1, officialRate = 3.5))
        assertEquals(1.0 / 3.5, rubPerByn, 1e-9)
    }

    @Test
    fun rubPerByn_rejectsZeroOfficialRate() {
        assertThrows(IllegalArgumentException::class.java) {
            CurrencyRepository.rubPerByn(rubResponse(scale = 100, officialRate = 0.0))
        }
    }

    @Test
    fun rubPerByn_rejectsZeroScale() {
        assertThrows(IllegalArgumentException::class.java) {
            CurrencyRepository.rubPerByn(rubResponse(scale = 0, officialRate = 3.5))
        }
    }
}

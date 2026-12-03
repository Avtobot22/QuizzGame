package com.quizzgame.shared.catalog.data.mapper

import com.quizzgame.shared.catalog.data.dto.commerce.CommerceSummaryDto
import com.quizzgame.shared.catalog.data.dto.commerce.ModeAccessDto
import com.quizzgame.shared.catalog.domain.entity.CommerceStatus
import com.quizzgame.shared.catalog.domain.entity.ModeAccessStatus
import com.quizzgame.shared.catalog.domain.entity.OfferKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class CommerceProjectionMapperTest {
    @Test
    fun missingAndInvalidCommerceDoNotBecomeFree() {
        val samples = listOf(
            null,
            CommerceSummaryDto("free", emptyList(), "invalid"),
            CommerceSummaryDto("future", emptyList(), "2026-11-28T09:00:00Z"),
        )
        samples.forEach { assertEquals(CommerceStatus.UNKNOWN, it.toCommerceSummary().status) }
    }

    @Test
    fun unknownOfferKindsDoNotHideKnownOptions() {
        val dto = CommerceSummaryDto("locked", listOf("rent", "future"), "2026-11-28T09:00:00Z")
        assertEquals(setOf(OfferKind.RENT), dto.toCommerceSummary().offerKinds)
    }

    @Test
    fun invalidRentalNeverAllowsHosting() {
        val samples = listOf(ModeAccessDto("rentalActive"), ModeAccessDto("rentalReady", activateBefore = "invalid"))
        samples.forEach {
            assertEquals(ModeAccessStatus.UNKNOWN, it.toModeAccess().status)
            assertFalse(it.toModeAccess().status.allowsHost)
        }
    }
}

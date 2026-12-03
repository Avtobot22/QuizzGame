package com.quizzgame.shared.commerce.data.mapper

import com.quizzgame.core.media.MediaSpec
import com.quizzgame.core.payment.PaymentProduct
import com.quizzgame.core.payment.StoreOffer
import com.quizzgame.core.payment.StorePrice
import com.quizzgame.core.payment.StoreRental
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.commerce.data.dto.EntitlementDto
import com.quizzgame.shared.commerce.data.dto.OffersDto
import com.quizzgame.shared.commerce.data.dto.OrderDto
import com.quizzgame.shared.commerce.domain.entity.CommerceTarget
import com.quizzgame.shared.commerce.domain.entity.OrderPhase
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class CommerceContractTest {
    @Test
    fun checkoutAndPendingAreNotFulfillment() {
        assertEquals(OrderPhase.REQUIRES_ACTION, fixture<OrderDto>("order-created").toOrder(Provider).status.phase)
        assertEquals(OrderPhase.PENDING, fixture<OrderDto>("order-pending").toOrder(Provider).status.phase)
    }

    @Test
    fun fulfillmentRequiresGrantForSameEntryModeAndOrder() {
        val dto = fixture<OrderDto>("order-fulfilled")
        assertEquals(OrderPhase.FULFILLED, dto.toOrder(Provider).status.phase)
        assertThrows(IllegalArgumentException::class.java) { dto.copy(entitlement = null).toOrder(Provider) }
        assertThrows(IllegalArgumentException::class.java) {
            dto.copy(entitlement = dto.entitlement?.copy(modeIds = listOf("turbo"))).toOrder(Provider)
        }
    }

    @Test
    fun storeOptionAndRentalTermsMustMatch() {
        val json = fixture<OffersDto>("offers")
        val target = CommerceTarget(json.entryId, GameModeId.Friends)
        val rental = checkNotNull(
            json.offers.single { it.kind == "rent" }.toProduct(
                target,
                Provider,
                Instant.parse(json.serverTime),
            ),
        )
        val compatible = StoreOffer(rental.product, StorePrice("USD 5", "USD", 5_000_000), StoreRental(604_800, null))
        assertTrue(rental.matchesStore(compatible))
        assertFalse(rental.matchesStore(compatible.copy(product = PaymentProduct(rental.product.productId, "buy"))))
        assertFalse(rental.matchesStore(compatible.copy(rental = StoreRental(604_800, 86400))))
        assertFalse(rental.matchesStore(compatible.copy(rental = StoreRental(86400, null))))
    }

    @Test
    fun entitlementExpiryAndActivationMustBeOrdered() {
        val item = fixture<EntitlementsFixture>("entitlements").items.single()
        assertEquals("rentalActive", item.status)
        assertThrows(IllegalArgumentException::class.java) {
            item.copy(expiresAt = item.activatedAt).toEntitlement()
        }
    }

    @Test
    fun presentationIsOptionalAndCannotChangeEntitlement() {
        val legacy = fixture<EntitlementsFixture>("entitlements").items.single()
        val preview = Json.parseToJsonElement(
            """
            {
                "title": "Space",
                "cover": {"kind":"asset","name":"quiz.cover.space"},
                "modeTitles": {"friends":"Team play"}
            }
            """.trimIndent(),
        )
        val item = legacy.copy(gamePreview = preview).toEntitlement()
        assertEquals(legacy.toEntitlement().access, item.access)
        assertEquals(MediaSpec.Asset("quiz.cover.space").name, (item.gamePreview?.cover as? MediaSpec.Asset)?.name)
        assertEquals("Team play", item.gamePreview?.modeTitles?.get("friends"))
        assertNull(legacy.toEntitlement().gamePreview)
        assertNull(legacy.copy(gamePreview = Json.parseToJsonElement("[]")).toEntitlement().gamePreview)
    }

    private inline fun <reified T> fixture(name: String): T =
        Json { ignoreUnknownKeys = true }.decodeFromString(
            checkNotNull(javaClass.getResourceAsStream("/commerce/$name.json")).bufferedReader().use { it.readText() },
        )

    @kotlinx.serialization.Serializable
    private data class EntitlementsFixture(val items: List<EntitlementDto>)
}

private const val Provider = "googlePlay"

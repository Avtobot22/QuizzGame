package com.quizzgame.shared.commerce.data.api

import com.quizzgame.core.network.auth.RequestPolicy
import com.quizzgame.shared.commerce.data.dto.CommercePageDto
import com.quizzgame.shared.commerce.data.dto.ConfirmDto
import com.quizzgame.shared.commerce.data.dto.CreateOrderDto
import com.quizzgame.shared.commerce.data.dto.EntitlementDto
import com.quizzgame.shared.commerce.data.dto.OffersDto
import com.quizzgame.shared.commerce.data.dto.OrderDto
import com.quizzgame.shared.commerce.data.dto.ReconcileDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Tag

internal interface CommerceApi {
    @GET("api/commerce/quiz-entries/{entryId}/modes/{modeId}/offers")
    suspend fun offers(
        @Path("entryId") entryId: String,
        @Path("modeId") modeId: String,
        @Query("channel") channel: String,
        @Tag policy: RequestPolicy,
    ): OffersDto

    @POST("api/commerce/orders")
    suspend fun create(
        @Body body: CreateOrderDto,
        @Header("Idempotency-Key") key: String,
        @Tag policy: RequestPolicy,
    ): OrderDto

    @GET("api/commerce/orders/{orderId}")
    suspend fun order(@Path("orderId") id: String, @Tag policy: RequestPolicy): OrderDto

    @GET("api/commerce/orders")
    suspend fun orders(
        @Query("cursor") cursor: String?,
        @Query("limit") limit: Int,
        @Tag policy: RequestPolicy,
    ): CommercePageDto<OrderDto>

    @POST("api/commerce/orders/{orderId}/confirm")
    suspend fun confirm(
        @Path("orderId") id: String,
        @Body body: ConfirmDto,
        @Header("Idempotency-Key") key: String,
        @Tag policy: RequestPolicy,
    ): OrderDto

    @POST("api/commerce/purchases/reconcile")
    suspend fun reconcile(
        @Body body: ReconcileDto,
        @Header("Idempotency-Key") key: String,
        @Tag policy: RequestPolicy,
    ): OrderDto

    @GET("api/commerce/entitlements")
    suspend fun entitlements(
        @Query("cursor") cursor: String?,
        @Query("limit") limit: Int,
        @Tag policy: RequestPolicy,
    ): CommercePageDto<EntitlementDto>
}

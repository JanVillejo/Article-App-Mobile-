package com.example.articleapp.data.repositories.base

/**
 * Backend responses that carry a body-level success/failure flag independent of HTTP
 * status (a 200 response can still mean "failed" per this API's contract - see
 * docs/guide/api-contract.md). Implementing this lets [safeStatusApiCall] fold that flag
 * into [kyc.boilerplate.app.data.repositories.base.ApiResult] at the repositories boundary instead of every ViewModel re-checking a
 * nullable `response.status == true`.
 */
interface StatusBearingResponse {
    val status: Boolean?
    val msg: String?
}

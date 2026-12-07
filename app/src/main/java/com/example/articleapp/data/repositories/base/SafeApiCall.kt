package com.example.articleapp.data.repositories.base

import com.google.gson.Gson
import com.example.articleapp.data.model.ErrorModel
import kotlinx.coroutines.CancellationException
import com.example.articleapp.data.repositories.base.ApiErrorKind
import com.example.articleapp.data.repositories.base.ApiResult
import retrofit2.HttpException
import java.io.IOException
import java.util.concurrent.TimeoutException

/**
 * Runs [block] and converts its outcome into an [kyc.boilerplate.app.data.repositories.base.ApiResult], parsing the backend's JSON
 * error body (see docs/guide/api-contract.md) once here instead of in every ViewModel.
 *
 * CancellationException is rethrown rather than converted - swallowing it would break
 * structured concurrency (e.g. a cancelled upload continuing to run after its Fragment's
 * view is destroyed). The final catch-all mirrors what every ViewModel used to do with an
 * `else -> UnknownError` branch, so a genuinely unanticipated exception (e.g. malformed
 * JSON) still surfaces as an error state instead of crashing the app.
 */
@Suppress("TooGenericExceptionCaught")
suspend fun <T> safeApiCall(block: suspend () -> T): ApiResult<T> {
    return try {
        ApiResult.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        val errorModel = parseErrorBody(e)
        ApiResult.Error(
            message = errorModel?.msg ?: errorModel?.message ?: e.message() ?: "Request failed",
            kind = ApiErrorKind.HTTP,
            code = errorModel?.status_code,
            hasFieldErrors = errorModel?.has_requirements == true,
            fieldErrors = errorModel?.errors
        )
    } catch (_: IOException) {
        ApiResult.Error(
            message = "Network error - please check your connection.",
            kind = ApiErrorKind.NETWORK
        )
    } catch (_: TimeoutException) {
        ApiResult.Error(
            message = "Network error - please check your connection.",
            kind = ApiErrorKind.NETWORK
        )
    } catch (e: Exception) {
        // Deliberately broad: see KDoc above - this preserves the "else -> UnknownError"
        // safety net every ViewModel used to have, rather than crashing on an
        // unanticipated exception type.
        ApiResult.Error(message = e.message ?: "Unexpected error", kind = ApiErrorKind.UNKNOWN)
    }
}

/**
 * Like [safeApiCall], but for responses that also carry a body-level [StatusBearingResponse.status]
 * flag - folds `status == false` into an [ApiResult.Error] too, so the repositories boundary is the
 * only place any caller needs to check for failure (see docs/guide/architecture-scalability.md).
 */
suspend fun <T : StatusBearingResponse> safeStatusApiCall(block: suspend () -> T): ApiResult<T> {
    return when (val result = safeApiCall(block)) {
        is ApiResult.Success -> if (result.data.status == true) {
            result
        } else {
            ApiResult.Error(message = result.data.msg ?: "Request failed", kind = ApiErrorKind.HTTP)
        }
        is ApiResult.Error -> result
    }
}

private fun parseErrorBody(e: HttpException): ErrorModel? = try {
    e.response()?.errorBody()?.charStream()?.let { stream ->
        Gson().fromJson(stream, ErrorModel::class.java)
    }
} catch (_: Exception) {
    null
}

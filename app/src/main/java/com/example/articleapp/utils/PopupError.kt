package com.example.articleapp.utils

import android.content.Context
import androidx.fragment.app.FragmentManager
import com.example.articleapp.R
import com.example.articleapp.ui.main.MainActivity
import com.example.articleapp.utils.dialog.CommonsErrorDialog

fun showPopupError(
    context: Context,
    fragmentManager: FragmentManager,
    errorCode: PopupErrorState,
    errorMessage: String
) {
    val message = when (errorCode) {
        PopupErrorState.NetworkError -> context.getString(R.string.common_network_msg)

        PopupErrorState.HttpError,
        PopupErrorState.SessionError,
        PopupErrorState.ValidationError -> errorMessage

        else -> context.getString(R.string.common_something_went_wrong_msg)
    }

    CommonsErrorDialog.openDialog(
        fragmentManager,
        message = message
    ) {
        // Return to login screen and delete all user data if session expired
        if (errorCode == PopupErrorState.SessionError) {
            (context as? MainActivity)?.openLogIn()
        }
    }
}
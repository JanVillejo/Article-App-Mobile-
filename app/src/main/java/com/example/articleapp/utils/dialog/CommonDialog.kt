package com.example.articleapp.utils.dialog

import android.app.Dialog
import android.content.DialogInterface
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.setFragmentResult
import com.example.articleapp.databinding.CommonDialogBinding

class CommonDialog : DialogFragment() {
    var dismissListener: (() -> Unit)? = null

    private var _binding: CommonDialogBinding? = null
    private val binding get() = _binding!!

    private val message by lazy { arguments?.getString(EXTRA_MESSAGE).orEmpty() }
    private val titles by lazy { arguments?.getString(EXTRA_TITLES).orEmpty() }
    private val buttonText by lazy { arguments?.getString(EXTRA_BUTTON_TEXT).orEmpty() }
    private val requestKey by lazy { arguments?.getString(EXTRA_REQUEST_KEY).orEmpty() }
    private val isLoading by lazy { arguments?.getBoolean(EXTRA_IS_LOADING, false) ?: false }
    private val isCancellable by lazy { arguments?.getBoolean(EXTRA_IS_CANCELABLE, false) ?: false }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = CommonDialogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.titleTextView.text = titles
        binding.titleTextView.isVisible = titles.isNotEmpty()
        binding.messageTextView.text = message

        binding.iconImageView.isGone = isLoading
        binding.progressBar.isVisible = isLoading

        binding.okButton.text = buttonText
        binding.okButton.isVisible = !isLoading && buttonText.isNotEmpty()
        binding.okButton.setOnClickListener {
            if (requestKey.isNotEmpty()) {
                setFragmentResult(requestKey, bundleOf(KEY_RESULT to RESULT_OK))
            }
            dismissAllowingStateLoss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.setCancelable(isCancellable)
        dialog.setCanceledOnTouchOutside(isCancellable)
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setGravity(Gravity.CENTER)
        }
        return dialog
    }

    fun show(fragmentManager: FragmentManager) {
        show(fragmentManager, TAG)
    }

    override fun onDismiss(dialog: DialogInterface) {
        dismissListener?.invoke()
        super.onDismiss(dialog)
    }

    companion object {
        private val TAG = CommonDialog::class.java.simpleName
        private const val EXTRA_MESSAGE = "EXTRA_MESSAGE"
        private const val EXTRA_TITLES = "EXTRA_TITLES"
        private const val EXTRA_BUTTON_TEXT = "EXTRA_BUTTON_TEXT"
        private const val EXTRA_REQUEST_KEY = "EXTRA_REQUEST_KEY"
        private const val EXTRA_IS_LOADING = "EXTRA_IS_LOADING"
        private const val EXTRA_IS_CANCELABLE = "EXTRA_IS_CANCELABLE"

        const val KEY_RESULT = "common_dialog_result"
        const val RESULT_OK = "ok"

        fun openDialog(
            fragmentManager: FragmentManager,
            isCancelable: Boolean = false,
            message: String = "",
            dismissListener: (() -> Unit)? = null,
            titles: String = "",
            buttonText: String = "",
            requestKey: String = ""
        ) {
            CommonDialog().apply {
                this.dismissListener = dismissListener
                arguments = bundleOf(
                    EXTRA_MESSAGE to message,
                    EXTRA_TITLES to titles,
                    EXTRA_BUTTON_TEXT to buttonText,
                    EXTRA_REQUEST_KEY to requestKey,
                    EXTRA_IS_CANCELABLE to isCancelable
                )
            }.show(fragmentManager, TAG)
        }

        fun newDialogInstance(
            isCancelable: Boolean = false,
            message: String = "",
            dismissListener: (() -> Unit)? = null
        ) = CommonDialog().apply {
            this.dismissListener = dismissListener
            arguments = bundleOf(
                EXTRA_MESSAGE to message,
                EXTRA_IS_LOADING to true,
                EXTRA_IS_CANCELABLE to isCancelable
            )
        }

        fun getLoadingDialogInstance(
            isCancelable: Boolean = false,
            message: String = "",
            dismissListener: (() -> Unit)? = null
        ) = CommonDialog().apply {
            this.dismissListener = dismissListener
            arguments = bundleOf(
                EXTRA_MESSAGE to message,
                EXTRA_IS_LOADING to true,
                EXTRA_IS_CANCELABLE to isCancelable
            )
        }

        fun showLoading(fragmentManager: FragmentManager, message: String = "") {
            if (isLoadingShown(fragmentManager)) return
            fragmentManager.beginTransaction()
                .add(getLoadingDialogInstance(message = message), TAG)
                .commitAllowingStateLoss()
        }

        fun isLoadingShown(fragmentManager: FragmentManager): Boolean =
            (fragmentManager.findFragmentByTag(TAG) as? CommonDialog)?.isLoading == true

        fun dismissLoading(fragmentManager: FragmentManager) {
            val current = fragmentManager.findFragmentByTag(TAG) as? CommonDialog ?: return
            if (current.isLoading) current.dismissAllowingStateLoss()
        }
    }
}

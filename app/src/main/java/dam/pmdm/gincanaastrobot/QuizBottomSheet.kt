package dam.pmdm.gincanaastrobot

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class QuizBottomSheet : BottomSheetDialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.bottomsheet_quiz,
            container,
            false
        )
    }

    override fun onStart() {
        super.onStart()

        val dialog = dialog as? BottomSheetDialog ?: return

        dialog.window?.setBackgroundDrawable(null)
        dialog.window?.setDimAmount(0.5f)

        val behavior = dialog.behavior
        behavior.state = BottomSheetBehavior.STATE_COLLAPSED
        behavior.peekHeight = 450
    }
}
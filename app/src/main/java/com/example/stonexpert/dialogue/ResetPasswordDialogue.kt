package com.example.stonexpert.dialogue

import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment
import com.example.stonexpert.R
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog

fun Fragment.setupBottomSheetDialogue(
    onSendClick: (String) -> Unit
){
    val dialogue = BottomSheetDialog(requireContext(), R.style.DialogueStyle)
    val view = layoutInflater.inflate(R.layout.reset_password_dialogue, null)
    dialogue.setContentView(view)
    dialogue.behavior.state = BottomSheetBehavior.STATE_EXPANDED
    dialogue.show()

    val InEmail = view.findViewById<EditText>(R.id.InResetPassword)
    val cancelButton = view.findViewById<Button>(R.id.ResetPasswordCancel)
    val sendButton = view.findViewById<Button>(R.id.ResetPasswordSend)

    sendButton.setOnClickListener {
        val email = InEmail.text.toString().trim()
        onSendClick(email)
        dialogue.dismiss()
    }
    cancelButton.setOnClickListener {
        dialogue.dismiss()
    }

}

class ResetPasswordDialogue {

}
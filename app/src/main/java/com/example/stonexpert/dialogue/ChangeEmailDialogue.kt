package com.example.stonexpert.dialogue

import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment
import com.example.stonexpert.R
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog

fun Fragment.setupChangeEmailBottomSheetDialogue(
    onSendClick: (String, String) -> Unit
){
    val dialogue = BottomSheetDialog(requireContext(), R.style.DialogueStyle)
    val view = layoutInflater.inflate(R.layout.change_email_dialogue, null)
    dialogue.setContentView(view)
    dialogue.behavior.state = BottomSheetBehavior.STATE_EXPANDED
    dialogue.show()

    val InEmail = view.findViewById<EditText>(R.id.InChangeEmail)
    val InPassword = view.findViewById<EditText>(R.id.InChangeEmailPassword)
    val cancelButton = view.findViewById<Button>(R.id.ChangeEmailCancel)
    val sendButton = view.findViewById<Button>(R.id.ChangeEmailSend)

    sendButton.setOnClickListener {
        val email = InEmail.text.toString().trim()
        val password = InPassword.text.toString()
        onSendClick(email, password)
        dialogue.dismiss()
    }
    cancelButton.setOnClickListener {
        dialogue.dismiss()
    }
}

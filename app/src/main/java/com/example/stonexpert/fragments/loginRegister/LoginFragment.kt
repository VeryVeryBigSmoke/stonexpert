package com.example.stonexpert.fragments.loginRegister

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.stonexpert.R
import com.example.stonexpert.activities.ShoppingActivity
import com.example.stonexpert.databinding.FragmentLoginBinding
import com.example.stonexpert.dialogue.setupBottomSheetDialogue
import com.example.stonexpert.utilities.Resource
import com.example.stonexpert.viewmodel.LoginViewModel
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoginFragment: Fragment(R.layout.fragment_login) {
    private lateinit var binding: FragmentLoginBinding
    private val viewModel by viewModels<LoginViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentLoginBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.registerNow.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
        }

        binding.apply {
            LoginOptionLogin.setOnClickListener {
                val email = emailInputLogin.text.toString().trim()
                val password = passwordInputLogin.text.toString()
                viewModel.login(email, password)
            }
        }

        binding.forgotPassword.setOnClickListener {
            setupBottomSheetDialogue { email ->
                viewModel.resetPassword(email)
            }
        }

        lifecycleScope.launchWhenStarted {
            viewModel.resetPassword.collect{
                when(it){
                    is Resource.Loading -> {

                    }
                    is Resource.Success -> {
                        Snackbar.make(requireView(), "Şifre sıfırlama bağlantısı e-postaya gönderildi", Snackbar.LENGTH_LONG).show()
                    }
                    is Resource.Error -> {
                        Snackbar.make(requireView(), "Hata: ${it.message}", Snackbar.LENGTH_LONG).show()
                    }
                    else -> Unit
                }
                    }
        }

        lifecycleScope.launchWhenStarted {
            viewModel.login.collect{
                when(it){
                    is Resource.Loading -> {
                        binding.LoginOptionLogin.startAnimation()
                    }
                    is Resource.Success -> {
                        binding.LoginOptionLogin.revertAnimation()
                        Intent(requireActivity(), ShoppingActivity::class.java).also { intent ->
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
                            startActivity(intent)
                        }
                    }
                    is Resource.Error -> {
                        binding.LoginOptionLogin.revertAnimation()
                        val msg = it.message ?: ""
                        if (msg == "DEACTIVATED") {
                            android.app.AlertDialog.Builder(requireContext())
                                .setTitle("Hesap Pasifleştirilmiş")
                                .setMessage("Giriş yapmaya çalıştığınız hesap pasifleştirilmiştir. Hesabınızı yeniden etkinleştirmek ister misiniz?")
                                .setPositiveButton("Evet") { dialog, _ ->
                                    dialog.dismiss()
                                    showCodePromptDialog()
                                }
                                .setNegativeButton("İptal") { dialog, _ ->
                                    dialog.dismiss()
                                }
                                .show()
                        } else if (msg == "PERMANENTLY_DELETED") {
                            Toast.makeText(requireContext(), "Bu hesap kalıcı olarak silinmiştir. StoneXpert ekibi ile iletişime geçin.", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                        }
                    }
                    else -> Unit
                }
            }
        }
    }

    private fun showCodePromptDialog() {
        val input = android.widget.EditText(requireContext()).apply {
            hint = "6 haneli kod"
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
            setPadding(40, 30, 40, 30)
        }
        val container = android.widget.FrameLayout(requireContext()).apply {
            setPadding(40, 20, 40, 20)
            addView(input)
        }

        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Hesabı Yeniden Etkinleştir")
            .setMessage("Lütfen hesabınızı pasifleştirirken verilen 6 haneli kodu girin:")
            .setView(container)
            .setNegativeButton("İptal") { dialog, _ -> dialog.dismiss() }
            .setPositiveButton("Onayla") { _, _ ->
                val code = input.text.toString().trim()
                if (code.length != 6) {
                    Toast.makeText(requireContext(), "Kod 6 haneli olmalıdır", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val email = binding.emailInputLogin.text.toString().trim()
                val password = binding.passwordInputLogin.text.toString()
                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(requireContext(), "Lütfen e-posta ve şifrenizi girin", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                viewModel.reactivateAndLogin(email, password, code)
            }
            .show()
    }
}

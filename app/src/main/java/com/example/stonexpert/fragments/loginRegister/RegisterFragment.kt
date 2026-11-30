package com.example.stonexpert.fragments.loginRegister

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.stonexpert.R
import com.example.stonexpert.activities.ShoppingActivity
import com.example.stonexpert.data.User
import com.example.stonexpert.databinding.FragmentRegisterBinding
import com.example.stonexpert.utilities.RegisterValidation
import com.example.stonexpert.utilities.Resource
import com.example.stonexpert.viewmodel.RegisterViewmodel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AndroidEntryPoint
class RegisterFragment : Fragment(R.layout.fragment_register) {
    private lateinit var binding: FragmentRegisterBinding
    private val viewModel by viewModels<RegisterViewmodel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.loginNow.setOnClickListener {
            findNavController().navigate(R.id.action_registerFragment_to_loginFragment)
        }

        binding.apply {
            RegisterOptionRegister.setOnClickListener {
                val user = User(
                    nameInputRegister.text.toString().trim(),
                    lastnameInputRegister.text.toString().trim(),
                    emailInputRegister.text.toString().trim()
                )
                val password = passwordInputRegister.text.toString().trim()
                viewModel.createAccountWithEmailAndPassword(user, password)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.register.collect { resource ->
                        when (resource) {
                            is Resource.Loading -> {
                                binding.RegisterOptionRegister.startAnimation()
                            }
                            is Resource.Success -> {
                                Log.d("test", resource.data.toString())
                                binding.RegisterOptionRegister.revertAnimation()
                                Intent(requireActivity(), ShoppingActivity::class.java).also { intent ->
                                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
                                    startActivity(intent)
                                }
                            }
                            is Resource.Error -> {
                                Log.e("test", resource.message.toString())
                                binding.RegisterOptionRegister.revertAnimation()
                                val msg = resource.message ?: ""
                                if (msg == "PERMANENTLY_DELETED") {
                                    Toast.makeText(requireContext(), "Bu hesap kalıcı olarak silinmiştir. StoneXpert ekibi ile iletişime geçin.", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                                }
                            }
                            else -> Unit
                        }
                    }
                }
                launch {
                    viewModel.validation.collect { validation ->
                        if (validation.email is RegisterValidation.Failed) {
                            withContext(Dispatchers.Main) {
                                binding.emailInputRegister.apply {
                                    requestFocus()
                                    error = validation.email.message
                                }
                            }
                        }
                        if (validation.password is RegisterValidation.Failed) {
                            withContext(Dispatchers.Main) {
                                binding.passwordInputRegister.apply {
                                    requestFocus()
                                    error = validation.password.message
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

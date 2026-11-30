package com.example.stonexpert.fragments.shopping

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.stonexpert.BuildConfig
import com.example.stonexpert.R
import com.example.stonexpert.activities.LoginRegisterActivity
import com.example.stonexpert.databinding.FragmentProfileBinding
import com.example.stonexpert.utilities.Resource
import com.example.stonexpert.utilities.showBottomNavigationView
import com.example.stonexpert.viewmodel.ProfileViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest

@AndroidEntryPoint
class ProfileFragment: Fragment(R.layout.fragment_profile) {
    private lateinit var binding: FragmentProfileBinding
    private val viewModel by viewModels<ProfileViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.constraintProfile.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_userAccountFragment)
        }
        binding.linearOrders.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_ordersFragment)
        }
        binding.linearAllOrders.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_ordersFragment)
        }
        binding.linearBilling.setOnClickListener {
            val action = ProfileFragmentDirections.actionProfileFragmentToBillingFragment(
                0f,
                emptyArray(),
                false
            )
            findNavController().navigate(action)
        }
        binding.linearLogOut.setOnClickListener {
            viewModel.logout()
            val intent = Intent(requireActivity(), LoginRegisterActivity::class.java)
            startActivity(intent)
            requireActivity().finish()
        }
        binding.linearManageUsers.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_manageUsersFragment)
        }
        binding.linearManageProducts.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_manageProductsFragment)
        }
        binding.linearManageOrders.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_manageOrdersFragment)
        }
        binding.linearCurrency.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_currencyFragment)
        }
        binding.linearDeactivate.setOnClickListener {
            showDeactivateAccountConfirmationDialog()
        }
        binding.linearDeleteAccount.setOnClickListener {
            showPermanentDeleteAccountConfirmationDialog()
        }
        binding.tvVersion.text = "Version ${BuildConfig.VERSION_CODE}"

        lifecycleScope.launchWhenStarted {
            viewModel.user.collectLatest {
                when(it){
                    is Resource.Loading -> {
                        binding.progressbarSettings.visibility = View.VISIBLE
                    }
                    is Resource.Success -> {
                        binding.progressbarSettings.visibility = View.GONE
                        Glide.with(requireView()).load(it.data!!.imagePath).error(
                            ColorDrawable(Color.BLACK)).into(binding.imageUser)
                        binding.tvUserName.text = "${it.data.firstName} ${it.data.lastName}"
                        if (it.data.role.equals("admin", ignoreCase = true)) {
                            binding.tvAdmin.visibility = View.VISIBLE
                            binding.linearAdminPanel.visibility = View.VISIBLE
                            binding.linearDeactivate.visibility = View.GONE
                        } else {
                            binding.tvAdmin.visibility = View.GONE
                            binding.linearAdminPanel.visibility = View.GONE
                            binding.linearDeactivate.visibility = View.VISIBLE
                        }
                    }
                    is Resource.Error -> {
                        Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                        binding.progressbarSettings.visibility = View.GONE
                    }
                    else -> Unit
                }
            }
        }
    }

    private fun showDeactivateAccountConfirmationDialog() {
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Hesabı Pasifleştir")
            .setMessage("Hesabınızı pasifleştirmek istediğinize emin misiniz?")
            .setNegativeButton("İptal") { dialog, _ -> dialog.dismiss() }
            .setPositiveButton("Evet") { dialog, _ ->
                dialog.dismiss()
                showPasswordPromptDialog()
            }
            .show()
    }

    private fun showPasswordPromptDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_deactivate_password, null)
        val edPassword1 = dialogView.findViewById<android.widget.EditText>(R.id.edPassword1)
        val edPassword2 = dialogView.findViewById<android.widget.EditText>(R.id.edPassword2)

        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Şifre Doğrulama")
            .setView(dialogView)
            .setNegativeButton("İptal") { dialog, _ -> dialog.dismiss() }
            .setPositiveButton("Onayla") { _, _ ->
                val pass1 = edPassword1.text.toString().trim()
                val pass2 = edPassword2.text.toString().trim()
                if (pass1.isEmpty() || pass2.isEmpty()) {
                    Toast.makeText(requireContext(), "Lütfen şifreyi iki kez girin", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                if (pass1 != pass2) {
                    Toast.makeText(requireContext(), "Şifreler uyuşmuyor", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                viewModel.deactivateAccount(pass1) { resource ->
                    when (resource) {
                        is Resource.Success -> {
                            val code = resource.data ?: ""
                            showDeactivationCodeDialog(code)
                        }
                        is Resource.Error -> {
                            Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
                        }
                        else -> Unit
                    }
                }
            }
            .show()
    }

    private fun showDeactivationCodeDialog(code: String) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_deactivation_code, null)
        val tvCode = dialogView.findViewById<android.widget.TextView>(R.id.tvDeactivationCode)
        tvCode.text = code

        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Hesap Pasifleştirildi")
            .setView(dialogView)
            .setPositiveButton("Tamam") { dialog2, _ ->
                dialog2.dismiss()
                val intent = Intent(requireActivity(), LoginRegisterActivity::class.java)
                startActivity(intent)
                requireActivity().finish()
            }
            .setCancelable(false)
            .show()
    }

    private fun showPermanentDeleteAccountConfirmationDialog() {
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Hesabı Kalıcı Olarak Sil")
            .setMessage("Hesabınızı ve tüm verilerinizi kalıcı olarak silmek istediğinize emin misiniz? Bu işlem geri alınamaz.")
            .setNegativeButton("İptal") { dialog, _ -> dialog.dismiss() }
            .setPositiveButton("Evet, Sil") { dialog, _ ->
                dialog.dismiss()
                showPermanentDeletePasswordPromptDialog()
            }
            .show()
    }

    private fun showPermanentDeletePasswordPromptDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_deactivate_password, null)
        val edPassword1 = dialogView.findViewById<android.widget.EditText>(R.id.edPassword1)
        val edPassword2 = dialogView.findViewById<android.widget.EditText>(R.id.edPassword2)

        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Şifre Doğrulama")
            .setView(dialogView)
            .setNegativeButton("İptal") { dialog, _ -> dialog.dismiss() }
            .setPositiveButton("Onayla ve Sil") { _, _ ->
                val pass1 = edPassword1.text.toString().trim()
                val pass2 = edPassword2.text.toString().trim()
                if (pass1.isEmpty() || pass2.isEmpty()) {
                    Toast.makeText(requireContext(), "Lütfen şifreyi iki kez girin", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                if (pass1 != pass2) {
                    Toast.makeText(requireContext(), "Şifreler uyuşmuyor", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                viewModel.deleteAccountPermanently(pass1) { resource ->
                    when (resource) {
                        is Resource.Success -> {
                            Toast.makeText(requireContext(), "Hesabınız kalıcı olarak silindi", Toast.LENGTH_LONG).show()
                            val intent = Intent(requireActivity(), LoginRegisterActivity::class.java)
                            startActivity(intent)
                            requireActivity().finish()
                        }
                        is Resource.Error -> {
                            Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
                        }
                        else -> Unit
                    }
                }
            }
            .show()
    }

    override fun onResume(){
        super.onResume()
        showBottomNavigationView()
    }
}

package com.example.stonexpert.fragments.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SwitchCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.stonexpert.R
import com.example.stonexpert.adapters.ManageUsersAdapter
import com.example.stonexpert.adapters.UserItem
import com.example.stonexpert.databinding.FragmentManageUsersBinding
import com.example.stonexpert.utilities.Resource
import com.example.stonexpert.viewmodel.ManageUsersViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest

@AndroidEntryPoint
class ManageUsersFragment : Fragment() {
    private lateinit var binding: FragmentManageUsersBinding
    private val viewModel by viewModels<ManageUsersViewModel>()
    private val usersAdapter by lazy { ManageUsersAdapter() }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentManageUsersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRv()

        binding.imageCloseManageUsers.setOnClickListener {
            findNavController().navigateUp()
        }

        usersAdapter.onClick = { userItem ->
            showEditUserDialog(userItem)
        }

        lifecycleScope.launchWhenStarted {
            viewModel.users.collectLatest {
                when (it) {
                    is Resource.Loading -> {
                        binding.progressbarManageUsers.visibility = View.VISIBLE
                    }
                    is Resource.Success -> {
                        binding.progressbarManageUsers.visibility = View.GONE
                        usersAdapter.differ.submitList(it.data)
                        if (it.data.isNullOrEmpty()) {
                            binding.tvEmptyManageUsers.visibility = View.VISIBLE
                        } else {
                            binding.tvEmptyManageUsers.visibility = View.GONE
                        }
                    }
                    is Resource.Error -> {
                        binding.progressbarManageUsers.visibility = View.GONE
                        Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                    }
                    else -> Unit
                }
            }
        }
    }

    private fun setupRv() {
        binding.rvManageUsers.apply {
            adapter = usersAdapter
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false)
        }
    }

    private fun showEditUserDialog(userItem: UserItem) {
        val view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_admin_edit_user, null)
        val edFirstName = view.findViewById<EditText>(R.id.edAdminFirstName)
        val edLastName = view.findViewById<EditText>(R.id.edAdminLastName)
        val edEmail = view.findViewById<EditText>(R.id.edAdminEmail)
        val switchDeactivated = view.findViewById<SwitchCompat>(R.id.switchAdminDeactivated)
        val btnResetImage = view.findViewById<Button>(R.id.btnAdminResetImage)
        val btnSave = view.findViewById<Button>(R.id.btnAdminSaveUser)
        val btnDelete = view.findViewById<Button>(R.id.btnAdminDeleteUser)

        val user = userItem.user
        edFirstName.setText(user.firstName)
        edLastName.setText(user.lastName)
        edEmail.setText(user.email)
        switchDeactivated.isChecked = user.isDeactivated

        val dialog = AlertDialog.Builder(requireContext())
            .setView(view)
            .create()

        btnResetImage.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Profil Resmini Sıfırla")
                .setMessage("Bu kullanıcının profil resmini sıfırlamak istediğinize emin misiniz?")
                .setNegativeButton("İptal") { d, _ -> d.dismiss() }
                .setPositiveButton("Sıfırla") { d, _ ->
                    d.dismiss()
                    val resetUser = user.copy(imagePath = "")
                    viewModel.updateUser(userItem.id, resetUser) { res ->
                        when (res) {
                            is Resource.Success -> {
                                Toast.makeText(requireContext(), "Profil resmi sıfırlandı", Toast.LENGTH_SHORT).show()
                                dialog.dismiss()
                            }
                            is Resource.Error -> {
                                Toast.makeText(requireContext(), "Hata: ${res.message}", Toast.LENGTH_SHORT).show()
                            }
                            else -> Unit
                        }
                    }
                }
                .show()
        }

        btnSave.setOnClickListener {
            val updatedUser = user.copy(
                firstName = edFirstName.text.toString().trim(),
                lastName = edLastName.text.toString().trim(),
                email = edEmail.text.toString().trim(),
                role = user.role,
                isDeactivated = switchDeactivated.isChecked
            )
            viewModel.updateUser(userItem.id, updatedUser) { res ->
                when (res) {
                    is Resource.Success -> {
                        Toast.makeText(requireContext(), "Kullanıcı güncellendi", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                    }
                    is Resource.Error -> {
                        Toast.makeText(requireContext(), "Hata: ${res.message}", Toast.LENGTH_SHORT).show()
                    }
                    else -> Unit
                }
            }
        }

        btnDelete.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Kullanıcıyı Sil")
                .setMessage("Bu kullanıcıyı kalıcı olarak silmek istediğinize emin misiniz?")
                .setNegativeButton("İptal") { d, _ -> d.dismiss() }
                .setPositiveButton("Sil") { d, _ ->
                    d.dismiss()
                    viewModel.deleteUser(userItem.id) { res ->
                        when (res) {
                            is Resource.Success -> {
                                Toast.makeText(requireContext(), "Kullanıcı silindi", Toast.LENGTH_SHORT).show()
                                dialog.dismiss()
                            }
                            is Resource.Error -> {
                                Toast.makeText(requireContext(), "Hata: ${res.message}", Toast.LENGTH_SHORT).show()
                            }
                            else -> Unit
                        }
                    }
                }
                .show()
        }

        dialog.show()
    }
}

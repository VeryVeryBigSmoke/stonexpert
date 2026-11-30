package com.example.stonexpert.fragments.settings

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.stonexpert.adapters.AdminImagesAdapter
import com.example.stonexpert.databinding.FragmentAddProductBinding
import com.example.stonexpert.utilities.Resource
import com.example.stonexpert.viewmodel.ManageProductsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AddProductFragment : Fragment() {
    private lateinit var binding: FragmentAddProductBinding
    private val viewModel by viewModels<ManageProductsViewModel>()
    private val imagesAdapter by lazy { AdminImagesAdapter() }
    private val selectedImageUris = mutableListOf<Uri>()
    private var imagePickerLauncher: ActivityResultLauncher<Intent>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        imagePickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val uri = result.data?.data
            if (uri != null) {
                selectedImageUris.add(uri)
                imagesAdapter.differ.submitList(selectedImageUris.map { it.toString() })
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentAddProductBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvAddProductImages.apply {
            adapter = imagesAdapter
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false)
        }

        imagesAdapter.onDeleteClick = { uriString ->
            val uriToRemove = selectedImageUris.find { it.toString() == uriString }
            if (uriToRemove != null) {
                selectedImageUris.remove(uriToRemove)
                imagesAdapter.differ.submitList(selectedImageUris.map { it.toString() })
            }
        }

        binding.btnAddProductPickImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply { type = "image/*" }
            imagePickerLauncher?.launch(intent)
        }

        binding.btnAddProductSave.setOnClickListener {
            val name = binding.edAddProductName.text.toString().trim()
            val category = binding.edAddProductCategory.text.toString().trim()
            val price = binding.edAddProductPrice.text.toString().replace(",", ".").toDoubleOrNull() ?: 0.0
            val stock = binding.edAddProductStock.text.toString().replace(",", ".").toDoubleOrNull() ?: 0.0
            val offer = binding.edAddProductOfferPercentage.text.toString().replace(",", ".").toFloatOrNull()
            val description = binding.edAddProductDescription.text.toString().trim()

            viewModel.addProduct(name, category, price, stock, description, offer, selectedImageUris) { res ->
                when (res) {
                    is Resource.Loading -> {
                        binding.btnAddProductSave.startAnimation()
                    }
                    is Resource.Success -> {
                        binding.btnAddProductSave.revertAnimation()
                        Toast.makeText(requireContext(), "Ürün başarıyla eklendi!", Toast.LENGTH_SHORT).show()
                        resetForm()
                    }
                    is Resource.Error -> {
                        binding.btnAddProductSave.revertAnimation()
                        Toast.makeText(requireContext(), "Hata: ${res.message}", Toast.LENGTH_SHORT).show()
                    }
                    else -> Unit
                }
            }
        }
    }

    private fun resetForm() {
        binding.edAddProductName.setText("")
        binding.edAddProductCategory.setText("")
        binding.edAddProductPrice.setText("")
        binding.edAddProductStock.setText("")
        binding.edAddProductOfferPercentage.setText("")
        binding.edAddProductDescription.setText("")
        selectedImageUris.clear()
        imagesAdapter.differ.submitList(emptyList())
    }
}

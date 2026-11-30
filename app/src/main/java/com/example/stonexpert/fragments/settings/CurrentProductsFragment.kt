package com.example.stonexpert.fragments.settings

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.stonexpert.R
import com.example.stonexpert.adapters.AdminImagesAdapter
import com.example.stonexpert.adapters.CurrentProductsAdapter
import com.example.stonexpert.data.Product
import com.example.stonexpert.databinding.FragmentCurrentProductsBinding
import com.example.stonexpert.utilities.Resource
import com.example.stonexpert.viewmodel.ManageProductsViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest

@AndroidEntryPoint
class CurrentProductsFragment : Fragment() {
    private lateinit var binding: FragmentCurrentProductsBinding
    private val viewModel by viewModels<ManageProductsViewModel>()
    private val productsAdapter by lazy { CurrentProductsAdapter() }
    private var selectedNewImageUris = mutableListOf<Uri>()
    private var editImagePickerLauncher: ActivityResultLauncher<Intent>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        editImagePickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val uri = result.data?.data
            if (uri != null) {
                selectedNewImageUris.add(uri)
                Toast.makeText(requireContext(), "Yeni görsel eklendi", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentCurrentProductsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRv()

        productsAdapter.onClick = { product ->
            showEditProductDialog(product)
        }

        lifecycleScope.launchWhenStarted {
            viewModel.products.collectLatest {
                when (it) {
                    is Resource.Loading -> {
                        binding.progressbarCurrentProducts.visibility = View.VISIBLE
                    }
                    is Resource.Success -> {
                        binding.progressbarCurrentProducts.visibility = View.GONE
                        productsAdapter.differ.submitList(it.data)
                        if (it.data.isNullOrEmpty()) {
                            binding.tvEmptyCurrentProducts.visibility = View.VISIBLE
                        } else {
                            binding.tvEmptyCurrentProducts.visibility = View.GONE
                        }
                    }
                    is Resource.Error -> {
                        binding.progressbarCurrentProducts.visibility = View.GONE
                        Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                    }
                    else -> Unit
                }
            }
        }
    }

    private fun setupRv() {
        binding.rvCurrentProducts.apply {
            adapter = productsAdapter
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false)
        }
    }

    private fun showEditProductDialog(product: Product) {
        selectedNewImageUris.clear()
        val view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_admin_edit_product, null)
        val edName = view.findViewById<EditText>(R.id.edAdminProductName)
        val edCategory = view.findViewById<EditText>(R.id.edAdminProductCategory)
        val edPrice = view.findViewById<EditText>(R.id.edAdminProductPrice)
        val edStock = view.findViewById<EditText>(R.id.edAdminProductStock)
        val edOffer = view.findViewById<EditText>(R.id.edAdminProductOfferPercentage)
        val edDescription = view.findViewById<EditText>(R.id.edAdminProductDescription)
        val rvImages = view.findViewById<RecyclerView>(R.id.rvAdminProductImages)
        val btnAddImage = view.findViewById<Button>(R.id.btnAdminAddImage)
        val btnSave = view.findViewById<Button>(R.id.btnAdminSaveProduct)
        val btnDelete = view.findViewById<Button>(R.id.btnAdminDeleteProduct)

        edName.setText(product.name)
        edCategory.setText(product.category)
        edPrice.setText(product.price.toString())
        edStock.setText(product.stockInM3.toString())
        edOffer.setText(product.offerPercentage?.toString() ?: "")
        edDescription.setText(product.description ?: "")

        val currentImages = product.images.toMutableList()
        val imagesAdapter = AdminImagesAdapter()
        rvImages.apply {
            adapter = imagesAdapter
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false)
        }
        imagesAdapter.differ.submitList(currentImages)

        imagesAdapter.onDeleteClick = { imageUrl ->
            currentImages.remove(imageUrl)
            imagesAdapter.differ.submitList(currentImages.toList())
        }

        btnAddImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply { type = "image/*" }
            editImagePickerLauncher?.launch(intent)
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setView(view)
            .create()

        btnSave.setOnClickListener {
            val name = edName.text.toString().trim()
            val category = edCategory.text.toString().trim()
            val price = edPrice.text.toString().replace(",", ".").toDoubleOrNull() ?: 0.0
            val stock = edStock.text.toString().replace(",", ".").toDoubleOrNull() ?: 0.0
            val offer = edOffer.text.toString().replace(",", ".").toFloatOrNull()
            val description = edDescription.text.toString().trim()

            val updatedProduct = product.copy(
                name = name,
                category = category,
                price = price,
                stockInM3 = stock,
                offerPercentage = offer,
                description = description,
                images = currentImages
            )

            viewModel.updateProduct(product.id, updatedProduct, selectedNewImageUris) { res ->
                when (res) {
                    is Resource.Success -> {
                        Toast.makeText(requireContext(), "Ürün güncellendi", Toast.LENGTH_SHORT).show()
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
                .setTitle("Ürünü Sil")
                .setMessage("Bu ürünü silmek istediğinize emin misiniz?")
                .setNegativeButton("İptal") { d, _ -> d.dismiss() }
                .setPositiveButton("Sil") { d, _ ->
                    d.dismiss()
                    viewModel.deleteProduct(product.id) { res ->
                        when (res) {
                            is Resource.Success -> {
                                Toast.makeText(requireContext(), "Ürün silindi", Toast.LENGTH_SHORT).show()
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

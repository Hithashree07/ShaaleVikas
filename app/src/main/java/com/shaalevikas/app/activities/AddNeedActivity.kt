package com.shaalevikas.app.activities

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.shaalevikas.app.databinding.ActivityAddNeedBinding
import com.shaalevikas.app.models.Need
import com.shaalevikas.app.utils.FirebaseRepository
import kotlinx.coroutines.launch

class AddNeedActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddNeedBinding
    private val repo = FirebaseRepository()
    private var selectedImageUri: Uri? = null

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            binding.ivPreview.setImageURI(it)
            binding.ivPreview.visibility = View.VISIBLE
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddNeedBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "Add New Need"
        }

        // Setup category spinner
        val categories = listOf("Infrastructure", "Furniture", "Sanitation", "Library", "Sports", "Technology", "Other")
        binding.spinnerCategory.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        // Priority spinner
        val priorities = listOf("High", "Medium", "Low")
        binding.spinnerPriority.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, priorities).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        binding.btnPickImage.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        binding.btnSubmit.setOnClickListener { submitNeed() }
    }

    private fun submitNeed() {
        val title = binding.etTitle.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val costStr = binding.etCost.text.toString().trim()
        val category = binding.spinnerCategory.selectedItem.toString()
        val priority = binding.spinnerPriority.selectedItem.toString()

        if (title.isEmpty() || description.isEmpty() || costStr.isEmpty()) {
            Snackbar.make(binding.root, "Please fill all required fields", Snackbar.LENGTH_SHORT).show()
            return
        }

        val cost = costStr.toDoubleOrNull() ?: run {
            Toast.makeText(this, "Enter a valid cost", Toast.LENGTH_SHORT).show()
            return
        }

        setLoading(true)

        lifecycleScope.launch {
            var imageUrl = ""

            // Upload image if selected
            selectedImageUri?.let { uri ->
                val uploadResult = repo.uploadImage(uri, "needs/${System.currentTimeMillis()}.jpg")
                uploadResult.onSuccess { url -> imageUrl = url }
                    .onFailure {
                        setLoading(false)
                        Snackbar.make(binding.root, "Image upload failed. Saving without image.", Snackbar.LENGTH_SHORT).show()
                    }
            }

            val need = Need(
                title = title,
                description = description,
                category = category,
                costEstimate = cost,
                priority = priority,
                imageUrl = imageUrl,
                status = "Open"
            )

            val result = repo.addNeed(need)
            setLoading(false)
            result.onSuccess {
                Toast.makeText(this@AddNeedActivity, "Need added successfully!", Toast.LENGTH_SHORT).show()
                finish()
            }.onFailure { e ->
                Snackbar.make(binding.root, e.message ?: "Failed to add need", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnSubmit.isEnabled = !loading
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}

package com.shaalevikas.app.activities

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.android.material.snackbar.Snackbar
import com.shaalevikas.app.R
import com.shaalevikas.app.adapters.DonationAdapter
import com.shaalevikas.app.databinding.ActivityNeedDetailBinding
import com.shaalevikas.app.databinding.DialogDonationBinding
import com.shaalevikas.app.models.Donation
import com.shaalevikas.app.utils.FirebaseRepository
import android.content.Intent
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.launch



class NeedDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNeedDetailBinding
    private val repo = FirebaseRepository()
    private var needId: String = ""
    private lateinit var donationAdapter: DonationAdapter
    private var pendingDonation: Donation? = null

    private val upiPaymentLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val data = result.data?.getStringExtra("response") ?: result.data?.extras?.getString("response") ?: ""
        if (data.contains("Status=SUCCESS", ignoreCase = true) || data.contains("Status=Submitted", ignoreCase = true) || result.resultCode == RESULT_OK) {
            pendingDonation?.let { performSubmitDonation(it) }
        } else {
            Toast.makeText(this, "Transaction failed or cancelled", Toast.LENGTH_SHORT).show()
        }
        pendingDonation = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNeedDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "Need Details"
        }

        needId = intent.getStringExtra("needId") ?: run { finish(); return }

        donationAdapter = DonationAdapter()
        binding.rvDonations.adapter = donationAdapter

        binding.btnDonate.setOnClickListener { showDonationDialog() }

        loadNeed()
    }

    private fun loadNeed() {
        lifecycleScope.launch {
            binding.progressBar.visibility = View.VISIBLE

            val needResult = repo.getNeedById(needId)
            needResult.onSuccess { need ->
                binding.progressBar.visibility = View.GONE
                binding.tvTitle.text = need.title
                binding.tvDescription.text = need.description
                binding.tvCategory.text = need.category
                binding.tvPriority.text = "Priority: ${need.priority}"
                binding.tvStatus.text = need.status
                binding.tvCostEstimate.text = "Cost Estimate: ₹${String.format("%.0f", need.costEstimate)}"
                binding.tvFundsCollected.text = "Collected: ₹${String.format("%.0f", need.fundsCollected)}"
                binding.progressFunds.progress = need.progressPercent
                binding.tvProgress.text = "${need.progressPercent}% funded"

                // Set status chip color
                val statusColor = when (need.status) {
                    "Completed" -> R.color.status_completed
                    "In Progress" -> R.color.status_in_progress
                    else -> R.color.status_open
                }
                binding.tvStatus.setBackgroundResource(statusColor)

                // Load before image
                val beforeModel: Any? = if (need.category == "Furniture" && (need.imageUrl.isEmpty() || need.imageUrl.contains("broken_school_benches"))) {
                    R.drawable.broken_school_benches
                } else if (need.imageUrl.isNotEmpty()) {
                    need.imageUrl
                } else {
                    null
                }

                if (beforeModel != null) {
                    Glide.with(this@NeedDetailActivity).load(beforeModel)
                        .placeholder(R.drawable.placeholder_image).into(binding.ivBefore)
                    binding.tvBeforeLabel.visibility = View.VISIBLE
                }

                // Load after image (completed projects)
                if (need.afterImageUrl.isNotEmpty()) {
                    binding.afterImageCard.visibility = View.VISIBLE
                    Glide.with(this@NeedDetailActivity).load(need.afterImageUrl)
                        .placeholder(R.drawable.placeholder_image).into(binding.ivAfter)
                }

                // Hide donation button if completed
                if (need.status == "Completed") {
                    binding.btnDonate.visibility = View.GONE
                    binding.tvCompletedBanner.visibility = View.VISIBLE
                }
            }.onFailure {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this@NeedDetailActivity, "Error loading need", Toast.LENGTH_SHORT).show()
                finish()
            }

            // Load donations
            val donationsResult = repo.getDonationsForNeed(needId)
            donationsResult.onSuccess { donations ->
                donationAdapter.submitList(donations)
                binding.tvDonationsCount.text = "Supporters (${donations.size})"
            }
        }
    }

    private fun showDonationDialog() {
        val dialogBinding = DialogDonationBinding.inflate(layoutInflater)

        AlertDialog.Builder(this)
            .setTitle("Make a Donation")
            .setView(dialogBinding.root)
            .setPositiveButton("Donate") { _, _ ->
                val amountStr = dialogBinding.etAmount.text.toString().trim()
                val message = dialogBinding.etMessage.text.toString().trim()
                val donationType = when {
                    dialogBinding.rbItems.isChecked    -> "Items"
                    dialogBinding.rbVolunteer.isChecked -> "Volunteer"
                    else                                -> "Funds"
                }

                val amount = amountStr.toDoubleOrNull() ?: 0.0
                if (amount <= 0 && donationType == "Funds") {
                    Toast.makeText(this, "Enter a valid amount", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                initiateUPIPayment(amount, message, donationType)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun initiateUPIPayment(amount: Double, message: String, donationType: String) {
        lifecycleScope.launch {
            val userResult = repo.getCurrentUser()
            userResult.onSuccess { user ->
                val donation = Donation(
                    needId = needId,
                    donorId = user.uid,
                    donorName = user.name,
                    donorCity = user.city,
                    amount = amount,
                    message = message,
                    donationType = donationType
                )

                if (donationType == "Funds") {

                    Toast.makeText(this@NeedDetailActivity, "Test Mode: UPI Bypassed", Toast.LENGTH_SHORT).show()
                    performSubmitDonation(donation)
                    

                } else {

                    performSubmitDonation(donation)
                }
            }.onFailure {
                Snackbar.make(binding.root, "Could not load user info", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun performSubmitDonation(donation: Donation) {
        lifecycleScope.launch {
            val result = repo.addDonation(donation)
            result.onSuccess {
                Snackbar.make(binding.root, "🎉 Thank you for your support!", Snackbar.LENGTH_LONG).show()
                loadNeed()
            }.onFailure { e ->
                Snackbar.make(binding.root, e.message ?: "Submission failed", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}

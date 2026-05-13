package com.shaalevikas.app.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.shaalevikas.app.databinding.ActivityRegisterBinding
import com.shaalevikas.app.utils.FirebaseRepository
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val repo = FirebaseRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "Create Account"
        }

        binding.btnRegister.setOnClickListener { attemptRegister() }
    }

    private fun attemptRegister() {
        val name     = binding.etName.text.toString().trim()
        val email    = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val city     = binding.etCity.text.toString().trim()
        val role     = if (binding.rbHeadmaster.isChecked) "Headmaster" else "Alumni"

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || city.isEmpty()) {
            Snackbar.make(binding.root, "Please fill all fields", Snackbar.LENGTH_SHORT).show()
            return
        }
        
        if (role == "Headmaster" && email.lowercase() != "hithashree6362@gmail.com") {
            Snackbar.make(binding.root, "Unauthorized: Only the admin can register as Headmaster", Snackbar.LENGTH_LONG).show()
            return
        }
        if (password.length < 6) {
            Snackbar.make(binding.root, "Password must be at least 6 characters", Snackbar.LENGTH_SHORT).show()
            return
        }

        setLoading(true)
        lifecycleScope.launch {
            val result = repo.registerUser(email, password, name, city, role)
            setLoading(false)
            result.onSuccess {
                startActivity(Intent(this@RegisterActivity, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })
            }.onFailure { e ->
                Snackbar.make(binding.root, e.message ?: "Registration failed", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnRegister.isEnabled = !loading
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}

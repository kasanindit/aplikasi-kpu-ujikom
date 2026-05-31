package com.example.kpu_ujikom

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.example.kpu_ujikom.databinding.ActivityRegisterBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException

class RegisterActivity : ComponentActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        setupForm()
        setupActions()
    }

    private fun setupForm() {
        binding.btnRegister.isEnabled = false

        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                setRegisterButtonEnabled()
            }

            override fun afterTextChanged(s: Editable?) = Unit
        }

        binding.edtEmail.addTextChangedListener(watcher)
        binding.edtPassword.addTextChangedListener(watcher)
        binding.edtConfirmPassword.addTextChangedListener(watcher)
    }

    private fun setupActions() {
        binding.btnRegister.setOnClickListener {
            registerWithEmailAndPassword()
        }

        binding.txtToLogin.setOnClickListener {
            finish()
        }
    }

    private fun registerWithEmailAndPassword() {
        val email = binding.edtEmail.text.toString().trim()
        val password = binding.edtPassword.text.toString()
        val confirmPassword = binding.edtConfirmPassword.text.toString()

        when {
            email.isBlank() -> binding.edtEmail.error = "Email wajib diisi"
            password.isBlank() -> binding.edtPassword.error = "Password wajib diisi"
            password.length < 6 -> binding.edtPassword.error = "Password minimal 6 karakter"
            confirmPassword.isBlank() -> binding.edtConfirmPassword.error = "Konfirmasi password wajib diisi"
            password != confirmPassword -> binding.edtConfirmPassword.error = "Konfirmasi password tidak sama"
            else -> createFirebaseUser(email, password)
        }
    }

    private fun createFirebaseUser(email: String, password: String) {
        showLoading(true)
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                showLoading(false)

                if (task.isSuccessful) {
                    Toast.makeText(this, "Register berhasil", Toast.LENGTH_SHORT).show()
                    openDashboard()
                } else {
                    showRegisterError(task.exception)
                }
            }
    }

    private fun showRegisterError(exception: Exception?) {
        if (exception is FirebaseAuthException) {
            val message = when (exception.errorCode) {
                "ERROR_INVALID_EMAIL" -> getString(R.string.format_email_tidak_valid)
                "ERROR_EMAIL_ALREADY_IN_USE" -> "Email sudah terdaftar. Silakan login."
                "ERROR_WEAK_PASSWORD" -> "Password terlalu lemah. Gunakan minimal 6 karakter."
                else -> "Register gagal: ${exception.message}"
            }
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Register gagal: ${exception?.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setRegisterButtonEnabled() {
        binding.btnRegister.isEnabled =
            binding.edtEmail.text.toString().trim().isNotEmpty() &&
                binding.edtPassword.text.toString().isNotEmpty() &&
                binding.edtConfirmPassword.text.toString().isNotEmpty()
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnRegister.isEnabled = !isLoading &&
            binding.edtEmail.text.toString().trim().isNotEmpty() &&
            binding.edtPassword.text.toString().isNotEmpty() &&
            binding.edtConfirmPassword.text.toString().isNotEmpty()
        binding.txtToLogin.isEnabled = !isLoading
    }

    private fun openDashboard() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}

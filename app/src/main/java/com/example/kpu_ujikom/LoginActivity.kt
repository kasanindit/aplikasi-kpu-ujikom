package com.example.kpu_ujikom

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.appcompat.app.AppCompatActivity
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.lifecycle.lifecycleScope
import com.example.kpu_ujikom.databinding.ActivityLoginBinding
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch

class LoginActivity : ComponentActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var binding: ActivityLoginBinding
    private lateinit var credentialManager: CredentialManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        credentialManager = CredentialManager.create(this)

        if (auth.currentUser != null) {
            openDashboard()
            return
        }

        setupForm()
        setupActions()
    }

    private fun setupForm() {
        binding.btnLogin.isEnabled = false

        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                setLoginButtonEnabled()
            }

            override fun afterTextChanged(s: Editable?) = Unit
        }

        binding.edtEmail.addTextChangedListener(watcher)
        binding.edtPassword.addTextChangedListener(watcher)
    }

    private fun setupActions() {
        binding.btnLogin.setOnClickListener {
            loginWithEmailAndPassword()
        }

        binding.btnLoginWithGoogle.setOnClickListener {
            loginWithGoogle()
        }

        binding.txtToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun loginWithEmailAndPassword() {
        val email = binding.edtEmail.text.toString().trim()
        val password = binding.edtPassword.text.toString()

        if (email.isBlank() || password.isBlank()) {
            Toast.makeText(
                this,
                getString(R.string.email_dan_password_tidak_boleh_kosong),
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        showLoading(true)
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                showLoading(false)

                if (task.isSuccessful) {
                    Toast.makeText(this, "Login berhasil", Toast.LENGTH_SHORT).show()
                    openDashboard()
                } else {
                    showFirebaseLoginError(task.exception)
                }
            }
    }

    private fun loginWithGoogle() {
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(getString(R.string.default_web_client_id))
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        showLoading(true)
        lifecycleScope.launch {
            try {
                val result = credentialManager.getCredential(
                    context = this@LoginActivity,
                    request = request
                )
                val credential = result.credential

                if (
                    credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
                    loginFirebaseWithGoogle(googleCredential.idToken)
                } else {
                    showLoading(false)
                    Toast.makeText(
                        this@LoginActivity,
                        "Credential Google tidak valid",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                showLoading(false)
                Toast.makeText(
                    this@LoginActivity,
                    "Login Google dibatalkan atau gagal",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun loginFirebaseWithGoogle(idToken: String) {
        val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)

        auth.signInWithCredential(firebaseCredential)
            .addOnCompleteListener { task ->
                showLoading(false)

                if (task.isSuccessful) {
                    Toast.makeText(this, "Login Google berhasil", Toast.LENGTH_SHORT).show()
                    openDashboard()
                } else {
                    Toast.makeText(this, "Login Firebase gagal", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun showFirebaseLoginError(exception: Exception?) {
        if (exception is FirebaseAuthException) {
            val message = when (exception.errorCode) {
                "ERROR_WRONG_PASSWORD", "ERROR_INVALID_CREDENTIAL" -> getString(R.string.password_salah)
                "ERROR_USER_NOT_FOUND" -> getString(R.string.email_tidak_terdaftar)
                "ERROR_INVALID_EMAIL" -> getString(R.string.format_email_tidak_valid)
                else -> "Gagal login: ${exception.message}"
            }
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Gagal login: ${exception?.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setLoginButtonEnabled() {
        binding.btnLogin.isEnabled =
            binding.edtEmail.text.toString().trim().isNotEmpty() &&
                binding.edtPassword.text.toString().isNotEmpty()
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnLogin.isEnabled = !isLoading &&
            binding.edtEmail.text.toString().trim().isNotEmpty() &&
            binding.edtPassword.text.toString().isNotEmpty()
        binding.btnLoginWithGoogle.isEnabled = !isLoading
    }

    private fun openDashboard() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}

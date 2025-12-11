package com.example.zd7_v4

import android.os.Bundle
import android.util.Patterns
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.example.zd7_v4.R
import com.example.zd7_v4.AuthManager
import com.example.zd7_v4.databinding.FragmentLoginBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()
            if (validate(email, password)) {
                if (password == "123456") {
                    CoroutineScope(Dispatchers.IO).launch {
                        val dao = LibraryDatabase.getDatabase(requireContext()).libraryDao()
                        val readers = dao.getAllReaders()
                        val existing = readers.find { it.email == email }
                        if (existing == null) {
                            val newName = email.substringBefore("@").replaceFirstChar { it.uppercase() }
                            val newId = (readers.maxOfOrNull { it.id } ?: 0) + 1
                            dao.insertReader(Reader(newId, newName, email))
                        }
                        AuthManager.saveAuth(requireContext(), email, "student")
                        requireActivity().runOnUiThread {
                            findNavController().navigate(R.id.action_login_to_role)
                        }
                    }
                } else {
                    binding.tilPassword.error = "Неверный пароль"
                }
            }
        }
    }

    private fun validate(email: String, password: String): Boolean {
        var valid = true
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Некорректный email"
            valid = false
        } else {
            binding.tilEmail.error = null
        }
        if (password.isEmpty() || password.length < 6) {
            binding.tilPassword.error = "Минимум 6 символов"
            valid = false
        } else {
            binding.tilPassword.error = null
        }
        return valid
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
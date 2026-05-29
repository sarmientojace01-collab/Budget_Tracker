package com.example.budgettracker.ui.profile

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.budgettracker.databinding.FragmentProfileBinding
import com.example.budgettracker.ui.login.LoginActivity

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = requireContext().getSharedPreferences("auth", Context.MODE_PRIVATE)
        val email = prefs.getString("current_user", "") ?: ""
        val name  = prefs.getString("name_$email", email.substringBefore("@")
            .replaceFirstChar { it.uppercaseChar() }) ?: "User"

        binding.tvProfileName.text  = name
        binding.tvProfileEmail.text = email

        binding.btnLogout.setOnClickListener {
            prefs.edit()
                .putBoolean("logged_in", false)
                .remove("current_user")
                .apply()
            startActivity(Intent(requireContext(), LoginActivity::class.java))
            requireActivity().finish()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

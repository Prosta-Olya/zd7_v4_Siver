package com.example.zd7_v4

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import com.example.zd7_v4.databinding.FragmentReaderBooksBinding
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.zd7_v4.MainViewModel
import com.example.zd7_v4.LoanAdapter


class ReaderBooksFragment : Fragment() {

    private var _binding: FragmentReaderBooksBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReaderBooksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = LoanAdapter()
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            this.adapter = adapter
        }

        val viewModel = ViewModelProvider(this)[MainViewModel::class.java]
        viewModel.getLoansWithPenalty().observe(viewLifecycleOwner) { loans ->
            adapter.submitList(loans)
            binding.tvInfo.isVisible = loans.isEmpty()
            if (loans.isEmpty()) {
                binding.tvInfo.text = "У вас нет взятых книг"
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
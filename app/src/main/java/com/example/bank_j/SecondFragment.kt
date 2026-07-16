package com.example.bank_j

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.bank_j.databinding.FragmentSecondBinding
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class SecondFragment : Fragment() {

    private var _binding: FragmentSecondBinding? = null
    private val binding get() = _binding!!
    private val database = FirebaseDatabase.getInstance().getReference("deposits")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSecondBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonLoad.setOnClickListener {
            loadLastDeposit()
        }

        binding.buttonBack.setOnClickListener {
            findNavController().navigate(R.id.action_SecondFragment_to_FirstFragment)
        }
        
        loadLastDeposit()
    }

    private fun loadLastDeposit() {
        lifecycleScope.launch {
            try {
                val snapshot = database.orderByKey().limitToLast(1).get().await()
                val lastDeposit = snapshot.children.firstOrNull()?.getValue(BankDeposit::class.java)
                
                if (lastDeposit != null) {
                    binding.tvAccountTypeValue.text = lastDeposit.accountType
                    binding.tvTotalValue.text = "$ ${String.format("%.2f", lastDeposit.total)}"
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error al cargar de Firebase: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
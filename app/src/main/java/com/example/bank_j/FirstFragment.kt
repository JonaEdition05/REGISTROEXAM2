package com.example.bank_j

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.bank_j.databinding.FragmentFirstBinding
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class FirstFragment : Fragment() {

    private var _binding: FragmentFirstBinding? = null
    private val binding get() = _binding!!
    private val database = FirebaseDatabase.getInstance().getReference("deposits")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFirstBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonCalculate.setOnClickListener {
            calculateAndSave()
        }
    }

    private fun calculateAndSave() {
        val bankName = binding.etBankName.text.toString()
        val accountType = binding.spinnerAccountType.selectedItem.toString()
        val depositStr = binding.etDeposit.text.toString()
        val interestStr = binding.etInterest.text.toString()

        if (bankName.isEmpty() || depositStr.isEmpty() || interestStr.isEmpty()) {
            Toast.makeText(context, "Complete todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val deposit = depositStr.toDoubleOrNull() ?: 0.0
        val interest = interestStr.toDoubleOrNull() ?: 0.0
        val total = deposit + (deposit * interest / 100)

        val bankDeposit = BankDeposit(
            bankName = bankName,
            accountType = accountType,
            deposit = deposit,
            interest = interest,
            total = total
        )

        lifecycleScope.launch {
            try {
                database.push().setValue(bankDeposit).await()
                findNavController().navigate(R.id.action_FirstFragment_to_SecondFragment)
            } catch (e: Exception) {
                Toast.makeText(context, "Error al guardar en Firebase: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
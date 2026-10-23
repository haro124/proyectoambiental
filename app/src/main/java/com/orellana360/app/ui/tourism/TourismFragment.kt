package com.orellana360.app.ui.tourism

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.chip.Chip
import com.orellana360.app.R
import com.orellana360.app.databinding.FragmentTourismBinding
import com.orellana360.app.util.collectWhenStarted

class TourismFragment : Fragment() {

    private var _binding: FragmentTourismBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TourismViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTourismBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = TourismAdapter { attraction ->
            val bundle = Bundle().apply {
                putInt("attractionId", attraction.id)
            }
            findNavController().navigate(R.id.action_tourism_to_detail, bundle)
        }
        binding.rvAttractions.adapter = adapter
        collectWhenStarted(viewModel.attractions) { adapter.submitList(it) }

        setupSearch()
        setupFilters()
    }

    private fun setupSearch() {
        binding.searchEdit.doAfterTextChanged { viewModel.setQuery(it?.toString().orEmpty()) }
        binding.searchEdit.setOnEditorActionListener { _, actionId, _ ->
            actionId == EditorInfo.IME_ACTION_SEARCH
        }
    }

    private fun setupFilters() {
        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                val chip = binding.root.findViewById<Chip>(checkedIds[0])
                viewModel.setCategory(chip.text.toString())
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

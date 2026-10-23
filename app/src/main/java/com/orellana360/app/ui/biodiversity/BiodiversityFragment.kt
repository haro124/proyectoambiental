package com.orellana360.app.ui.biodiversity

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.orellana360.app.R
import com.orellana360.app.databinding.FragmentBiodiversityBinding
import com.orellana360.app.util.collectWhenStarted

class BiodiversityFragment : Fragment() {

    private var _binding: FragmentBiodiversityBinding? = null
    private val binding get() = _binding!!
    private val viewModel: BiodiversityViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBiodiversityBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = BiodiversityAdapter { species ->
            val bundle = Bundle().apply { putInt("speciesId", species.id) }
            findNavController().navigate(R.id.action_biodiversity_to_species, bundle)
        }
        binding.rvSpecies.adapter = adapter
        collectWhenStarted(viewModel.species) { adapter.submitList(it) }

        binding.searchEdit.doAfterTextChanged { viewModel.setQuery(it?.toString().orEmpty()) }
        binding.searchEdit.setOnEditorActionListener { _, actionId, _ ->
            actionId == EditorInfo.IME_ACTION_SEARCH
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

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
import com.orellana360.app.model.Category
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
        binding.chipGroupFilter.setOnCheckedStateChangeListener { group, checkedIds ->
            val chip = checkedIds.firstOrNull()?.let { group.findViewById<Chip>(it) }
            viewModel.setCategory(chip?.tag as? Category)
        }
        collectWhenStarted(viewModel.categories) { showCategoryChips(it) }
    }

    /** Chip "Todos" + uno por categoría con sitios; el filtro va por el enum, no por el texto. */
    private fun showCategoryChips(categories: List<Category>) {
        val group = binding.chipGroupFilter
        if (group.childCount == categories.size + 1) return

        group.removeAllViews()
        val selected = viewModel.category.value
        (listOf<Category?>(null) + categories).forEach { category ->
            val chip = layoutInflater.inflate(R.layout.item_filter_chip, group, false) as Chip
            chip.id = View.generateViewId()
            chip.tag = category
            chip.text = getString(category?.labelRes ?: R.string.filter_all)
            group.addView(chip)
            if (category == selected) group.check(chip.id)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

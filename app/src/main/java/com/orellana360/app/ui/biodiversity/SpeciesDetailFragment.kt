package com.orellana360.app.ui.biodiversity

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.orellana360.app.R
import com.orellana360.app.databinding.FragmentSpeciesDetailBinding
import com.orellana360.app.ui.tourism.TourismAdapter
import com.orellana360.app.util.collectWhenStarted

/** Ficha de una especie; enlaza con los sitios turísticos donde se ha registrado. */
class SpeciesDetailFragment : Fragment() {

    private var _binding: FragmentSpeciesDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SpeciesDetailViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSpeciesDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        val sitesAdapter = TourismAdapter { attraction ->
            val bundle = Bundle().apply { putInt("attractionId", attraction.id) }
            findNavController().navigate(R.id.action_species_to_detail, bundle)
        }
        binding.rvSpeciesSites.adapter = sitesAdapter

        collectWhenStarted(viewModel.state) { state ->
            if (state.notFound) {
                Toast.makeText(requireContext(), R.string.species_not_found, Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
                return@collectWhenStarted
            }
            val species = state.species ?: return@collectWhenStarted

            binding.toolbar.title = species.name
            binding.ivSpeciesIcon.setImageResource(species.iconRes())
            binding.tvSpeciesName.text = species.name
            binding.tvSpeciesScientific.text = species.scientificName
            binding.tvSpeciesFacts.text = getString(
                R.string.species_facts, species.status, species.habitat, species.altitude, species.sightings
            )
            binding.tvSpeciesDescription.text = species.description

            sitesAdapter.submitList(state.sites)
            binding.tvSpeciesSitesEmpty.visibility =
                if (state.sites.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

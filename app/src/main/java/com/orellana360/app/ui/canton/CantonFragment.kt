package com.orellana360.app.ui.canton

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.orellana360.app.R
import com.orellana360.app.databinding.FragmentCantonBinding
import com.orellana360.app.ui.tourism.TourismAdapter
import com.orellana360.app.util.collectWhenStarted

/** Pantalla de un cantón: sus sitios turísticos y sus comunidades. Recibe `cantonId` desde el menú principal. */
class CantonFragment : Fragment() {

    private var _binding: FragmentCantonBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CantonViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCantonBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnCantonBack.setOnClickListener {
            findNavController().navigateUp()
        }

        val canton = viewModel.canton ?: return
        binding.ivCantonHeader.setImageResource(canton.imageRes)
        binding.ivCantonHeaderIcon.setImageResource(canton.iconRes)
        binding.tvCantonTitle.setText(canton.nameRes)

        val attractionsAdapter = TourismAdapter { attraction ->
            val bundle = Bundle().apply { putInt("attractionId", attraction.id) }
            findNavController().navigate(R.id.action_canton_to_detail, bundle)
        }
        val communitiesAdapter = CommunityAdapter()
        binding.rvCantonAttractions.adapter = attractionsAdapter
        binding.rvCantonCommunities.adapter = communitiesAdapter

        collectWhenStarted(viewModel.state) { state ->
            if (state.loading) return@collectWhenStarted
            attractionsAdapter.submitList(state.attractions)
            communitiesAdapter.submitList(state.communities)
            binding.tvCantonAttractionsEmpty.visibility =
                if (state.attractions.isEmpty()) View.VISIBLE else View.GONE
            binding.tvCantonCommunitiesEmpty.visibility =
                if (state.communities.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

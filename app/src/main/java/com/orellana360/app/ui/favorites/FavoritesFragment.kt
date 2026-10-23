package com.orellana360.app.ui.favorites

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.orellana360.app.R
import com.orellana360.app.databinding.FragmentFavoritesBinding
import com.orellana360.app.ui.tourism.TourismAdapter
import com.orellana360.app.util.collectWhenStarted

class FavoritesFragment : Fragment() {

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!
    private val viewModel: FavoritesViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        val adapter = TourismAdapter { attraction ->
            val bundle = Bundle().apply { putInt("attractionId", attraction.id) }
            findNavController().navigate(R.id.action_favorites_to_detail, bundle)
        }
        binding.rvFavorites.adapter = adapter

        collectWhenStarted(viewModel.favorites) { favorites ->
            if (favorites == null) return@collectWhenStarted
            adapter.submitList(favorites)
            binding.rvFavorites.visibility = if (favorites.isEmpty()) View.GONE else View.VISIBLE
            binding.tvFavoritesEmpty.visibility = if (favorites.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

package com.orellana360.app.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.orellana360.app.R
import com.orellana360.app.databinding.FragmentProfileBinding
import com.orellana360.app.databinding.ItemProfileReviewBinding
import com.orellana360.app.util.collectWhenStarted

/** Pestaña Perfil: favoritos, evaluaciones propias y ajustes básicos (todo guardado en el teléfono). */
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProfileViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.cardFavorites.setOnClickListener {
            findNavController().navigate(R.id.action_profile_to_favorites)
        }
        binding.btnClearData.setOnClickListener { confirmClearData() }
        binding.tvAppVersion.text = getString(R.string.profile_version, appVersion())

        collectWhenStarted(viewModel.state) { render(it) }
    }

    override fun onStart() {
        super.onStart()
        viewModel.refresh()
    }

    private fun render(state: ProfileViewModel.UiState) {
        binding.tvFavoritesCount.text = resources.getQuantityString(
            R.plurals.profile_favorites_count, state.favoritesCount, state.favoritesCount
        )

        binding.tvReviewsSummary.text = if (state.ratedSites.isEmpty()) {
            getString(R.string.profile_reviews_empty)
        } else {
            resources.getQuantityString(
                R.plurals.profile_reviews_count, state.reviewsCount, state.reviewsCount, state.ratedSites.size
            )
        }

        binding.layoutReviews.removeAllViews()
        state.ratedSites.forEach { site ->
            val row = ItemProfileReviewBinding.inflate(layoutInflater, binding.layoutReviews, false)
            row.tvReviewSite.text = site.attraction.name
            row.tvReviewScore.text = getString(R.string.profile_review_score, site.average, site.count)
            row.root.setOnClickListener {
                val bundle = Bundle().apply { putInt("attractionId", site.attraction.id) }
                findNavController().navigate(R.id.action_profile_to_detail, bundle)
            }
            binding.layoutReviews.addView(row.root)
        }
    }

    private fun confirmClearData() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.profile_clear_data)
            .setMessage(R.string.profile_clear_data_confirm)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.profile_clear_data_ok) { _, _ -> viewModel.clearSavedData() }
            .show()
    }

    private fun appVersion(): String {
        val context = requireContext()
        return context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: ""
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

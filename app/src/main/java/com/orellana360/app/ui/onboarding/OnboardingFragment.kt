package com.orellana360.app.ui.onboarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.orellana360.app.R
import com.orellana360.app.databinding.FragmentOnboardingBinding
import com.orellana360.app.util.OnboardingPrefs

/** Se muestra solo la primera vez: qué es la app, cómo se usa y qué funciona sin conexión. */
class OnboardingFragment : Fragment() {

    private data class Step(
        @DrawableRes val icon: Int,
        @StringRes val title: Int,
        @StringRes val body: Int
    )

    private val steps = listOf(
        Step(R.drawable.ic_compass, R.string.onboarding_title_1, R.string.onboarding_body_1),
        Step(R.drawable.ic_favorite, R.string.onboarding_title_2, R.string.onboarding_body_2),
        Step(R.drawable.ic_map, R.string.onboarding_title_3, R.string.onboarding_body_3)
    )

    private var _binding: FragmentOnboardingBinding? = null
    private val binding get() = _binding!!
    private var current = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOnboardingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        current = savedInstanceState?.getInt(KEY_STEP) ?: 0

        binding.btnSkip.setOnClickListener { finish() }
        binding.btnNext.setOnClickListener {
            if (current < steps.lastIndex) {
                current++
                showStep()
            } else {
                finish()
            }
        }
        // "Atrás" vuelve al paso anterior; en el primero cuenta como "Saltar".
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner) {
            if (current > 0) {
                current--
                showStep()
            } else {
                finish()
            }
        }
        showStep()
    }

    private fun showStep() {
        val step = steps[current]
        binding.ivOnboardingIcon.setImageResource(step.icon)
        binding.tvOnboardingTitle.setText(step.title)
        binding.tvOnboardingBody.setText(step.body)
        binding.tvOnboardingStep.text = getString(R.string.onboarding_step, current + 1, steps.size)
        binding.btnNext.setText(
            if (current == steps.lastIndex) R.string.onboarding_start else R.string.onboarding_next
        )
    }

    private fun finish() {
        OnboardingPrefs.markDone(requireContext())
        findNavController().popBackStack()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_STEP, current)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private companion object {
        const val KEY_STEP = "step"
    }
}

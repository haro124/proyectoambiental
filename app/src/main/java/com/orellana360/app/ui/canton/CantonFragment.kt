package com.orellana360.app.ui.canton

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.orellana360.app.data.Cantons
import com.orellana360.app.databinding.FragmentCantonBinding

/** Pantalla placeholder de un cantón; recibe `cantonId` desde el menú principal o el menú lateral. */
class CantonFragment : Fragment() {

    private var _binding: FragmentCantonBinding? = null
    private val binding get() = _binding!!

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

        val canton = Cantons.byId(arguments?.getString("cantonId")) ?: return
        binding.ivCantonHeader.setImageResource(canton.imageRes)
        binding.ivCantonHeaderIcon.setImageResource(canton.iconRes)
        binding.tvCantonTitle.setText(canton.nameRes)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

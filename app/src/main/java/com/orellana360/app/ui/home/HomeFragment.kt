package com.orellana360.app.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.findNavController
import com.orellana360.app.MainActivity
import com.orellana360.app.R
import com.orellana360.app.data.Cantons
import com.orellana360.app.databinding.FragmentHomeBinding
import com.orellana360.app.databinding.ItemHomeCantonBinding
import com.orellana360.app.model.Canton

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnMenu.setOnClickListener {
            (activity as? MainActivity)?.openDrawer()
        }

        binding.btnSearch.setOnClickListener {
            it.findNavController().navigate(R.id.action_home_to_tourism)
        }

        val cards = listOf(
            binding.cardCanton1,
            binding.cardCanton2,
            binding.cardCanton3,
            binding.cardCanton4
        )
        cards.zip(Cantons.all).forEach { (card, canton) -> bindCanton(card, canton) }
    }

    private fun bindCanton(card: ItemHomeCantonBinding, canton: Canton) {
        val name = getString(canton.nameRes)
        card.ivCantonPhoto.setImageResource(canton.imageRes)
        card.ivCantonIcon.setImageResource(canton.iconRes)
        card.tvCantonName.text = name
        card.root.contentDescription = name
        card.root.setOnClickListener {
            val bundle = Bundle().apply {
                putString("cantonId", canton.id)
            }
            it.findNavController().navigate(R.id.action_global_canton, bundle)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

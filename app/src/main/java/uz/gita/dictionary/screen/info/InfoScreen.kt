package uz.gita.dictionary.screen.info

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import by.kirich1409.viewbindingdelegate.viewBinding
import uz.gita.dictionary.R
import uz.gita.dictionary.databinding.ScreenInfoBinding
import uz.gita.dictionary.extentions.openFragment
import uz.gita.dictionary.screen.favorite.FavoriteScreen
import uz.gita.dictionary.screen.home.HomeScreen

class InfoScreen : Fragment(R.layout.screen_info) {

    private val binding by viewBinding(ScreenInfoBinding::bind)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {


        val states = arrayOf(
            intArrayOf(android.R.attr.state_checked),
            intArrayOf(-android.R.attr.state_checked)
        )
        val colors = intArrayOf(
            Color.parseColor("#51D798"),
            Color.GRAY
        )
        val colorStateList = ColorStateList(states, colors)
        binding.bottomNavigationView.itemIconTintList = colorStateList

        binding.bottomNavigationView.selectedItemId = R.id.menu_info
        binding.bottomNavigationView.setOnItemSelectedListener { menu ->
            when (menu.itemId) {
                R.id.menu_home -> {
                    requireActivity().openFragment(HomeScreen())
                }

                R.id.menu_favourite -> {
                    requireActivity().openFragment(FavoriteScreen())
                }
            }
            return@setOnItemSelectedListener true
        }


        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    requireActivity().openFragment(HomeScreen())
                }
            })
    }
}
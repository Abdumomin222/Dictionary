package uz.gita.dictionary.screen.favorite

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import by.kirich1409.viewbindingdelegate.viewBinding
import uz.gita.dictionary.R
import uz.gita.dictionary.adapter.DictionaryAdapter
import uz.gita.dictionary.adapter.DictionaryAdapter2
import uz.gita.dictionary.app.MyApp
import uz.gita.dictionary.data.room.WordDataBase
import uz.gita.dictionary.databinding.ScreenFavouriteBinding
import uz.gita.dictionary.extentions.openFragment
import uz.gita.dictionary.screen.defination.DefinitionScreen
import uz.gita.dictionary.screen.home.HomeScreen
import uz.gita.dictionary.screen.info.InfoScreen
import java.util.Locale

class FavoriteScreen : Fragment(R.layout.screen_favourite) {
    private val binding by viewBinding(ScreenFavouriteBinding::bind)
    private val adapter = DictionaryAdapter2()
    private val dao = WordDataBase.getInstance().wordDao()
    private fun getAllFavouriteWords() = dao.getAllFavouriteWords()
    private lateinit var tts:TextToSpeech


    @SuppressLint("NotifyDataSetChanged")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.rvFavourite.adapter = adapter
        binding.rvFavourite.layoutManager = LinearLayoutManager(requireContext())

        adapter.submitCursor(getAllFavouriteWords())

        adapter.setUpdateListener1 {
            dao.updateWord(it)
            adapter.submitCursor(dao.getAllFavouriteWords())
            adapter.notifyDataSetChanged()

            if (adapter.itemCount == 0) {
                binding.placeHolder.visibility = View.VISIBLE
            } else {
                binding.placeHolder.visibility = View.GONE
            }
        }




        val states = arrayOf(
            intArrayOf(android.R.attr.state_checked),
            intArrayOf(-android.R.attr.state_checked)
        )
        val colors = intArrayOf(
            Color.parseColor("#51D798"),
            Color.GRAY
        )
        val colorStateList = ColorStateList(states, colors)
//        binding.bottomNavigationView.itemIconTintList = colorStateList

        binding.bottomNavigationView.selectedItemId = R.id.menu_favourite
        binding.bottomNavigationView.setOnItemSelectedListener { menu ->
            when (menu.itemId) {
                R.id.menu_home -> {
                    requireActivity().openFragment(HomeScreen())
                }

                R.id.menu_info -> {
                    requireActivity().openFragment(InfoScreen())
                }
            }
            return@setOnItemSelectedListener true
        }
        binding.bottomNavigationView.itemIconTintList = colorStateList


        adapter.setOnListener { wordEntity ->
            val fragment = DefinitionScreen()
            val bundle = Bundle()
            bundle.putString("english", "${wordEntity.english}")
            bundle.putString("uzbek", "${wordEntity.uzbek}")
            bundle.putString("type", "${wordEntity.type}")
            bundle.putString("transcript", "${wordEntity.transcript}")
            bundle.putString("countable", "${wordEntity.countable}")
            fragment.arguments = bundle
            requireActivity().openFragment(fragment)
        }

        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    requireActivity().openFragment(HomeScreen())
                }
            })


        tts = TextToSpeech(requireContext()) {
            if (it == TextToSpeech.SUCCESS) {
                tts.language = Locale.ENGLISH
            }
        }
        speakItem()
    }

    private fun speakItem(){
        adapter.setOnSpeakListener() { eng, uz ->
            val isEng = MyApp.preferences.getBoolean("isEng", false)
            val textToSay = if (isEng) eng else uz
            tts.language = if (isEng) Locale.ENGLISH else Locale("uz")
            tts.speak(textToSay, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        tts.stop()
        tts.shutdown()
    }

    override fun onResume() {
        super.onResume()
        if (adapter.itemCount == 0) {
            binding.placeHolder.visibility = View.VISIBLE
        } else {
            binding.placeHolder.visibility = View.GONE
        }
    }
}
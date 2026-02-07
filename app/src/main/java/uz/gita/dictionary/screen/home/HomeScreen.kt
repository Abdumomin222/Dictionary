package uz.gita.dictionary.screen.home

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.res.ColorStateList
import android.database.Cursor
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.View
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModel
import androidx.recyclerview.widget.LinearLayoutManager
import by.kirich1409.viewbindingdelegate.viewBinding
import uz.gita.dictionary.R
import uz.gita.dictionary.adapter.DictionaryAdapter
import uz.gita.dictionary.app.MyApp
import uz.gita.dictionary.data.model.WordEntity
import uz.gita.dictionary.databinding.ScreenDictionaryBinding
import uz.gita.dictionary.extentions.openFragment
import uz.gita.dictionary.extentions.openScreenSaveStack
import uz.gita.dictionary.screen.defination.DefinitionScreen
import uz.gita.dictionary.screen.favorite.FavoriteScreen
import uz.gita.dictionary.screen.info.InfoScreen
import java.util.Locale


class HomeScreen : Fragment(R.layout.screen_dictionary), HomeContract.View {
    private val binding by viewBinding(ScreenDictionaryBinding::bind)
    private lateinit var presenter: HomeContract.Presenter
    private val adapter = DictionaryAdapter()
    private val handler = Handler()
    private var runnable = Runnable {}
    val preferences = MyApp.preferences
    private val dictionaryModel : DictionaryModel by activityViewModels()
    private lateinit var tts:TextToSpeech
    private lateinit var manager : LinearLayoutManager



    private val REQ_CODE_SPEECH_INPUT = 100

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        manager = LinearLayoutManager(MyApp.context)

        binding.rvDictionary.layoutManager = manager
        binding.rvDictionary.adapter = adapter


        binding.svSearch.setQuery(dictionaryModel.searchQuery,false)


        // TTS

        tts = TextToSpeech(requireContext()) {
            if (it == TextToSpeech.SUCCESS) {
                tts.language = Locale.ENGLISH
            }
        }
        speakItem()


        presenter = HomePresenter(this)

        binding.btnLan.setOnClickListener {
            presenter.clickLanguage()
        }


        searchView()

        val states = arrayOf(
            intArrayOf(android.R.attr.state_checked),
            intArrayOf(-android.R.attr.state_checked)
        )
        val colors = intArrayOf(
            Color.parseColor("#51D798"),
            Color.GRAY
        )
        val colorStateList = ColorStateList(states, colors)
        binding.bottomNavigationView2.itemIconTintList = colorStateList

        binding.bottomNavigationView2.selectedItemId = R.id.menu_home
        binding.bottomNavigationView2.setOnItemSelectedListener { menu ->
            when (menu.itemId) {
                R.id.menu_favourite -> {
                    presenter.clickFavouriteScreen()
                }

                R.id.menu_info -> {
                    presenter.clickInfoScreen()
                }
            }
            return@setOnItemSelectedListener true
        }

        adapter.setOnListener {
            presenter.clickWord(it)
        }
        adapter.setUpdateListener1 {
            presenter.updateWord(it)
        }

        binding.ibMic.setOnClickListener {
            SpeechInput()
        }
    }

    fun SpeechInput() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-Us")

        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Say something!")

        try {
            startActivityForResult(intent, REQ_CODE_SPEECH_INPUT)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(requireContext(), "Sorry! Your device doesn\\'t support speech input", Toast.LENGTH_SHORT).show()
        }

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQ_CODE_SPEECH_INPUT) {
            if (resultCode == Activity.RESULT_OK && data != null) {
                val message = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                binding.svSearch.setQuery(message?.get(0) ?: "", true)
                presenter.searchQuery(message.toString())
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    override fun updateLanguage(bool: Boolean) {
        if (bool) {
            binding.btnLan.text = "ENG"
            binding.btnLan.background = ContextCompat.getDrawable(requireContext(), R.drawable.englishimg)
            adapter.updateLang(true)
            preferences.edit().putBoolean("isEng",true).apply()

        } else {
            binding.btnLan.text = "UZB"
            binding.btnLan.background = ContextCompat.getDrawable(requireContext(), R.drawable.uzbekistan)
            adapter.updateLang(false)
            preferences.edit().putBoolean("isEng",false).apply()
        }
        binding.btnLan.backgroundTintList = null
    }

    @SuppressLint("NotifyDataSetChanged")
    override fun updateList(cursor: Cursor) {
        val pos = manager.findFirstVisibleItemPosition()  // scroll pozitsiyani saqlash

        adapter.submitCursor(cursor)
        adapter.notifyDataSetChanged()

        manager.scrollToPosition(pos)

        if (cursor.count == 0) {
            binding.rvDictionary.visibility = View.GONE
            binding.placeSearch.visibility = View.VISIBLE
        } else {
            binding.rvDictionary.visibility = View.VISIBLE
            binding.placeSearch.visibility = View.GONE
        }

    }

    override fun openWordScreen(wordEntity: WordEntity) {
        val fragment = DefinitionScreen()
        val bundle = Bundle()
        bundle.putString("english", "${wordEntity.english}")
        bundle.putString("uzbek", "${wordEntity.uzbek}")
        bundle.putString("type", "${wordEntity.type}")
        bundle.putString("transcript", "${wordEntity.transcript}")
        bundle.putString("countable", "${wordEntity.countable}")
        fragment.arguments = bundle
        requireActivity().openFragment(fragment)   }

    override fun openFavouriteScreen() {
        openScreenSaveStack(FavoriteScreen())
    }

    override fun openInfoScreen() {
        openScreenSaveStack(InfoScreen())

    }

    private fun searchView(){
        binding.svSearch.setOnQueryTextListener(object : SearchView.OnQueryTextListener {

            override fun onQueryTextSubmit(query: String?): Boolean {
//                presenter.searchQuery(query = query ?: "")
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                dictionaryModel.saveQueyr(newText)
                handler.removeCallbacks(runnable)

                runnable = Runnable {
                    adapter.setSpanText(binding.svSearch.query.toString() ?: "")
                    presenter.searchQuery(query = binding.svSearch.query.toString() ?: "")

                }
                handler.postDelayed(runnable, 1000)
                return true
            }
        })

    }


    private fun speakItem(){
        adapter.setOnSpeakListener() { eng, uz ->
            val isEng = MyApp.preferences.getBoolean("isEng", false)
            val textToSay = if (isEng) eng else uz

            tts.language = if (isEng) Locale.ENGLISH else Locale("uz")
            tts.speak(textToSay, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    override fun onStop() {
        super.onStop()
        val pos = manager.findFirstVisibleItemPosition()
        dictionaryModel.save(pos)

    }

    override fun onResume() {
        super.onResume()
        val query = binding.svSearch.query.toString()
        if (query.isNotEmpty()) {
            adapter.setSpanText(query)
            presenter.searchQuery(query)
        }
    }

    override fun onStart() {
        super.onStart()
        manager.scrollToPosition(dictionaryModel.pos)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        tts.stop()
        tts.shutdown()
    }

}
class DictionaryModel : ViewModel(){
    var pos = 0

    fun save(position:Int){
        pos = position
    }

    var searchQuery = ""
    fun saveQueyr(str: String?) {
        if (str != null) {
            searchQuery = str
        }
    }

}
package uz.gita.dictionary.screen.defination

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import by.kirich1409.viewbindingdelegate.viewBinding
import uz.gita.dictionary.R
import uz.gita.dictionary.databinding.ScreenWordBinding
import uz.gita.dictionary.extentions.popBackStack
import java.util.Locale

class DefinitionScreen: Fragment(R.layout.screen_word), TextToSpeech.OnInitListener {
    private val binding by viewBinding(ScreenWordBinding::bind)

    private var tts: TextToSpeech? = null
    private var word = ""

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        tts = TextToSpeech(requireContext(), this)
        word = requireArguments().getString("english")!!

        binding.tvWord.text =  requireArguments().getString("english")
        binding.tvWordEnglish.text = requireArguments().getString("english")
        binding.tvWordUzbek.text = requireArguments().getString("uzbek")
        binding.tvWordType.text = requireArguments().getString("type")
        binding.tvWordTranscript.text = requireArguments().getString("transcript")
        binding.tvWordCountable.text = requireArguments().getString("countable")

        binding.ibSpeak.setOnClickListener { speakOut() }

        binding.ibBack.setOnClickListener {
            requireActivity().popBackStack()
        }
    }


    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts!!.setLanguage(Locale.US)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Toast.makeText(requireContext(), "The Language not supported!", Toast.LENGTH_SHORT).show()
            } else {
                binding.ibSpeak.isEnabled = true
            }
        }
    }

    private fun speakOut() {
        tts!!.speak(word, TextToSpeech.QUEUE_FLUSH, null,"")
    }

    override fun onDestroy() {
        if (tts != null) {
            tts!!.stop()
            tts!!.shutdown()
        }
        super.onDestroy()
    }
}
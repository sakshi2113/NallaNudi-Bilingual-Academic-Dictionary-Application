package com.nudi.nallanudi.ui

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.nudi.nallanudi.data.Word
import com.nudi.nallanudi.databinding.ActivityDetailBinding
import com.nudi.nallanudi.viewmodel.WordViewModel
import java.util.Locale

class DetailActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var binding: ActivityDetailBinding
    private val viewModel: WordViewModel by viewModels()
    private var tts: TextToSpeech? = null
    private var currentWord: Word? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize TTS lazily
        tts = TextToSpeech(applicationContext, this)

        // Get word data from intent
        val englishTerm = intent.getStringExtra("english") ?: ""
        val kannadaTerm = intent.getStringExtra("kannada") ?: ""
        val explanation = intent.getStringExtra("explanation") ?: ""
        val example = intent.getStringExtra("example") ?: ""
        val subject = intent.getStringExtra("subject") ?: ""
        val isBookmarked = intent.getBooleanExtra("isBookmarked", false)
        val wordId = intent.getIntExtra("wordId", 0)

        currentWord = Word(
            id = wordId,
            englishTerm = englishTerm,
            kannadaTerm = kannadaTerm,
            explanation = explanation,
            example = example,
            subject = subject,
            isBookmarked = isBookmarked
        )

        // Populate UI
        binding.tvDetailEnglish.text = englishTerm
        binding.tvDetailKannada.text = kannadaTerm
        binding.tvDetailSubject.text = subject
        binding.tvDetailExplanation.text = explanation
        binding.tvDetailExample.text = example

        updateBookmarkIcon(isBookmarked)

        binding.btnBack.setOnClickListener { finish() }

        binding.btnSpeak.setOnClickListener {
            speakWord(englishTerm)
        }

        binding.btnBookmark.setOnClickListener {
            currentWord?.let { word ->
                val updatedWord = word.copy(isBookmarked = !word.isBookmarked)
                currentWord = updatedWord
                updateBookmarkIcon(updatedWord.isBookmarked)
                
                val msg = if (updatedWord.isBookmarked) "Added to My List ★" else "Removed from My List"
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                
                // Optimized: updateBookmark is main-safe
                viewModel.updateBookmark(updatedWord)
            }
        }
    }

    private fun updateBookmarkIcon(isBookmarked: Boolean) {
        binding.btnBookmark.setImageResource(
            if (isBookmarked)
                android.R.drawable.btn_star_big_on
            else
                android.R.drawable.btn_star_big_off
        )
    }

    private fun speakWord(word: String) {
        tts?.speak(word, TextToSpeech.QUEUE_FLUSH, null, "TTS_ID")
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.US
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        super.onDestroy()
    }
}

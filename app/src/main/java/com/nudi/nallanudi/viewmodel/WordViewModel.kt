package com.nudi.nallanudi.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.nudi.nallanudi.data.Word
import com.nudi.nallanudi.data.WordDatabase
import com.nudi.nallanudi.data.WordRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WordViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: WordRepository

    private val _wordOfTheDay = MutableLiveData<Word?>()
    val wordOfTheDay: LiveData<Word?> = _wordOfTheDay

    private val _searchResults = MutableLiveData<List<Word>>()
    val searchResults: LiveData<List<Word>> = _searchResults

    private val _bookmarkedWords = MutableLiveData<List<Word>>()
    val bookmarkedWords: LiveData<List<Word>> = _bookmarkedWords

    init {
        val dao = WordDatabase.getDatabase(application).wordDao()
        repository = WordRepository(dao)
        seedAndLoad()
    }

    private fun seedAndLoad() {
        viewModelScope.launch {
            repository.seedDatabase()
            loadWordOfTheDay()
        }
    }

    fun loadWordOfTheDay() {
        viewModelScope.launch {
            _wordOfTheDay.postValue(repository.getWordOfTheDay())
        }
    }

    fun searchWords(query: String, subject: String = "All") {
        viewModelScope.launch {
            val results = withContext(Dispatchers.IO) {
                when {
                    query.isEmpty() && subject == "All" -> repository.getAllWords()
                    query.isEmpty() && subject != "All" -> repository.getWordsBySubject(subject)
                    subject == "All" -> repository.searchWords(query)
                    else -> repository.searchWordsBySubject(query, subject)
                }
            }
            _searchResults.postValue(results)
        }
    }

    fun toggleBookmark(word: Word) {
        viewModelScope.launch {
            repository.updateWord(word.copy(isBookmarked = !word.isBookmarked))
            loadBookmarks()
        }
    }

    fun updateBookmark(word: Word) {
        viewModelScope.launch {
            repository.updateWord(word)
            loadBookmarks()
        }
    }

    fun loadBookmarks() {
        viewModelScope.launch {
            _bookmarkedWords.postValue(repository.getBookmarkedWords())
        }
    }
}

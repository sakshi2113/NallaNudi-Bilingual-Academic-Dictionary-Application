package com.nudi.nallanudi.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WordRepository(private val wordDao: WordDao) {

    suspend fun getAllWords(): List<Word> = withContext(Dispatchers.IO) {
        wordDao.getAllWords()
    }

    suspend fun searchWords(query: String): List<Word> = withContext(Dispatchers.IO) {
        wordDao.searchWords(query)
    }

    suspend fun getWordsBySubject(subject: String): List<Word> = withContext(Dispatchers.IO) {
        wordDao.getWordsBySubject(subject)
    }

    suspend fun searchWordsBySubject(query: String, subject: String): List<Word> = withContext(Dispatchers.IO) {
        wordDao.searchWordsBySubject(query, subject)
    }

    suspend fun getWordOfTheDay(): Word? = withContext(Dispatchers.IO) {
        wordDao.getWordOfTheDay()
    }

    suspend fun getBookmarkedWords(): List<Word> = withContext(Dispatchers.IO) {
        wordDao.getBookmarkedWords()
    }

    suspend fun updateWord(word: Word) = withContext(Dispatchers.IO) {
        wordDao.updateWord(word)
    }

    suspend fun seedDatabase() = withContext(Dispatchers.IO) {
        if (wordDao.getWordCount() == 0) {
            wordDao.insertAll(DataSeeder.getWords())
        }
    }
}

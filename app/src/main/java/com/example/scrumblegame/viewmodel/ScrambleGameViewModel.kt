package com.example.scrumblegame.viewmodel

    import androidx.lifecycle.ViewModel
    import kotlinx.coroutines.flow.MutableStateFlow
    import kotlinx.coroutines.flow.StateFlow
    import kotlinx.coroutines.flow.asStateFlow
    import kotlinx.coroutines.flow.update

    data class ScrambleGameState(
        val currentWord: String = "",
        val scrambledWord: String = "",
        val userGuess: String = "",
        val score: Int = 0,
        val wordCount: Int = 0,
        val isGameOver: Boolean = false,
        val isCorrect: Boolean? = null // null = not checked, true = correct, false = wrong
    )

    class ScrambleGameViewModel : ViewModel() {
        private val _uiState = MutableStateFlow(ScrambleGameState())
        val uiState: StateFlow<ScrambleGameState> = _uiState.asStateFlow()

        // Word list for the game
        private val wordList = listOf(
            "android", "kotlin", "compose", "jetpack", "ViewModel",
            "function", "programming", "developer", "application", "interface",
            "database", "network", "design", "pattern", "architecture",
            "testing", "debugging", "refactor", "algorithm", "structure",
            "fragment", "activity", "service", "broadcast", "receiver",
            "layout", "resource", "manifest", "gradle", "library"
        )

        private val usedWords = mutableSetOf<String>()

        init {
            startNewGame()
        }

        private fun pickRandomWord(): String {
            val availableWords = wordList.filter { it !in usedWords }
            return if (availableWords.isEmpty()) {
                usedWords.clear()
                wordList.random()
            } else {
                availableWords.random()
            }
        }

        private fun scrambleWord(word: String): String {
            val charArray = word.toCharArray()
            var scrambled = charArray.toList().shuffled().joinToString("")

            // Ensure the scrambled word is different from the original
            var attempts = 0
            while (scrambled.equals(word, ignoreCase = true) && attempts < 10) {
                scrambled = charArray.toList().shuffled().joinToString("")
                attempts++
            }

            return scrambled
        }

        fun startNewGame() {
            usedWords.clear()
            _uiState.value = ScrambleGameState()
            nextWord()
        }

        private fun nextWord() {
            val word = pickRandomWord()
            usedWords.add(word)

            _uiState.update { currentState ->
                currentState.copy(
                    currentWord = word,
                    scrambledWord = scrambleWord(word),
                    userGuess = "",
                    isCorrect = null,
                    wordCount = currentState.wordCount + 1
                )
            }
        }

        fun updateUserGuess(guess: String) {
            _uiState.update { it.copy(userGuess = guess, isCorrect = null) }
        }

        fun checkGuess() {
            val currentState = _uiState.value
            val isCorrect = currentState.userGuess.equals(
                currentState.currentWord,
                ignoreCase = true
            )

            if (isCorrect) {
                val newScore = currentState.score + calculatePoints(currentState.currentWord)
                _uiState.update {
                    it.copy(
                        score = newScore,
                        isCorrect = true
                    )
                }
            } else {
                _uiState.update { it.copy(isCorrect = false) }
            }
        }

        private fun calculatePoints(word: String): Int {
            // Points based on word length
            return when {
                word.length <= 4 -> 5
                word.length <= 6 -> 10
                word.length <= 8 -> 15
                else -> 20
            }
        }

        fun skipWord() {
            if (_uiState.value.wordCount < 10) {
                nextWord()
            } else {
                _uiState.update { it.copy(isGameOver = true) }
            }
        }

        fun continueGame() {
            if (_uiState.value.wordCount < 10) {
                nextWord()
            } else {
                _uiState.update { it.copy(isGameOver = true) }
            }
        }
    }

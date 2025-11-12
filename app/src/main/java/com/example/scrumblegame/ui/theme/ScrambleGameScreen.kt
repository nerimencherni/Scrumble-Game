package com.example.scrumblegame.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.scrumblegame.viewmodel.ScrambleGameState
import com.example.scrumblegame.viewmodel.ScrambleGameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScrambleGameScreen(
    viewModel: ScrambleGameViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scramble Word Game") }
            )
        }
    ) { paddingValues ->
        if (uiState.isGameOver) {
            GameOverScreen(
                score = uiState.score,
                onPlayAgain = { viewModel.startNewGame() },
                modifier = Modifier.padding(paddingValues)
            )
        } else {
            GameContent(
                uiState = uiState,
                onGuessChange = { viewModel.updateUserGuess(it) },
                onSubmit = { viewModel.checkGuess() },
                onSkip = { viewModel.skipWord() },
                onContinue = { viewModel.continueGame() },
                modifier = Modifier.padding(paddingValues)
            )
        }
    }
}

@Composable
fun GameContent(
    uiState: ScrambleGameState,
    onGuessChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onSkip: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        // Score and Word Count
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ScoreCard(label = "Score", value = uiState.score.toString())
            ScoreCard(label = "Word", value = "${uiState.wordCount}/10")
        }

        // Scrambled Word Display
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = uiState.scrambledWord,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp
                )
            }
        }

        // Instructions
        Text(
            text = "Unscramble the word above",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Input Field
        OutlinedTextField(
            value = uiState.userGuess,
            onValueChange = onGuessChange,
            label = { Text("Your Answer") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = uiState.isCorrect == false,
            supportingText = {
                when (uiState.isCorrect) {
                    true -> Text("Correct! 🎉", color = MaterialTheme.colorScheme.primary)
                    false -> Text("Try again!", color = MaterialTheme.colorScheme.error)
                    null -> null
                }
            }
        )

        // Buttons
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.isCorrect == true) {
                Button(
                    onClick = onContinue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text("Continue", fontSize = 18.sp)
                }
            } else {
                Button(
                    onClick = onSubmit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = uiState.userGuess.isNotBlank()
                ) {
                    Text("Submit", fontSize = 18.sp)
                }

                OutlinedButton(
                    onClick = onSkip,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text("Skip", fontSize = 18.sp)
                }
            }
        }

        // Hint
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Text(
                text = "Hint: ${uiState.currentWord.length} letters",
                modifier = Modifier.padding(12.dp),
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ScoreCard(label: String, value: String) {
    Card(
        modifier = Modifier
            .width(140.dp)
            .height(80.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = value,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun GameOverScreen(
    score: Int,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Game Over!",
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Final Score",
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = score.toString(),
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onPlayAgain,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Play Again", fontSize = 18.sp)
        }
    }
}
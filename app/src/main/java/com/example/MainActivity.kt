package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.data.local.LocalInkDreamsRepository
import com.example.ui.GameViewModel
import com.example.ui.GameWorldScreen
import com.example.ui.ProfileUiState
import com.example.ui.creator.CharacterCreatorScreen
import com.example.ui.theme.InkAndDreamsTheme
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.Terracotta
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InkAndDreamsTheme {
                InkDreamsAppRoot()
            }
        }
    }
}

@Composable
private fun InkDreamsAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember(context) { LocalInkDreamsRepository(context.applicationContext) }

    val activeUserId by repository.observeActiveUserId()
        .collectAsStateWithLifecycle(initialValue = null)
    val savedAccounts by repository.observeSavedAccounts()
        .collectAsStateWithLifecycle(initialValue = emptyList())

    val uid = activeUserId
    if (uid.isNullOrBlank()) {
        AuthScreen(
            repository = repository,
            savedAccounts = savedAccounts,
            onAuthSuccess = { }
        )
    } else {
        val displayName = savedAccounts.firstOrNull { it.userId == uid }?.displayName.orEmpty()
        key(uid) {
            AuthenticatedGameHost(
                repository = repository,
                currentUserId = uid,
                displayName = displayName,
                onSignOut = {
                    scope.launch { repository.signOut() }
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedGameHost(
    repository: LocalInkDreamsRepository,
    currentUserId: String,
    displayName: String,
    onSignOut: () -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                GameViewModel(
                    repository = repository,
                    currentUserId = currentUserId
                )
            }
        }
    )

    val profileState by gameViewModel.profileState.collectAsStateWithLifecycle()
    val isCreating by gameViewModel.isCreatingCharacter.collectAsStateWithLifecycle()
    val creatorError by gameViewModel.creatorError.collectAsStateWithLifecycle()

    when (val state = profileState) {
        is ProfileUiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ParchmentLight),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(
                        color = Terracotta,
                        modifier = Modifier.size(38.dp),
                        strokeWidth = 3.dp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Kadıköy–Moda yükleniyor...",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkNavy
                    )
                }
            }
        }

        is ProfileUiState.NeedsCharacterCreation -> {
            CharacterCreatorScreen(
                currentUserId = currentUserId,
                initialDisplayName = displayName,
                isSaving = isCreating,
                errorText = creatorError,
                onCreateProfile = gameViewModel::createProfile
            )
        }

        is ProfileUiState.Ready -> {
            GameWorldScreen(
                viewModel = gameViewModel,
                profile = state.profile,
                onSignOut = onSignOut
            )
        }

        is ProfileUiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ParchmentLight)
                    .padding(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Kayıt Sorunu",
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkNavy
                    )
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onSignOut,
                        colors = ButtonDefaults.buttonColors(containerColor = Terracotta)
                    ) {
                        Text("Giriş Ekranına Dön")
                    }
                }
            }
        }
    }
}

package com.alerpo.foodcatalog.ui.screens.yesno

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import com.alerpo.foodcatalog.FoodCatalogApplication
import com.alerpo.foodcatalog.ui.components.ErrorContent

/**
 * Экран «Да или Нет?» (бонусный).
 *
 * - поле ввода вопроса (без placeholder) + кнопка «Спросить»;
 * - во время запроса к API — CircularProgressIndicator по центру;
 * - ошибка — ErrorContent с «Повторить»;
 * - успех — GIF + текст ответа. Текст появляется ТОЛЬКО после того,
 *   как GIF реально загрузился (интрига: сначала картинка, потом ответ);
 * - до первого вопроса — подсказка «Задайте вопрос и нажмите «Спросить»».
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YesNoScreen() {
    val viewModel = rememberYesNoViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Да или Нет?") }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.question,
                    onValueChange = viewModel::onQuestionChange,
                    modifier = Modifier.weight(1f),
                    label = { Text("Ваш вопрос") },
                    singleLine = true
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = viewModel::onAsk,
                    enabled = state.canAsk
                ) {
                    Text("Спросить")
                }
            }

            Spacer(Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                val error = state.error
                val answer = state.answer
                val imageUrl = state.imageUrl

                when {
                    state.isLoading -> CircularProgressIndicator()

                    error != null -> ErrorContent(
                        message = error,
                        onRetry = viewModel::onAsk
                    )

                    answer != null && imageUrl != null -> AnswerContent(
                        answer = answer,
                        imageUrl = imageUrl
                    )

                    else -> Text(
                        text = "Задайте вопрос и нажмите «Спросить»",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/**
 * Ответ: GIF + текст.
 *
 * Пока AsyncImage в состоянии Loading/Empty — показываем спиннер
 * поверх области картинки, текст скрыт. Как только Success (или Error —
 * тогда просто без картинки) — показываем текст ответа. Таким образом
 * сначала появляется GIF, и только потом — ответ: интрига сохранена.
 */
@Composable
private fun AnswerContent(
    answer: String,
    imageUrl: String
) {
    var imageState by remember(imageUrl) {
        mutableStateOf<AsyncImagePainter.State>(AsyncImagePainter.State.Empty)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = "Ответ: $answer",
                contentScale = ContentScale.Fit,
                onState = { imageState = it },
                modifier = Modifier.fillMaxSize()
            )
            if (imageState is AsyncImagePainter.State.Loading ||
                imageState is AsyncImagePainter.State.Empty
            ) {
                CircularProgressIndicator()
            }
        }

        if (imageState is AsyncImagePainter.State.Success ||
            imageState is AsyncImagePainter.State.Error
        ) {
            Spacer(Modifier.height(16.dp))
            Text(
                text = answer,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun rememberYesNoViewModel(): YesNoViewModel {
    val app = LocalContext.current.applicationContext as FoodCatalogApplication
    return viewModel(
        key = "yesno",
        factory = viewModelFactory {
            initializer {
                YesNoViewModel(
                    getYesNoAnswerUseCase = app.dependencies.getYesNoAnswerUseCase
                )
            }
        }
    )
}
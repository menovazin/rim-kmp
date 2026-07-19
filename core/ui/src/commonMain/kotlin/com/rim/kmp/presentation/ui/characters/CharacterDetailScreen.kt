package com.rim.kmp.presentation.ui.characters
import com.rim.kmp.presentation.*
import org.jetbrains.compose.resources.stringResource

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.BrokenImage
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.rim.kmp.domain.entity.Character
import com.rim.kmp.presentation.theme.rimColors
import com.rim.kmp.presentation.ui.common.DetailChip
import com.rim.kmp.presentation.ui.common.DetailInfoRow
import com.rim.kmp.presentation.ui.common.DetailSectionTitle

import com.rim.kmp.presentation.util.genderSymbol
import com.rim.kmp.presentation.util.statusColor

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CharacterDetailScreen(
    character: Character,
    onBack: () -> Unit,
) {
    val rimColors = MaterialTheme.rimColors
    var scale by remember { mutableFloatStateOf(1f) }

    Scaffold(
        containerColor = rimColors.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = character.name,
                        textAlign = TextAlign.Center,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.action_back))
                    }
                },
                actions = {
                    // Пустая иконка-заглушка для симметрии с navigationIcon,
                    // чтобы заголовок визуально центрировался.
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = null,
                            tint = Color.Transparent,
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = rimColors.background,
                    titleContentColor = rimColors.textPrimary,
                    navigationIconContentColor = rimColors.textPrimary,
                    actionIconContentColor = rimColors.textPrimary,
                ),
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .graphicsLayer(scaleX = scale, scaleY = scale)
                .pointerInput(Unit) {
                    detectTransformGestures { _, _, zoom, _ ->
                        scale = (scale * zoom).coerceIn(0.5f, 3f)
                    }
                }
                .verticalScroll(rememberScrollState()),
        ) {
            CharacterImage(imageUrl = character.image, characterName = character.name)

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 16.dp)) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(character.statusColor()),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "${character.status} • ${character.species}",
                    style = MaterialTheme.typography.titleMedium,
                    color = rimColors.textPrimary,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                DetailInfoRow(label = stringResource(Res.string.detail_species), value = character.species)
                if (character.type.isNotBlank()) {
                    DetailInfoRow(label = stringResource(Res.string.detail_type), value = character.type)
                }
                DetailInfoRow(
                    label = stringResource(Res.string.detail_gender),
                    value = "${character.gender.genderSymbol()}  ${character.gender}",
                )
                DetailInfoRow(label = stringResource(Res.string.detail_origin), value = character.origin)
                DetailInfoRow(label = stringResource(Res.string.detail_location), value = character.location)

                if (character.episodeIds.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    DetailSectionTitle(title = stringResource(Res.string.section_episodes_count, character.episodeIds.size))
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        character.episodeIds.forEach { id ->
                            DetailChip(label = "E${id.toString().padStart(2, '0')}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CharacterImage(imageUrl: String, characterName: String) {
    val rimColors = MaterialTheme.rimColors
    Box(
        modifier = Modifier
            // Match Flutter/iOS detail body padding (EdgeInsets.all(16) / RimSpacing.xxl):
            // 16dp inset so hero image is not edge-to-edge (DESIGN_SYSTEM H-padding 16dp).
            .fillMaxWidth()
            .padding(start = 16.dp, top = 16.dp, end = 16.dp)
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp)),
    ) {
        SubcomposeAsyncImage(
            model = imageUrl,
            contentDescription = characterName,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            loading = {
                Box(
                    modifier = Modifier.fillMaxSize().background(rimColors.surface),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = rimColors.primary)
                }
            },
            error = {
                Box(
                    modifier = Modifier.fillMaxSize().background(rimColors.surface),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.BrokenImage,
                        contentDescription = null,
                        tint = rimColors.textSecondary,
                    )
                }
            },
        )
    }
}
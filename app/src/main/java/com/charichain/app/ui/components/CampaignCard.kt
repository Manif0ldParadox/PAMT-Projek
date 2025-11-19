package com.charichain.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.charichain.app.core.rupiah
import com.charichain.app.domain.model.Campaign

@Composable
fun CampaignCard(
    item: Campaign,
    onClick: () -> Unit
) {
    val collected: Long = item.collectedAmount ?: 0L
    val goal: Long = (item.goalAmount).coerceAtLeast(1L)
    val progress = (collected.toDouble() / goal.toDouble()).coerceIn(0.0, 1.0)

    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        AsyncImage(
            model = item.imageUrl ?: "https://dummyimage.com/1200x600/EFF2F4/2A2E34&text=No+Image",
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().height(160.dp),
            contentScale = ContentScale.Crop
        )
        Column(Modifier.padding(12.dp)) {
            Text(item.title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress.toFloat() },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Text("${rupiah(collected)} / ${rupiah(goal)}",
                style = MaterialTheme.typography.bodyMedium)
        }
    }
}

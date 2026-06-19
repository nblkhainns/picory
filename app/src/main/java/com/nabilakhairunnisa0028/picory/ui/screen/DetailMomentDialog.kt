package com.nabilakhairunnisa0028.picory.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.nabilakhairunnisa0028.picory.R
import com.nabilakhairunnisa0028.picory.model.Moment
import java.io.File

@Composable
fun DetailMomentDialog(
    moment: Moment,
    onDismissRequest: () -> Unit,
    onDeleteClick: () -> Unit,
    onUpdateClick: (String, String) -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf(moment.title.orEmpty()) }
    var caption by remember { mutableStateOf(moment.caption.orEmpty()) }

    val imageData = remember(moment.image_url) {
        val image = moment.image_url.orEmpty()

        if (image.startsWith("/")) {
            File(image)
        } else {
            image
        }
    }
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {},
        title = {
            if (isEditing) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(text = stringResource(R.string.title)) },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                if (moment.title.isNullOrBlank()) {
                    Text(text = "")
                } else {
                    Text(text = moment.title)
                }
            }
        },
        text = {
            Column {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(imageData)
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)
                )

                if (isEditing) {
                    OutlinedTextField(
                        value = caption,
                        onValueChange = { caption = it },
                        label = { Text(text = stringResource(R.string.caption)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    )
                } else {
                    if (!moment.caption.isNullOrBlank()) {
                        Text(
                            text = moment.caption,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.padding(top = 12.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (isEditing) {
                                onUpdateClick(title, caption)
                            } else {
                                isEditing = true
                            }
                        }
                    ) {
                        Icon(
                            painter = painterResource(
                                if (isEditing) R.drawable.check else R.drawable.edit
                            ),
                            contentDescription = if (isEditing) stringResource(R.string.simpan) else stringResource(R.string.edit)
                        )
                    }

                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(
                            painter = painterResource(R.drawable.delete),
                            contentDescription = stringResource(R.string.delete)
                        )
                    }
                    if (showDeleteDialog) {
                        DeleteDialog(
                            onDismissRequest = {
                                showDeleteDialog = false
                            },
                            onConfirmation = {
                                showDeleteDialog = false
                                onDeleteClick()
                            }
                        )
                    }
                }
            }
        }
    )
}
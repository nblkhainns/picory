package com.nabilakhairunnisa0028.picory.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import coil.compose.AsyncImage
import com.nabilakhairunnisa0028.picory.R
import com.nabilakhairunnisa0028.picory.model.Moment

@Composable
fun DetailMomentDialog(
    moment: Moment,
    onDismissRequest: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {},
        title = {
            Text(text = moment.title.orEmpty())
        },
        text = {
            Column {
                AsyncImage(
                    model = moment.image_url.orEmpty(),
                    contentDescription = null
                )

                if (!moment.caption.isNullOrBlank()) {
                    Text(text = moment.caption)
                }

                Row {
                    IconButton(onClick = onEditClick) {
                        Icon(
                            painter = painterResource(R.drawable.edit),
                            contentDescription = stringResource(R.string.edit)
                        )
                    }

                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            painter = painterResource(R.drawable.delete),
                            contentDescription = stringResource(R.string.delete)
                        )
                    }
                }
            }
        }
    )
}
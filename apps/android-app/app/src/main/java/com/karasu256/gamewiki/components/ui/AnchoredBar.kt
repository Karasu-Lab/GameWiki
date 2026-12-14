package com.karasu256.gamewiki.components.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.karasu256.gamewiki.R

@Composable
fun AnchoredBar(
    hiddenFraction: () -> Float,
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onTitleChange: ((String) -> Unit)? = null,
    color: Color = Color(0xFF56A200),
    contentColor: Color = Color.White,
    backButtonColor: Color = Color(0xFF483A18),
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .graphicsLayer { translationX = -hiddenFraction() * size.width }
            .background(color)
            .hitArea()
            .padding(start = 8.dp, end = 16.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(
            onClick = onBack,
            colors = ButtonDefaults.textButtonColors(
                containerColor = backButtonColor,
                contentColor = contentColor,
            ),
        ) {
            Text(text = stringResource(R.string.back))
        }
        Spacer(modifier = Modifier.width(8.dp))
        if (onTitleChange == null) {
            Text(
                text = title,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
        } else {
            BasicTextField(
                value = title,
                onValueChange = onTitleChange,
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(color = contentColor),
                cursorBrush = SolidColor(contentColor),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

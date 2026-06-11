package com.caiwuguan.ui.common

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caiwuguan.ui.theme.SegmentedControlBackground
import com.caiwuguan.ui.theme.SegmentedControlSelected
import com.caiwuguan.ui.theme.SegmentedControlSelectedText
import com.caiwuguan.ui.theme.SegmentedControlUnselectedText

@Composable
fun SegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(32.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(SegmentedControlBackground)
            .padding(2.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEachIndexed { index, option ->
            val isSelected = selectedIndex == index
            val animatedBackground by animateColorAsState(
                targetValue = if (isSelected) SegmentedControlSelected else SegmentedControlBackground.copy(alpha = 0f),
                animationSpec = spring(stiffness = 400f),
                label = "segment_bg"
            )
            val animatedTextColor by animateColorAsState(
                targetValue = if (isSelected) SegmentedControlSelectedText else SegmentedControlUnselectedText,
                animationSpec = spring(stiffness = 400f),
                label = "segment_text"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(8.dp))
                    .then(
                        if (isSelected) Modifier.shadow(
                            elevation = 1.dp,
                            shape = RoundedCornerShape(8.dp)
                        ) else Modifier
                    )
                    .background(animatedBackground)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { onSelect(index) }
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = animatedTextColor
                )
            }
        }
    }
}

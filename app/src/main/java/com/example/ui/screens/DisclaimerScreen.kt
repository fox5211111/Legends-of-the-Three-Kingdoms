package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

private val DisclaimerBackdrop = Color(0xFF090909)
private val DisclaimerCardBackground = Color(0xFF171717)
private val DisclaimerGold = Color(0xFF8D7450)
private val DisclaimerTitleColor = Color(0xFFF3EFE6)
private val DisclaimerBodyColor = Color(0xFFC8C8C8)
private val DisclaimerSecondaryBorder = Color(0xFF8A8A8A)
private val DisclaimerSecondaryText = Color(0xFFD0D0D0)

@Composable
fun DisclaimerScreen(
    isFirstLaunch: Boolean,
    onConfirm: (Boolean) -> Unit,
    onExit: () -> Unit
) {
    BackHandler {
        onExit()
    }

    var dontRemindChecked by rememberSaveable {
        mutableStateOf(false)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DisclaimerBackdrop)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 14.dp)
            .testTag("disclaimer_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(DisclaimerCardBackground)
                .border(1.dp, DisclaimerGold, RoundedCornerShape(10.dp))
                .padding(horizontal = 28.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(id = R.string.disclaimer_title),
                color = DisclaimerTitleColor,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            HorizontalDivider(
                thickness = 0.8.dp,
                color = DisclaimerGold.copy(alpha = 0.45f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.disclaimer_paragraph_1),
                    color = DisclaimerBodyColor,
                    fontSize = 14.sp,
                    lineHeight = 21.sp
                )
                Text(
                    text = stringResource(id = R.string.disclaimer_paragraph_2),
                    color = DisclaimerBodyColor,
                    fontSize = 14.sp,
                    lineHeight = 21.sp
                )
                Text(
                    text = stringResource(id = R.string.disclaimer_paragraph_3),
                    color = DisclaimerBodyColor,
                    fontSize = 14.sp,
                    lineHeight = 21.sp
                )
                Text(
                    text = stringResource(id = R.string.disclaimer_paragraph_4),
                    color = DisclaimerBodyColor,
                    fontSize = 14.sp,
                    lineHeight = 21.sp
                )
            }

            if (!isFirstLaunch) {
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(
                            role = Role.Checkbox,
                            onClick = { dontRemindChecked = !dontRemindChecked }
                        )
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    Checkbox(
                        checked = dontRemindChecked,
                        onCheckedChange = { dontRemindChecked = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = DisclaimerGold,
                            uncheckedColor = DisclaimerSecondaryBorder,
                            checkmarkColor = Color(0xFFFAF6EE)
                        ),
                        modifier = Modifier.testTag("disclaimer_dont_remind_checkbox")
                    )
                    Text(
                        text = stringResource(id = R.string.disclaimer_dont_remind),
                        color = DisclaimerBodyColor,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
            } else {
                Spacer(modifier = Modifier.height(18.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onExit,
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = DisclaimerSecondaryText
                    ),
                    border = BorderStroke(1.dp, DisclaimerSecondaryBorder),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("disclaimer_exit_button")
                ) {
                    Text(
                        text = stringResource(id = R.string.disclaimer_btn_exit),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = {
                        onConfirm(if (isFirstLaunch) false else dontRemindChecked)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DisclaimerGold,
                        contentColor = Color(0xFFFAF6EE)
                    ),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("disclaimer_accept_button")
                ) {
                    Text(
                        text = stringResource(
                            id = if (isFirstLaunch) {
                                R.string.disclaimer_btn_agree
                            } else {
                                R.string.disclaimer_btn_acknowledge
                            }
                        ),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

package com.marriott.mrt.v10.features.loyalty.sub_features.settings.cn_privacy_statement_summary.view

import android.content.res.Configuration
import android.text.method.LinkMovementMethod
import android.widget.TextView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.core.content.res.ResourcesCompat
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.StaticTextDimens
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.cn_privacy_statement_summary.view_model.CnPrivacySummaryViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.cn_privacy_statement_summary.view_model.CnPrivacySummaryViewState

@Composable
fun CnPrivacySummaryView(viewModel: CnPrivacySummaryViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    CnPrivacySummaryViewContent(
            state, onUpClicked = { viewModel.onBackClicked() },
            onGotItClicked = { viewModel.onGotItThanksClicked() })
}

@Composable
fun CnPrivacySummaryViewContent(
        state: CnPrivacySummaryViewState, onUpClicked: () -> Unit, onGotItClicked: () -> Unit
) {
    val context = LocalContext.current
    ConstraintLayout(
            Modifier
                    .fillMaxSize()
                    .background(colors.contentBackground)
    ) {
        val (termsRef, dividerRef, ctaRef) = createRefs()
        Box(Modifier.constrainAs(termsRef) {
            start.linkTo(parent.start)
            top.linkTo(parent.top)
            bottom.linkTo(dividerRef.top)
            height = Dimension.fillToConstraints
        }) {
            CollapsibleHeaderLayout(
                    title = stringResource(
                            R.string.SETTINGS_PAGE_ABSTRACT_OF_CHINESE_MAINLAND_PRIVACY_STATEMENT
                    ),
                    leftIcon = R.drawable.ic_close_10,
                    leftDescription = R.string.CLOSE_ADA,
                    onLeftIconClicked = onUpClicked
            ) {
                LazyColumn(
                        modifier = Modifier
                                .fillMaxSize()
                                .background(colors.contentBackground)
                                .padding(
                                        start = generalDimens.space_xlarge,
                                        end = generalDimens.space_xlarge,
                                )
                ) {
                    itemsIndexed(state.bulletList) { index, bullet ->
                        Row(modifier = Modifier.applyIf(index != 0) { padding(top = generalDimens.space_medium) }) {
                            if (index != 0) {
                                Icon(
                                        modifier = Modifier.padding(top = 6.dp),
                                        painter = painterResource(
                                                id = R.drawable.ic_password_criteria_match_default_10
                                        ), contentDescription = "",
                                        tint = colors.iconDefault
                                )
                            }
                            val color = colors.defaultText.toArgb()
                            val typeface = ResourcesCompat.getFont(LocalContext.current, R.font.notosans_sc_regular)
                            val textSize = StaticTextDimens.text_size_body_small.value
                            val textSizepx = textSize * context.resources.displayMetrics.density
                            val lineHeight = context.resources.displayMetrics.density * StaticTextDimens.line_height_body_small.value
                            AndroidView(
                                    modifier = Modifier.padding(start = generalDimens.space_medium),
                                    factory = { context ->
                                        TextView(context).apply {
                                            movementMethod = LinkMovementMethod.getInstance()
                                        }
                                    },
                                    update = { textView ->
                                        textView.text = bullet.text
                                        textView.textSize = textSize
                                        textView.setLineSpacing(lineHeight-textSizepx, 1f)
                                        textView.setTextColor(color)
                                        textView.typeface = typeface
                                    })
                        }
                    }
                }
            }
        }
        Divider(Modifier.constrainAs(dividerRef) {
            top.linkTo(termsRef.bottom)
            bottom.linkTo(ctaRef.top, margin = 16.dp)
            width = Dimension.matchParent
        })
        PrimaryButton(
                modifier = Modifier.constrainAs(ctaRef) {
                    start.linkTo(parent.start, margin = 32.dp)
                    end.linkTo(parent.end, margin = 32.dp)
                    top.linkTo(dividerRef.bottom)
                    bottom.linkTo(parent.bottom, margin = 24.dp)
                    width = Dimension.fillToConstraints
                },
                label = stringResource(id = R.string.TERMS_AND_CONDITIONS_DISMISS_BUTTON_TITLE),
                onClick = onGotItClicked
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun CnPrivacySummaryViewPreview() {
    BonvoyTheme {
        CnPrivacySummaryViewContent(CnPrivacySummaryViewState(
                bulletList = listOf(
                        CnPrivacySummaryItem(
                                stringResource(
                                        id = R.string.ABOUT_TERMS_TEXT_BULLET_1
                                )
                        ),
                        CnPrivacySummaryItem(
                                stringResource(
                                        id = R.string.ABOUT_TERMS_TEXT_BULLET_2
                                )
                        ),
                        CnPrivacySummaryItem(
                                stringResource(
                                        id = R.string.ABOUT_TERMS_TEXT_BULLET_3
                                )
                        ),
                        CnPrivacySummaryItem(
                                stringResource(
                                        id = R.string.ABOUT_TERMS_TEXT_BULLET_4
                                )
                        )
                )
        ), {}, {})
    }
}
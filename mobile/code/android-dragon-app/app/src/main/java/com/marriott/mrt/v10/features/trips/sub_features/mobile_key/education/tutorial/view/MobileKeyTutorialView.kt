package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.education.tutorial.view

import android.graphics.drawable.Drawable
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.resource.gif.GifDrawable
import com.bumptech.glide.load.resource.gif.GifDrawable.LOOP_INTRINSIC
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.education.tutorial.adapter.MobileKeyTutorialExpandableItem
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.education.tutorial.view_model.MobileKeyTutorialState
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.education.tutorial.view_model.MobileKeyTutorialViewModel

@Composable
fun MobileKeyTutorialView(viewModel: MobileKeyTutorialViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    MobileKeyTutorialViewContent(state = state, onCloseClick = viewModel::onDismissDialog)
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun MobileKeyTutorialViewContent(state: MobileKeyTutorialState, onCloseClick: () -> Unit) {
    val gifUri =
            Uri.parse("android.resource://${LocalContext.current.packageName}/${R.raw.mobile_key}")
    BottomSheet(onDismiss = onCloseClick) {
        Text(
                text = stringResource(id = R.string.MOBILE_KEY_HELP_HOW_IT_WORKS_TITLE),
                type = Text.Type.TITLE,
                textSize = Text.Size.SMALL,
                textAlign = TextAlign.Start,
                modifier = Modifier
                        .padding(horizontal = generalDimens.space_xlarge)
                        .padding(top = 14.dp, bottom = generalDimens.space_large)
        )
        Column(
                Modifier
                        .padding(horizontal = generalDimens.space_xlarge)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
        ) {
            Text(
                    text = stringResource(
                            id = R.string.MOBILE_KEY_HELP_WHAT_IS_IT_LONG_DESCRIPTION
                    ),
                    type = Text.Type.BODY,
                    textSize = Text.Size.SMALL
            )
            Box(modifier = Modifier.padding(top = generalDimens.space_demi_xlarge).border(1.dp, StaticBonvoyColors.card_border_default_light)) {
                GlideImage(
                        model = gifUri,
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth().height(225.dp),
                        contentScale = ContentScale.FillBounds
                ) {
                    val listener: RequestListener<Drawable> = object : RequestListener<Drawable> {
                        override fun onResourceReady(
                                resource: Drawable, model: Any,
                                target: Target<Drawable>?,
                                dataSource: DataSource, isFirstResource: Boolean
                        ): Boolean {
                            if (resource is GifDrawable) {
                                resource.setLoopCount(LOOP_INTRINSIC)
                            }
                            return false
                        }

                        override fun onLoadFailed(
                                e: GlideException?, model: Any?, target: Target<Drawable>,
                                isFirstResource: Boolean
                        ): Boolean {
                            return false
                        }
                    }
                    it.listener(listener)
                }
            }
            Text(
                    text = stringResource(id = R.string.MOBILE_KEY_HELP_QUICK_GUIDE_TITLE),
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.LARGE,
                    modifier = Modifier.padding(top = generalDimens.space_xlarge)
            )
            TutorialQuickGuideItemView(
                    subTitle = stringResource(
                            id = R.string.MOBILE_KEY_HELP_QUICK_GUIDE_BLUETOOTH_TITLE
                    ),
                    body = stringResource(id = state.isLocationAndNearbyDevicesText),
                    iconRes = R.drawable.ic_bluetooth_10,
                    modifier = Modifier.padding(top = 11.dp)
            )
            Divider(Modifier.padding(top = generalDimens.space_large))
            TutorialQuickGuideItemView(
                    subTitle = stringResource(
                            id = R.string.MOBILE_KEY_HELP_QUICK_GUIDE_PASSCODE_TITLE
                    ),
                    body = stringResource(id = R.string.MOBILE_KEY_HELP_SET_A_PASSCODE_TEXT),
                    iconRes = R.drawable.fingerprint_dialog_fp_icon
            )
            Divider(Modifier.padding(top = generalDimens.space_large))
            TutorialQuickGuideItemView(
                    subTitle = stringResource(
                            id = R.string.MOBILE_KEY_HELP_QUICK_GUIDE_UNLOCK_TITLE
                    ),
                    body = stringResource(id = R.string.MOBILE_KEY_HELP_QUICK_GUIDE_UNLOCK_SUBTITLE),
                    iconRes = R.drawable.ic_mobile_key_10
            )
            Text(
                    text = stringResource(id = R.string.MOBILE_KEY_HELP_FAQ_TITLE),
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.LARGE,
                    modifier = Modifier.padding(top = 40.dp)
            )
            Text(
                    text = stringResource(id = R.string.MOBILE_KEY_HELP_FAQ_SUBTITLE),
                    type = Text.Type.BODY,
                    textSize = Text.Size.SMALL,
                    modifier = Modifier.padding(vertical = generalDimens.space_medium)
            )
            state.mobileKeyTutorialList.forEachIndexed { index, item ->
                TutorialExpandableItemView(item = item)
                if (index != state.mobileKeyTutorialList.lastIndex) {
                    Divider()
                }
            }
        }
    }
}

@Composable
fun TutorialQuickGuideItemView(subTitle: String, body: String, @DrawableRes iconRes: Int, modifier: Modifier = Modifier) {
    ConstraintLayout(modifier) {
        val (iconRef, subTitleRef, bodyRef) = createRefs()
        Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = colors.iconDefault,
                modifier = Modifier.constrainAs(iconRef) {
                    top.linkTo(parent.top, 16.dp)
                    start.linkTo(parent.start)
                }
        )
        Text(
                text = subTitle,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.SMALL,
                textAlign = TextAlign.Start,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.constrainAs(subTitleRef) {
                    start.linkTo(iconRef.end, 16.dp)
                    end.linkTo(parent.end)
                    top.linkTo(iconRef.top)
                    bottom.linkTo(iconRef.bottom)
                    width = Dimension.fillToConstraints
                }
        )
        Text(
                text = body,
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                colorType = Text.ColorType.ALTERNATE,
                modifier = Modifier.constrainAs(bodyRef) {
                    top.linkTo(subTitleRef.bottom, 8.dp)
                    start.linkTo(iconRef.end, 16.dp)
                    end.linkTo(parent.end)
                    width = Dimension.preferredWrapContent
                }.fillMaxWidth()
        )
    }
}

@Composable
fun TutorialExpandableItemView(item: MobileKeyTutorialExpandableItem) {
    var expanded by remember { mutableStateOf(false) }
    Column(
            Modifier
                    .clickable { expanded = !expanded }
                    .padding(top = generalDimens.space_large, bottom = 15.dp)) {
        Row(
                Modifier
                        .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                    stringResource(id = item.header), Text.Type.SUB_TITLE, Text.Size.SMALL,
                    Modifier
                            .weight(1f)
                            .padding(end = generalDimens.space_large)
            )
            Image(
                    painterResource(
                            if (expanded) R.drawable.ic_button_minus_10 else R.drawable.ic_button_plus_10
                    ), null,
                    colorFilter = ColorFilter.tint(colors.iconDefault)
            )
        }
        if (expanded) {
            Text(
                    text = stringResource(id = item.messageBody),
                    type = Text.Type.BODY,
                    textSize = Text.Size.SMALL,
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp, end = 38.dp)
            )
        }
    }
}

@Preview
@Composable
fun MobileKeyTutorialViewPreview() {
    BonvoyTheme {
        Column {
            MobileKeyTutorialViewContent(state = MobileKeyTutorialState(), {})
        }
    }
}

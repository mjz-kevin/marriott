package com.marriott.mrt.v10.features.trips.sub_features.chat.conversation.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.SkeletonLength
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.SkeletonSize
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.brand.brandColor
import com.marriott.mrt.ui.common.compose.safePainterResource
import com.marriott.mrt.v10.features.trips.sub_features.chat.conversation.view_model.ChatConversationItem
import com.marriott.mrt.v10.features.trips.sub_features.chat.conversation.view_model.ChatConversationState
import com.marriott.mrt.v10.features.trips.sub_features.chat.conversation.view_model.ChatConversationViewModel

@Composable
fun ChatConversationView(viewModel: ChatConversationViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    ChatConversationViewContent(state, viewModel::onConversationClicked, viewModel::onBackClicked)
}

@Composable
private fun ChatConversationViewContent(
        state: ChatConversationState, onConversationSelected: (confirmationNumber: String) -> Unit,
        onUpClicked: () -> Unit
) {
    CollapsibleHeaderLayout(
            stringResource(R.string.CHAT_CONVERSATION_TITLE), onLeftIconClicked = onUpClicked
    ) {
        LazyColumn(Modifier.fillMaxSize()) {
            if (state.conversationItems == null) {
                items(3) {
                    SkeletonLoaderView()
                }
            } else if (state.conversationItems.isEmpty()) {
                item {
                    NoConversationsView()
                }
            } else {
                items(state.conversationItems) {
                    ConversationItemView(it, onConversationSelected)
                }
            }
        }
    }

}

@Composable
private fun ConversationItemView(
        item: ChatConversationItem,
        onItemSelected: (confirmationNumber: String) -> Unit
) {
    ConstraintLayout(
            Modifier
                    .clickable { onItemSelected(item.confirmationNumber) }
                    .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                    .padding(top = BonvoyTheme.generalDimens.space_large)
    ) {
        val (dividerRef, imageRef, titleRef, subtitleRef, timeRef, endIcon) = createRefs()
        Box(
                Modifier
                        .constrainAs(imageRef) {
                            start.linkTo(parent.start)
                            top.linkTo(parent.top)
                            width = Dimension.value(48.dp)
                            height = Dimension.value(48.dp)
                        }
                        .background(
                                BonvoyTheme.brandColor(item.brandCode).primaryButton,
                                RoundedCornerShape(50)
                        )
        ) {
            Image(
                painter = safePainterResource(item.brandLogo),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(36.dp, 24.dp),
                contentScale = ContentScale.Inside,
                alignment = Alignment.Center,
                colorFilter = ColorFilter.tint(BonvoyTheme.brandColor(item.brandCode).action)
            )
        }

        val largeSpacing = BonvoyTheme.generalDimens.space_large
        Text(
                item.title, Text.Type.SUB_TITLE, Text.Size.MEDIUM,
                colorType = if (item.timeText == null) Text.ColorType.ALTERNATE else Text.ColorType.DEFAULT,
                modifier = Modifier.constrainAs(titleRef) {
                    start.linkTo(imageRef.end, largeSpacing)
                    end.linkTo(timeRef.start, largeSpacing)
                    top.linkTo(imageRef.top)
                    width = Dimension.fillToConstraints
                },
                maxLines = 1,
                textAlign = TextAlign.Start,
                overflow = TextOverflow.Ellipsis
        )

        Text(
                item.message, if (item.isUnread) Text.Type.SUB_TITLE else Text.Type.BODY,
                Text.Size.SMALL,
                colorType = if (item.isUnread) Text.ColorType.DEFAULT else Text.ColorType.ALTERNATE,
                modifier = Modifier.constrainAs(subtitleRef) {
                    start.linkTo(titleRef.start)
                    end.linkTo(titleRef.end)
                    bottom.linkTo(imageRef.bottom)
                    width = Dimension.fillToConstraints
                },
                maxLines = 1,
                textAlign = TextAlign.Start,
                overflow = TextOverflow.Ellipsis
        )

        item.timeText?.let {
            Text(
                    it, Text.Type.BODY, Text.Size.X_SMALL, colorType = Text.ColorType.ALTERNATE,
                    modifier = Modifier.constrainAs(timeRef) {
                        bottom.linkTo(titleRef.bottom)
                        top.linkTo(titleRef.top)
                        end.linkTo(parent.end)
                    },
                    maxLines = 1
            )
        }

        if (item.isUnread) {
            val mediumSpacing = BonvoyTheme.generalDimens.space_medium
            Box(
                    Modifier
                            .constrainAs(endIcon) {
                                bottom.linkTo(imageRef.bottom, 3.dp)
                                end.linkTo(parent.end, mediumSpacing)
                                height = Dimension.value(10.dp)
                                width = Dimension.value(10.dp)
                            }
                            .background(
                                    BonvoyTheme.colors.messageBorderError, RoundedCornerShape(50)
                            )
            )
        } else {
            Image(
                    painterResource(R.drawable.ic_right_arrow_10), null,
                    Modifier.constrainAs(endIcon) {
                        bottom.linkTo(imageRef.bottom)
                        end.linkTo(parent.end)
                        height = Dimension.value(12.dp)
                        width = Dimension.value(12.dp)
                    },
                    contentScale = ContentScale.FillBounds
            )
        }

        Divider(Modifier.constrainAs(dividerRef) {
            width = Dimension.matchParent
            top.linkTo(imageRef.bottom, largeSpacing)
        })
    }
}

@Composable
private fun SkeletonLoaderView() {
    Column(
            Modifier
                    .height(84.dp)
                    .padding(
                            horizontal = BonvoyTheme.generalDimens.space_xlarge
                    )
                    .padding(
                            top = BonvoyTheme.generalDimens.space_large
                    )
    ) {
        Row {
            SkeletonLoader(
                    Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(50))
            )
            Column(
                    Modifier
                            .height(48.dp)
                            .padding(start = BonvoyTheme.generalDimens.space_large)
                            .padding(vertical = 4.dp)
            ) {
                SkeletonLoaderText(size = SkeletonSize.SMALL)
                Spacer(Modifier.weight(1f))
                SkeletonLoaderText(
                        size = SkeletonSize.SMALL, length = SkeletonLength.THREE_QUARTERS
                )
            }
        }
        Divider(Modifier.padding(top = BonvoyTheme.generalDimens.space_large))
    }
}

@Composable
private fun NoConversationsView() {
    Column(
            Modifier.padding(horizontal = BonvoyTheme.generalDimens.space_large),
            horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(painterResource(R.drawable.ic_empty_chat_10), null,modifier = Modifier.testTag("noChatImage"))
        Text(
                R.string.CHAT_CONVERSATION_NONE_TEXT, Text.Type.SUB_TITLE, Text.Size.X_LARGE,
                Modifier.padding(top = BonvoyTheme.generalDimens.space_large, bottom = 12.dp)
                        .testTag("noChatText")
        )
        Text(
                R.string.CHAT_CONVERSATION_NONE_BODY_TEXT, Text.Type.BODY, Text.Size.SMALL,
                textAlign = TextAlign.Center,modifier = Modifier.testTag("noChatDescription")
        )
    }
}

@Preview
@Composable
private fun NoConversationsViewPreview() {
    BonvoyTheme {
        NoConversationsView()
    }
}

@Preview
@Composable
private fun SkeletonLoaderViewPreview() {
    BonvoyTheme {
        SkeletonLoaderView()
    }
}

@Preview
@Composable
private fun ChatConversationViewContentPreview() {
    BonvoyTheme {
        ChatConversationViewContent(ChatConversationState(
                listOf(
                        ChatConversationItem(
                                title = "Four Points by Sheraton Midtown - Times Square",
                                message = "some message that is very long and would stretch over 2 lines",
                                contentDescription = "",
                                timeText = "Tuesday",
                                brandCode = "JW",
                                brandLogo = R.drawable.ic_brand_fp_10,
                                confirmationNumber = "1234"
                        )
                )
        ), {}, {})
    }
}

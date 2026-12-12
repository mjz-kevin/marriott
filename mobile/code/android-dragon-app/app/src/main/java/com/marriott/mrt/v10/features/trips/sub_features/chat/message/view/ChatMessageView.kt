package com.marriott.mrt.v10.features.trips.sub_features.chat.message.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyStaticTextStyles
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.brand.brandColor
import com.marriott.mrt.v10.features.trips.sub_features.chat.message.view_model.ChatItem
import com.marriott.mrt.v10.features.trips.sub_features.chat.message.view_model.ChatMessageState
import com.marriott.mrt.v10.features.trips.sub_features.chat.message.view_model.ChatMessageViewModel

@Composable
fun ChatMessageView(viewModel: ChatMessageViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    ChatMessageViewContent(
            state, viewModel::onBackClicked, viewModel::updateMessage, viewModel::onMessageClicked,
            viewModel::sendMessage
    )
}

@Composable
private fun ChatMessageViewContent(
        state: ChatMessageState, onDismiss: () -> Unit, updateMessage: (String) -> Unit,
        onMessageClicked: (ChatItem) -> Unit,
        send: () -> Unit
) {
    val chatListState = rememberLazyListState()
    var textFieldFocused by remember { mutableStateOf(false) }
    var messageCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(textFieldFocused) { 
        if(textFieldFocused && !state.chatItems.isNullOrEmpty()) {
            chatListState.animateScrollToItem(0)
        }
    }

    LaunchedEffect(state.chatItems?.size) {
        if ((state.chatItems?.size ?: 0) > messageCount) {
            state.chatItems?.size?.let {
                chatListState.scrollToItem(0)
                messageCount = it
            }
        }
    }

    Column(
            Modifier
                    .nestedScroll(rememberNestedScrollInteropConnection())
                    .fillMaxSize()
                    .background(
                            BonvoyTheme.colors.contentBackground, RoundedCornerShape(
                            BonvoyTheme.generalDimens.border_radius_demi_xlarge,
                            BonvoyTheme.generalDimens.border_radius_demi_xlarge
                    )
                    ), horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
                Modifier
                        .padding(top = 8.dp)
                        .size(47.dp, 4.dp)
                        .background(BonvoyTheme.colors.iconAlt, RoundedCornerShape(50))
        )
        Row {
            state.brandLogo?.let {
                Box(
                        Modifier
                                .padding(
                                        top = 12.dp, start = BonvoyTheme.generalDimens.space_xlarge
                                )
                                .size(36.dp)
                                .applyIf(state.chatBrandCode!= null) {
                                    background(
                                        BonvoyTheme.brandColor(state.chatBrandCode!!).primaryButton,
                                        RoundedCornerShape(50)
                                    )
                                }
                                .clip(RoundedCornerShape(50))
                ) {
                    Image(
                            painterResource(it), null,
                            Modifier
                                    .align(Alignment.Center)
                                    .size(27.dp, 18.dp),
                            contentScale = ContentScale.Inside,
                            alignment = Alignment.Center,
                            colorFilter = state.chatBrandCode?.let {
                                ColorFilter.tint(BonvoyTheme.brandColor(it).action)
                            }
                    )
                }
            }
            Column(
                    Modifier
                            .padding(top = 12.dp)
                            .weight(1f)
                            .padding(
                                    start = BonvoyTheme.generalDimens.space_medium,
                                    end = BonvoyTheme.generalDimens.space_xlarge
                            )
            ) {
                state.propertyName?.let {
                    Text(
                            it, Text.Type.SUB_TITLE, Text.Size.MEDIUM, maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                    )
                }
                state.chatSubtitle?.let {
                    Text(
                            it, Text.Type.BODY, Text.Size.X_SMALL, maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(
                                    top = BonvoyTheme.generalDimens.space_small,
                                    bottom = BonvoyTheme.generalDimens.space_large
                            )
                    )
                }
            }
            Icon(
                    painterResource(R.drawable.ic_close_10),
                    stringResource(R.string.CLOSE_ADA),
                    tint = BonvoyTheme.colors.iconDefault,
                    modifier = Modifier
                            .padding(
                                    top = BonvoyTheme.generalDimens.space_medium,
                                    end = BonvoyTheme.generalDimens.space_xlarge
                            )
                            .size(40.dp)
                            .clickable { onDismiss() }
                            .padding(8.dp)
            )
        }
        Divider()
        LazyColumn(
                Modifier
                        .fillMaxWidth()
                        .weight(1f),
                reverseLayout = true,
                state = chatListState,
                contentPadding = PaddingValues(bottom = BonvoyTheme.generalDimens.space_large)
        ) {
            if (state.chatItems == null) {
                item {
                    Column(Modifier.fillMaxWidth()) {
                        TimestampSkeleton(Modifier.align(Alignment.CenterHorizontally))
                        SentChatMessageSkeleton(Modifier.align(Alignment.End))
                        ReceivedChatMessageSkeleton(Modifier.align(Alignment.Start))
                    }
                }
            } else if (state.chatItems.isEmpty()) {
                item {
                    Box(Modifier.fillParentMaxSize()) {
                        Text(
                                stringResource(R.string.CHAT_EMPTY_TEXT, state.propertyName ?: ""),
                                Text.Type.BODY, Text.Size.X_SMALL,
                                colorType = Text.ColorType.ALTERNATE,
                                modifier = Modifier
                                        .padding(top = BonvoyTheme.generalDimens.space_large)
                                        .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                                        .fillMaxWidth()
                        )
                    }
                }
            } else {
                items(state.chatItems) {
                    when (it) {
                        is ChatItem.ChatReceivedItem -> ReceivedChatMessage(it) {
                            onMessageClicked(
                                    it
                            )
                        }

                        is ChatItem.ChatSentItem -> SentChatMessage(it) { onMessageClicked(it) }
                    }
                }
            }
        }
        Row(
                Modifier
                        .fillMaxWidth()
                        .padding(horizontal = BonvoyTheme.generalDimens.space_large)
                        .padding(bottom = BonvoyTheme.generalDimens.space_large)
                        .border(
                                1.dp, BonvoyTheme.colors.borderDefault,
                                RoundedCornerShape(
                                        BonvoyTheme.generalDimens.border_radius_card_default
                                )
                        )
                        .heightIn(min = BonvoyTheme.generalDimens.space_xxlarge)
                        .height(IntrinsicSize.Min)
        ) {
            Box(
                    Modifier
                            .padding(vertical = BonvoyTheme.generalDimens.space_large)
                            .align(Alignment.CenterVertically)
                            .weight(1f)
            ) {

                if (state.message.isEmpty() && !textFieldFocused) {
                    Text(
                            R.string.CHAT_MESSAGE_HINT, Text.Type.BODY, Text.Size.MEDIUM,
                            colorType = Text.ColorType.ALTERNATE,
                            modifier = Modifier
                                    .padding(horizontal = BonvoyTheme.generalDimens.space_large)
                    )
                }
                BasicTextField(
                        state.message,
                        { updateMessage(it) },
                        maxLines = 4,
                        textStyle = BonvoyStaticTextStyles.textBodyMedium()
                                .copy(color = BonvoyTheme.colors.brandAction),
                        modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = BonvoyTheme.generalDimens.space_large)
                                .onFocusChanged {
                                    textFieldFocused = it.isFocused
                                }
                )
            }
            Image(
                    painterResource(R.drawable.ic_forward_arrow_large_10), null,
                    Modifier
                            .fillMaxHeight()
                            .align(Alignment.CenterVertically)
                            .clickable { send() }
                            .padding(
                                    horizontal = BonvoyTheme.generalDimens.space_large
                            )
            )
        }
    }
}

@Composable
private fun ReceivedChatMessage(
        item: ChatItem.ChatReceivedItem, modifier: Modifier = Modifier, onClick: () -> Unit
) {
    Column(
            modifier
                    .fillMaxWidth()
                    .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                    .padding(bottom = BonvoyTheme.generalDimens.space_medium)
    ) {
        if (item.displayTime) {
            Text(
                    item.timeText, Text.Type.LABEL, Text.Size.X_SMALL,
                    Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(bottom = BonvoyTheme.generalDimens.space_medium)
            )
        }
        val shape = RoundedCornerShape(
                BonvoyTheme.generalDimens.border_radius_card_default,
                BonvoyTheme.generalDimens.border_radius_card_default,
                BonvoyTheme.generalDimens.border_radius_card_default,
                0.dp
        )
        Box(
                Modifier
                        .background(
                                BonvoyTheme.colors.baseBackground, shape)
                        .clip(shape)
                        .clickable { onClick() }
        ) {
            Text(
                    item.message, Text.Type.BODY, Text.Size.SMALL, Modifier.padding(
                    horizontal = BonvoyTheme.generalDimens.space_large, vertical = 10.dp
            )
            )
        }
    }
}

@Composable
private fun SentChatMessage(
        item: ChatItem.ChatSentItem, modifier: Modifier = Modifier, onClick: () -> Unit
) {
    Column(
            modifier
                    .fillMaxWidth()
                    .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                    .padding(bottom = BonvoyTheme.generalDimens.space_medium)
    ) {
        if (item.displayTime) {
            Text(
                    item.timeText, Text.Type.LABEL, Text.Size.X_SMALL,
                    Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(bottom = BonvoyTheme.generalDimens.space_medium)
            )
        }
        Box(
                Modifier
                        .align(Alignment.End)
                        .fillMaxWidth(0.8f)
        ) {
            val shape = RoundedCornerShape(
                    BonvoyTheme.generalDimens.border_radius_card_default,
                    BonvoyTheme.generalDimens.border_radius_card_default,
                    0.dp,
                    BonvoyTheme.generalDimens.border_radius_card_default
            )
            Box(
                    Modifier
                            .align(Alignment.CenterEnd)
                            .background(item.brandCode?.let {
                                BonvoyTheme.brandColor(it).primaryButton
                            } ?: BonvoyTheme.colors.actionBackground, shape)
                            .clip(shape)
                            .clickable { onClick() }

            ) {
                Text(
                        item.message, Text.Type.BODY, Text.Size.SMALL,
                        Modifier.padding(
                                horizontal = BonvoyTheme.generalDimens.space_large,
                                vertical = 10.dp
                        ),
                        colorType = Text.ColorType.CUSTOM(item.brandCode?.let {
                            BonvoyTheme.brandColor(it).action
                        } ?: BonvoyTheme.colors.brandActionReverse)
                )
            }
        }
        if (item.statusMessage != null) {
            if (item.isError) {
                Row(
                        Modifier
                                .align(Alignment.End)
                                .padding(top = BonvoyTheme.generalDimens.space_small),
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                            painterResource(R.drawable.ic_alert_10), null,
                            colorFilter = ColorFilter.tint(BonvoyTheme.colors.errorText)
                    )
                    Text(
                            item.statusMessage, Text.Type.ERROR, Text.Size.X_SMALL,
                            Modifier.padding(start = BonvoyTheme.generalDimens.space_small),
                            maxLines = 1
                    )
                }
            } else {
                Text(
                        item.statusMessage, Text.Type.LABEL, Text.Size.X_SMALL,
                        Modifier
                                .align(Alignment.End)
                                .padding(
                                        top = BonvoyTheme.generalDimens.space_small,
                                        start = BonvoyTheme.generalDimens.space_small
                                ),
                        maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ReceivedChatMessageSkeleton(modifier: Modifier = Modifier) {
    SkeletonLoader(
            modifier
                    .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                    .padding(bottom = BonvoyTheme.generalDimens.space_large)
                    .height(64.dp)
                    .fillMaxWidth(0.8f)
                    .clip(
                            RoundedCornerShape(
                                    BonvoyTheme.generalDimens.border_radius_card_default,
                                    BonvoyTheme.generalDimens.border_radius_card_default,
                                    BonvoyTheme.generalDimens.border_radius_card_default,
                                    0.dp
                            )
                    )
    )
}

@Composable
private fun SentChatMessageSkeleton(modifier: Modifier = Modifier) {
    Box(
            modifier
                    .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                    .padding(bottom = BonvoyTheme.generalDimens.space_large)
                    .fillMaxWidth(0.8f)
    ) {
        SkeletonLoader(
                Modifier
                        .height(64.dp)
                        .fillMaxWidth()
                        .clip(
                                RoundedCornerShape(
                                        BonvoyTheme.generalDimens.border_radius_card_default,
                                        BonvoyTheme.generalDimens.border_radius_card_default,
                                        0.dp,
                                        BonvoyTheme.generalDimens.border_radius_card_default
                                )
                        )
        )
    }
}

@Composable
private fun TimestampSkeleton(modifier: Modifier = Modifier) {
    SkeletonLoader(
            modifier
                    .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                    .padding(bottom = BonvoyTheme.generalDimens.space_large)
                    .height(BonvoyTheme.generalDimens.space_medium)
                    .width(78.dp)
                    .clip(RoundedCornerShape(50))
    )
}

@Preview
@Composable
private fun ChatMessageViewContentPreview() {
    BonvoyTheme {
        ChatMessageViewContent(
                ChatMessageState(
                        "July 5-12",
                        "JW",
                        R.drawable.ic_brand_jw_10,
                        null,
//                        listOf(
//                                ChatItem.ChatSentItem("Hello?", "Tuesday", "JW", "Delivered"),
//                                ChatItem.ChatSentItem(
//                                        "Hello?", "Tuesday", "JW", "Some Error", true
//                                ),
//                                ChatItem.ChatReceivedItem("How is your stay?", "Tuesday")
//                        ),
                        "Hotel Name",
                ), {}, {}, {}, {}
        )
    }
}
package com.marriott.mrt.v10.features.common.debug.sub_features.push_notification

import android.os.Bundle
import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.core.app.NotificationManagerCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.layouts.CollapsableHeaderScreen
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.core.extensions.startShareIntent
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.actionable_share.ActionableShareReceiver
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewModelComposableFragment
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Debug-only console that surfaces push notification related values (APP_UUID, push service token,
 * customer id, vendor push credentials) and the most recent raw push payloads received this
 * process. Every value is tap-to-share/copy, mirroring the debug menu token rows.
 */
@AndroidEntryPoint
class PushNotificationConsoleFragment :
    MarriottBaseViewModelComposableFragment<PushNotificationConsoleViewModel>() {

    override val viewModel: PushNotificationConsoleViewModel by viewModels()

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    @Composable
    override fun Content() {
        val state by viewModel.viewState.observeAsState(PushNotificationConsoleState())
        CollapsableHeaderScreen(
            title = "Push notification",
            onNavigationClick = { viewModel.onClickBack() },
            leftIconNavigationResource = R.drawable.ic_arrow_back_10,
            leftNavigationContentDescriptionResource = R.string.BACK_ADA
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(top = paddingValues.calculateTopPadding()),
                verticalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_none)
            ) {
                SectionHeader("System status")
                ValueRow(
                    label = "System push notifications",
                    value = if (state.systemPushEnabled) "Enabled" else "Disabled"
                )

                SectionHeader("IDs & Tokens")
                ValueRow("APP_UUID", state.appUuid)
                ValueRow("Push Service Token", state.pushServiceToken.orEmpty())
                ValueRow("Customer ID", state.customerId)

                SectionHeader("Vendor push credentials")
                ValueRow("Xiaomi (MiPush) App ID", state.miPushAppId)
                ValueRow("Xiaomi (MiPush) App Key", state.miPushAppKey)
                ValueRow("OPPO App ID", state.oppoPushAppId)
                ValueRow("OPPO App Key", state.oppoPushAppKey)

                SectionHeader("Push payloads (${state.payloads.size})")
                if (state.payloads.isEmpty()) {
                    EmptyPayloads()
                } else {
                    state.payloads.forEach { payload ->
                        PayloadCard(
                            timestamp = payloadDateFormat.format(Date(payload.receivedAt)),
                            json = payload.json
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun SectionHeader(text: String) {
        Text(
            text = text,
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.X_LARGE,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = BonvoyTheme.generalDimens.space_xlarge,
                    end = BonvoyTheme.generalDimens.space_xlarge,
                    top = BonvoyTheme.generalDimens.space_large,
                    bottom = BonvoyTheme.generalDimens.space_small
                )
        )
    }

    @Composable
    private fun ValueRow(label: String, value: String) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { viewModel.onClickShare(value) }
                .padding(
                    start = BonvoyTheme.generalDimens.space_xlarge,
                    end = BonvoyTheme.generalDimens.space_xlarge,
                    top = BonvoyTheme.generalDimens.space_large,
                    bottom = BonvoyTheme.generalDimens.space_large
                )
        ) {
            Text(
                text = label,
                type = Text.Type.BODY,
                textSize = Text.Size.MEDIUM
            )
            Text(
                text = value.ifBlank { "-" },
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                colorType = Text.ColorType.ALTERNATE,
                modifier = Modifier.padding(top = BonvoyTheme.generalDimens.space_small)
            )
        }
    }

    @Composable
    private fun PayloadCard(timestamp: String, json: String) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = BonvoyTheme.generalDimens.space_xlarge,
                    end = BonvoyTheme.generalDimens.space_xlarge,
                    top = BonvoyTheme.generalDimens.space_small,
                    bottom = BonvoyTheme.generalDimens.space_small
                )
                .clip(RoundedCornerShape(BonvoyTheme.generalDimens.border_radius_card_default))
                .background(BonvoyTheme.colors.divider)
                .clickable { viewModel.onClickShare(json) }
                .padding(BonvoyTheme.generalDimens.space_large)
        ) {
            Text(
                text = timestamp,
                type = Text.Type.OVERLINE,
                textSize = Text.Size.SMALL,
                colorType = Text.ColorType.ALTERNATE
            )
            Text(
                text = json,
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                modifier = Modifier.padding(top = BonvoyTheme.generalDimens.space_small)
            )
        }
    }

    @Composable
    private fun EmptyPayloads() {
        Text(
            text = "No push payloads received yet.",
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
            colorType = Text.ColorType.ALTERNATE,
            modifier = Modifier.padding(
                start = BonvoyTheme.generalDimens.space_xlarge,
                end = BonvoyTheme.generalDimens.space_xlarge,
                top = BonvoyTheme.generalDimens.space_large
            )
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is PushNotificationConsoleEvents.NavigateBack -> findNavController().navigateUp()
                is PushNotificationConsoleEvents.ShowShareMenu -> context?.startShareIntent(
                    text = it.text,
                    broadcastReceiver = ActionableShareReceiver()
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.setSystemPushEnabled(
            NotificationManagerCompat.from(requireContext()).areNotificationsEnabled()
        )
    }
}

private val payloadDateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)

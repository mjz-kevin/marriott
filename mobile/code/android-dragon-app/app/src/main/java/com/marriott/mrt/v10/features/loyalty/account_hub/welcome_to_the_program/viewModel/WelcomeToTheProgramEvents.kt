package com.marriott.mrt.v10.features.loyalty.account_hub.welcome_to_the_program.viewModel

sealed class WelcomeToTheProgramEvents {
    data object NavigateBack : WelcomeToTheProgramEvents()
}

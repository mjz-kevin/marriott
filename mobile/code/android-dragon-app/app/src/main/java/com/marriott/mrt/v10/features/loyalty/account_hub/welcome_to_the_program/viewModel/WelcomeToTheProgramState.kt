package com.marriott.mrt.v10.features.loyalty.account_hub.welcome_to_the_program.viewModel

data class WelcomeToTheProgramState(
        var videoTitle: String = "",
        var buttonText: String? = null,
        var videoUrl: String,
        var videoId: String,
        var shouldAutoplay: Boolean
)

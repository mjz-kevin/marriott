package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.quick_login.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.quick_login.QuickLoginCredentialModel
import com.marriott.mrt.v10.core.repositories.quick_login.QuickLoginRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class QuickLoginAddUserViewModel @Inject constructor(
        private val quickLoginRepository: QuickLoginRepository,
        private val contentResolver: MRTContentResolver

) : MarriottBaseViewModel<QuickLoginAddUserState, QuickLoginAddUserEvent>() {

    companion object {
        private var MEMBER_NUMBER_LIMIT = 9
    }

    override fun buildInitialState() = QuickLoginAddUserState()

    val userName = fun(userName: String) {
        updateState {
            val errorMsg = if (userName.length < MEMBER_NUMBER_LIMIT) {
                contentResolver.getString(R.string.LOGIN_PAGE_INVALID_USERNAME)
            } else {
                ""
            }

            copy(
                    userName = userName,
                    userNameErrorMsg = errorMsg
            )
        }
    }

    val password = fun(password: String) {
        updateState {
            val errorMsg = if (password.validateInput().not()) {
                contentResolver.getString(R.string.LOGIN_PAGE_INVALID_PASSWORD)
            } else {
                ""
            }

            copy(
                    password = password,
                    passwordErrorMsg = errorMsg
            )
        }
    }

    val description = fun(description: String) {
        updateState {
            val errorMsg = if (description.validateInput().not()) {
                contentResolver.getString(R.string.QUICK_LOGIN_ADD_USER_LEVEL)
            } else {
                ""
            }
            copy(
                    descriptionSelected = description,
                    descriptionErrorMsg = errorMsg,
            )
        }
    }

    fun onSubmitClicked() {
        if (currentState.userName.isBlank()) {
            userName.invoke(currentState.userName)
        }
        if (currentState.password.isBlank()) {
            password.invoke(currentState.password)
        }
        if (currentState.descriptionSelected.isBlank()) {
            sendEvent(QuickLoginAddUserEvent.DisplayError)
        }

        viewModelScope.launch {
            saveUserCredential()
        }
        sendEvent(QuickLoginAddUserEvent.CloseDialog)
    }

    fun closeDialog() {
        sendEvent(QuickLoginAddUserEvent.CloseDialog)
    }

    private suspend fun saveUserCredential() {
        withContext(Dispatchers.IO) {
            quickLoginRepository.addQuickLoginCredential(
                    QuickLoginCredentialModel(
                            username = currentState.userName,
                            password = currentState.password,
                            description = currentState.descriptionSelected
                    )
            )
        }
    }

    private fun String.validateInput(): Boolean = count() >= 2
}

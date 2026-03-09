package com.rago.worklogpro.domain.usecase

import com.rago.worklogpro.domain.model.User
import com.rago.worklogpro.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<User> {
        return repository.login(email, password)
    }
}

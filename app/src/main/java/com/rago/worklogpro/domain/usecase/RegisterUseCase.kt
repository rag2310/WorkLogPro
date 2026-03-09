package com.rago.worklogpro.domain.usecase

import com.rago.worklogpro.domain.model.User
import com.rago.worklogpro.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(fullName: String, email: String, password: String): Result<User> {
        return repository.register(fullName, email, password)
    }
}

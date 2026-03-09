package com.rago.worklogpro.domain.usecase

import com.rago.worklogpro.domain.model.User
import com.rago.worklogpro.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSessionUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    operator fun invoke(): Flow<User?> {
        return repository.getSession()
    }
}

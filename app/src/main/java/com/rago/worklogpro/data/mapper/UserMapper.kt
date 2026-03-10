package com.rago.worklogpro.data.mapper

import com.rago.worklogpro.data.local.entity.UserEntity
import com.rago.worklogpro.domain.model.User

fun UserEntity.toDomain(): User {
    return User(
        id = id,
        fullName = fullName,
        email = email
    )
}

fun User.toEntity(passwordHash: String): UserEntity {
    return UserEntity(
        id = id,
        fullName = fullName,
        email = email,
        passwordHash = passwordHash
    )
}

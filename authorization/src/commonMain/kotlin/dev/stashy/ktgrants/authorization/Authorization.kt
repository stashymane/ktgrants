package dev.stashy.ktgrants.authorization

public value class Authorization<out E>(
    val action: Action,
    val entity: E,
)

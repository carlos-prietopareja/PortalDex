package com.cprietop.portaldex.domain.repository

class CharacterRepositoryException(
    val reason: Reason,
    cause: Throwable? = null,
) : Exception(reason.name, cause) {
    enum class Reason { NETWORK, NOT_FOUND, UNKNOWN }
}

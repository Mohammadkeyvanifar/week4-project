package com.mse.expensesplit.data

data class ExpenseValidationErrors(
    val title: String? = null,
    val amount: String? = null,
    val payer: String? = null,
    val participants: String? = null
) {
    val isValid: Boolean
        get() = title == null && amount == null && payer == null && participants == null
}

object ExpenseValidator {
    fun validate(
        title: String,
        amountText: String,
        payerId: String?,
        participantIds: List<String>,
        members: List<Member>
    ): ExpenseValidationErrors {
        val memberIds = members.map { it.id }.toSet()
        val amount = amountText.trim().toLongOrNull()
        val amountError = when {
            amountText.isBlank() -> "Enter an amount."
            amount == null -> "Enter a whole number of tomans."
            amount <= 0L -> "The amount must be more than zero."
            else -> null
        }
        return ExpenseValidationErrors(
            title = if (title.isBlank()) "Enter a title." else null,
            amount = amountError,
            payer = if (payerId == null || payerId !in memberIds) "Choose who paid." else null,
            participants = if (participantIds.none { it in memberIds }) "Choose at least one participant." else null
        )
    }
}

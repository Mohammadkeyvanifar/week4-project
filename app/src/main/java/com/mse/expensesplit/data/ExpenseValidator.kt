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
        val amount = amountText.trim().toLongOrNull()
        val amountError = if (amount == null || amount <= 0L) "Enter a positive whole-toman amount" else null
        val memberIds = members.map { it.id }.toSet()
        val participantsError =
            if (participantIds.none { it in memberIds }) "Select at least one participant" else null
        return ExpenseValidationErrors(amount = amountError, participants = participantsError)
    }
}

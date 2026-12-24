package com.mse.expensesplit

import com.mse.expensesplit.data.ExpenseValidator
import com.mse.expensesplit.data.Member
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpenseValidatorTest {

    private val sara = Member(id = "sara", name = "Sara")
    private val ali = Member(id = "ali", name = "Ali")
    private val nima = Member(id = "nima", name = "Nima")
    private val members = listOf(sara, ali, nima)

    @Test
    fun validate_zeroAmount_returnsAmountError() {
        val errors = ExpenseValidator.validate(
            title = "Taxi",
            amountText = "0",
            payerId = sara.id,
            participantIds = listOf(ali.id, nima.id),
            members = members
        )
        assertNotNull(errors.amount)
    }

    @Test
    fun validate_emptyParticipants_returnsParticipantsError() {
        val errors = ExpenseValidator.validate(
            title = "Taxi",
            amountText = "90000",
            payerId = sara.id,
            participantIds = emptyList(),
            members = members
        )
        assertNotNull(errors.participants)
    }

    @Test
    fun validate_blankTitle_returnsTitleError() {
        val errors = ExpenseValidator.validate(
            title = "   ",
            amountText = "90000",
            payerId = sara.id,
            participantIds = listOf(ali.id, nima.id),
            members = members
        )
        assertNotNull(errors.title)
    }

    @Test
    fun validate_missingPayer_returnsPayerError() {
        val errors = ExpenseValidator.validate(
            title = "Taxi",
            amountText = "90000",
            payerId = null,
            participantIds = listOf(ali.id, nima.id),
            members = members
        )
        assertNotNull(errors.payer)
    }

    @Test
    fun validate_validExpense_isValid() {
        val errors = ExpenseValidator.validate(
            title = "Taxi",
            amountText = "90000",
            payerId = sara.id,
            participantIds = listOf(sara.id, ali.id, nima.id),
            members = members
        )
        assertTrue(errors.isValid)
    }
}

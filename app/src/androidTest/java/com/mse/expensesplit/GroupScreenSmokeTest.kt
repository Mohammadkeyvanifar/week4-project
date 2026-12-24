package com.mse.expensesplit

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mse.expensesplit.data.GroupStore
import com.mse.expensesplit.ui.screens.GroupScreen
import com.mse.expensesplit.ui.theme.ExpenseSplitTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Checks that the instrumented-test setup works and verifies incomplete-expense
 * validation on the group screen.
 */
@RunWith(AndroidJUnit4::class)
class GroupScreenSmokeTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun groupScreen_showsExpenseForm() {
        val group = GroupStore.createGroup("Trip")
        rule.setContent { ExpenseSplitTheme { GroupScreen(group.id) } }

        rule.onNodeWithTag("expenseTitle").assertIsDisplayed()
        rule.onNodeWithTag("receiptEmpty").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun groupScreen_incompleteExpense_showsErrorsAndKeepsReceiptEmpty() {
        val group = GroupStore.createGroup("Trip")
        GroupStore.addMember(group.id, "Sara")
        rule.setContent { ExpenseSplitTheme { GroupScreen(group.id) } }

        rule.onNodeWithTag("saveExpense").performScrollTo().performClick()

        rule.onNodeWithTag("titleError").performScrollTo().assertIsDisplayed()
        rule.onNodeWithTag("amountError").performScrollTo().assertIsDisplayed()
        rule.onNodeWithTag("payerError").performScrollTo().assertIsDisplayed()
        rule.onNodeWithTag("participantsError").performScrollTo().assertIsDisplayed()
        rule.onNodeWithTag("receiptEmpty").performScrollTo().assertIsDisplayed()
    }
}

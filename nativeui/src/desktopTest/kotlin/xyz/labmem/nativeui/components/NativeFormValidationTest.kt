package xyz.labmem.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class NativeFormValidationTest {
    @Test
    fun triggerValidationOnlyAppliesMatchingTriggeredRules() = runBlocking {
        val rules = listOf(
            NativeFormRule(required = true, message = "manual"),
            NativeFormRule(required = true, trigger = setOf(NativeFormTrigger.Blur), message = "blur"),
            NativeFormRule(required = true, trigger = setOf(NativeFormTrigger.Input), message = "input"),
        )

        val inputResult = validateNativeFormRules(
            value = "",
            path = "name",
            label = "Name",
            rules = rules,
            validateMessages = NativeFormValidateMessages(),
            trigger = NativeFormTrigger.Input,
            first = false,
            shouldRuleBeApplied = null,
        )
        val manualResult = validateNativeFormRules(
            value = "",
            path = "name",
            label = "Name",
            rules = rules,
            validateMessages = NativeFormValidateMessages(),
            trigger = null,
            first = false,
            shouldRuleBeApplied = null,
        )

        assertEquals(listOf("input"), inputResult.errors.map { it.message })
        assertEquals(listOf("manual", "blur", "input"), manualResult.errors.map { it.message })
    }

    @Test
    fun rulesSupportNativeUiConstraintSet() = runBlocking {
        val rules = listOf(
            NativeFormRule(len = 4, message = "len"),
            NativeFormRule(pattern = Regex("[a-z]+"), message = "pattern"),
            NativeFormRule(allowedValues = setOf("abcd"), message = "enum"),
            NativeFormRule(transform = { it?.toString()?.trim() }, min = 3, message = "transform-min"),
        )

        val result = validateNativeFormRules(
            value = "AB",
            path = "code",
            label = "Code",
            rules = rules,
            validateMessages = NativeFormValidateMessages(),
            trigger = null,
            first = false,
            shouldRuleBeApplied = null,
        )

        assertEquals(
            listOf("len", "pattern", "enum", "transform-min"),
            result.errors.map { it.message },
        )

        val blankResult = validateNativeFormRules(
            value = "  ",
            path = "code",
            label = "Code",
            rules = listOf(NativeFormRule(whitespace = true, message = "blank")),
            validateMessages = NativeFormValidateMessages(),
            trigger = null,
            first = false,
            shouldRuleBeApplied = null,
        )
        assertEquals(listOf("blank"), blankResult.errors.map { it.message })
    }

    @Test
    fun warningRulesAreSuppressedWhenAnErrorExists() = runBlocking {
        val result = validateNativeFormRules(
            value = "",
            path = "email",
            label = "Email",
            rules = listOf(
                NativeFormRule(required = true, message = "required"),
                NativeFormRule(required = true, level = NativeFormRuleLevel.Warning, message = "warning"),
            ),
            validateMessages = NativeFormValidateMessages(),
            trigger = null,
            first = false,
            shouldRuleBeApplied = null,
        )

        assertEquals(listOf("required"), result.errors.map { it.message })
        assertTrue(result.warnings.isEmpty())
    }
}

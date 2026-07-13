package xyz.labmem.compose.nativeui.components

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Regression tests for NativeForm validation rules and trigger handling.
 *
 * @author ltty
 */
class NativeFormValidationTest {
    @Test
    fun formItemsValidateConcurrentlyAndKeepRegistrationOrder() = runBlocking {
        val firstStarted = CompletableDeferred<Unit>()
        val secondStarted = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()

        val validation = async {
            validateNativeFormItemsConcurrently(
                listOf(
                    suspend {
                        firstStarted.complete(Unit)
                        release.await()
                        NativeFormValidationResult(
                            errors = listOf(
                                NativeFormValidationError("first", "First", "first", NativeFormRuleLevel.Error),
                            ),
                        )
                    },
                    suspend {
                        secondStarted.complete(Unit)
                        release.await()
                        NativeFormValidationResult(
                            warnings = listOf(
                                NativeFormValidationError("second", "Second", "second", NativeFormRuleLevel.Warning),
                            ),
                        )
                    },
                ),
            )
        }

        withTimeout(1_000L) {
            firstStarted.await()
            secondStarted.await()
        }
        release.complete(Unit)

        val result = validation.await()
        assertEquals(listOf("first"), result.errors.map { it.message })
        assertEquals(listOf("second"), result.warnings.map { it.message })
    }

    @Test
    fun asyncRulesRunConcurrentlyWhenFirstIsDisabled() = runBlocking {
        val firstStarted = CompletableDeferred<Unit>()
        val secondStarted = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        val validation = async {
            validateNativeFormRules(
                value = "value",
                path = "field",
                label = "Field",
                rules = listOf(
                    NativeFormRule(
                        asyncValidator = { _, _ ->
                            firstStarted.complete(Unit)
                            release.await()
                            "first"
                        },
                    ),
                    NativeFormRule(
                        asyncValidator = { _, _ ->
                            secondStarted.complete(Unit)
                            release.await()
                            "second"
                        },
                    ),
                ),
                validateMessages = NativeFormValidateMessages(),
                trigger = null,
                first = false,
                shouldRuleBeApplied = null,
            )
        }

        withTimeout(1_000L) {
            firstStarted.await()
            secondStarted.await()
        }
        release.complete(Unit)

        assertEquals(listOf("first", "second"), validation.await().errors.map { it.message })
    }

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
    fun shouldRuleBeAppliedRunsAfterTriggerFiltering() = runBlocking {
        val visitedKeys = mutableListOf<String?>()
        val rules = listOf(
            NativeFormRule(key = "manual", required = true, message = "manual"),
            NativeFormRule(key = "blur", required = true, trigger = setOf(NativeFormTrigger.Blur), message = "blur"),
            NativeFormRule(key = "input", required = true, trigger = setOf(NativeFormTrigger.Input), message = "input"),
        )

        val result = validateNativeFormRules(
            value = "",
            path = "name",
            label = "Name",
            rules = rules,
            validateMessages = NativeFormValidateMessages(),
            trigger = NativeFormTrigger.Input,
            first = false,
            shouldRuleBeApplied = { rule ->
                visitedKeys += rule.key
                true
            },
        )

        assertEquals(listOf<String?>("input"), visitedKeys)
        assertEquals(listOf("input"), result.errors.map { it.message })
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
    fun transformIsAppliedBeforeBuiltInAndCustomValidators() = runBlocking {
        val builtInResult = validateNativeFormRules(
            value = " ab ",
            path = "code",
            label = "Code",
            rules = listOf(
                NativeFormRule(
                    transform = { it?.toString()?.trim() },
                    len = 2,
                    message = "len",
                ),
            ),
            validateMessages = NativeFormValidateMessages(),
            trigger = null,
            first = false,
            shouldRuleBeApplied = null,
        )
        val customResult = validateNativeFormRules(
            value = " ok ",
            path = "code",
            label = "Code",
            rules = listOf(
                NativeFormRule(
                    transform = { it?.toString()?.trim() },
                    message = "custom",
                    validator = { _, value -> value == "ok" },
                ),
            ),
            validateMessages = NativeFormValidateMessages(),
            trigger = null,
            first = false,
            shouldRuleBeApplied = null,
        )

        assertTrue(builtInResult.valid)
        assertTrue(customResult.valid)
    }

    @Test
    fun firstStopsAfterFirstValidationIssue() = runBlocking {
        val result = validateNativeFormRules(
            value = "",
            path = "name",
            label = "Name",
            rules = listOf(
                NativeFormRule(required = true, message = "required"),
                NativeFormRule(required = true, message = "second"),
            ),
            validateMessages = NativeFormValidateMessages(),
            trigger = null,
            first = true,
            shouldRuleBeApplied = null,
        )

        assertEquals(listOf("required"), result.errors.map { it.message })
    }

    @Test
    fun errorRulesTakePrecedenceOverEarlierWarningsWhenFirstEnabled() = runBlocking {
        val result = validateNativeFormRules(
            value = "",
            path = "name",
            label = "Name",
            rules = listOf(
                NativeFormRule(required = true, level = NativeFormRuleLevel.Warning, message = "warning"),
                NativeFormRule(required = true, message = "error"),
            ),
            validateMessages = NativeFormValidateMessages(),
            trigger = null,
            first = true,
            shouldRuleBeApplied = null,
        )

        assertEquals(listOf("error"), result.errors.map { it.message })
        assertTrue(result.warnings.isEmpty())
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

    @Test
    fun warningRulesAreReturnedWhenNoErrorsExist() = runBlocking {
        val result = validateNativeFormRules(
            value = "18",
            path = "age",
            label = "Age",
            rules = listOf(
                NativeFormRule(
                    level = NativeFormRuleLevel.Warning,
                    message = "young",
                    validator = { _, value -> (value as String).toInt() >= 20 },
                ),
            ),
            validateMessages = NativeFormValidateMessages(),
            trigger = null,
            first = false,
            shouldRuleBeApplied = null,
        )

        assertTrue(result.errors.isEmpty())
        assertEquals(listOf("young"), result.warnings.map { it.message })
    }

    @Test
    fun requiredArrayRulesRejectEmptyTransferValue() = runBlocking {
        val rules = listOf(
            NativeFormRule(
                type = "array",
                required = true,
                trigger = setOf(NativeFormTrigger.Change),
                message = "请输入 transferValue",
            ),
        )

        val emptyResult = validateNativeFormRules(
            value = emptyList<Any>(),
            path = "transferValue",
            label = "Transfer",
            rules = rules,
            validateMessages = NativeFormValidateMessages(),
            trigger = NativeFormTrigger.Change,
            first = false,
            shouldRuleBeApplied = null,
        )
        val filledResult = validateNativeFormRules(
            value = listOf("groode"),
            path = "transferValue",
            label = "Transfer",
            rules = rules,
            validateMessages = NativeFormValidateMessages(),
            trigger = NativeFormTrigger.Change,
            first = false,
            shouldRuleBeApplied = null,
        )

        assertEquals(listOf("请输入 transferValue"), emptyResult.errors.map { it.message })
        assertTrue(filledResult.valid)
    }
}

package com.nileshgadgi.sparkstep

import com.nileshgadgi.sparkstep.data.TaskCategory
import com.nileshgadgi.sparkstep.data.TwoMinuteStarterSuggester
import org.junit.Assert.assertTrue
import org.junit.Test

class TwoMinuteStarterSuggesterTest {

    @Test
    fun keywordMatchProducesRelevantStarterStep() {
        val step = TwoMinuteStarterSuggester.suggest("Write quarterly report", TaskCategory.WORK)
        assertTrue(step.contains("3 rough bullet points"))
    }

    @Test
    fun keywordMatchIsCaseInsensitiveAcrossDomains() {
        assertTrue(TwoMinuteStarterSuggester.suggest("CLEAN kitchen counter", TaskCategory.PERSONAL).contains("2-minute timer"))
        assertTrue(TwoMinuteStarterSuggester.suggest("PAY electricity bill", TaskCategory.ERRANDS).contains("exact amount due"))
        assertTrue(TwoMinuteStarterSuggester.suggest("Morning RUN", TaskCategory.HEALTH).contains("water bottle"))
    }

    @Test
    fun fallbackUsesCategoryWhenTitleIsBlankOrGeneric() {
        assertTrue(TwoMinuteStarterSuggester.suggest("", TaskCategory.WORK).contains("relevant tab"))
        assertTrue(TwoMinuteStarterSuggester.suggest("Misc task", TaskCategory.ERRANDS).contains("keys or bag"))
        assertTrue(TwoMinuteStarterSuggester.suggest("Misc task", TaskCategory.LEARNING).contains("notebook"))
    }
}

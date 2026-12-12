package com.nileshgadgi.sparkstep.data

object TwoMinuteStarterSuggester {

    private data class KeywordRule(
        val keywords: List<String>,
        val suggestion: String
    )

    private val rules = listOf(
        KeywordRule(
            keywords = listOf("write", "draft", "report", "doc", "essay", "blog", "notes", "plan"),
            suggestion = "Open a blank note and write just 3 rough bullet points"
        ),
        KeywordRule(
            keywords = listOf("clean", "tidy", "organize", "desk", "room", "kitchen", "laundry"),
            suggestion = "Set a 2-minute timer and clear just one small surface"
        ),
        KeywordRule(
            keywords = listOf("study", "learn", "read", "course", "book", "chapter", "practice"),
            suggestion = "Open the material and skim only the first page or heading"
        ),
        KeywordRule(
            keywords = listOf("workout", "run", "gym", "walk", "stretch", "exercise", "yoga"),
            suggestion = "Put on your shoes and fill a water bottle"
        ),
        KeywordRule(
            keywords = listOf("email", "reply", "message", "call", "text", "follow up", "ping"),
            suggestion = "Open the thread and type a 1-sentence starter reply"
        ),
        KeywordRule(
            keywords = listOf("buy", "shop", "grocery", "groceries", "order", "market"),
            suggestion = "Jot down the top 3 items you need most"
        ),
        KeywordRule(
            keywords = listOf("code", "bug", "fix", "build", "feature", "review", "deploy"),
            suggestion = "Open the target file and leave a quick TODO on the next line"
        ),
        KeywordRule(
            keywords = listOf("pay", "bill", "tax", "bank", "budget", "invoice", "rent"),
            suggestion = "Open the bill or app and check only the exact amount due"
        )
    )

    fun suggest(title: String, category: TaskCategory): String {
        val normalized = title.trim().lowercase()
        if (normalized.isNotEmpty()) {
            rules.firstOrNull { rule ->
                rule.keywords.any { keyword -> normalized.contains(keyword) }
            }?.let { matched ->
                return matched.suggestion
            }
        }

        return when (category) {
            TaskCategory.WORK -> "Open the relevant tab and list the next single action"
            TaskCategory.HEALTH -> "Take 3 deep breaths and prepare what you need in 60 seconds"
            TaskCategory.ERRANDS -> "Grab your keys or bag and check what you need to bring"
            TaskCategory.LEARNING -> "Open your notebook and write 1 question you want answered"
            TaskCategory.PERSONAL -> "Spend just 2 minutes setting up the very first step"
        }
    }
}


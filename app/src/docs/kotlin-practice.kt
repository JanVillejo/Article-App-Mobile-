//categories: tech, news, else(lifestyle)

data class Article(
    val id: Long = 0,
    val category: String,
    val title: String,
    val author: String,
    val body: String,
    val createdAt: Long = System.currentTimeMillis(), //current date and time
)

fun articlesCategory(category: String): String = when (category.trim().lowercase()) {
    "tech" -> "Tech"
    "news" -> "News"
    else -> "Lifestyle"
}

fun articlesBy(category: String, list: List<Article>): List<Article> {
    val wanted = articlesCategory(category)
    return list.filter { articlesCategory(it.category) == wanted}
}

fun preview(body: String): String =
    if (body.length <= 80) body
    else body.take(80) + "…"

fun validateTitle(title: String?): String? = when {
    title.isNullOrBlank() -> "Title must not be empty."
    title.length > 80 -> "Title must not exceed more than 80 characters."
    else -> null
}

fun main() {
    val articles = listOf(
        Article(1, "Tech", "What Is the Open Web?", "Prototypr",
            "A working definition of an Open Web and what we can strive for to building an open and sustainable internet." ),
        Article(2, "Tech", "What is Code?", "Bloomberg Graphics",
            "If you’re not a professional programmer but you’ve ever used a computer, this article is for you – seriously.\n"),
        Article(3, "News", "Who Benefits from Pax Silica? UP Experts Weigh Its Opportunities and Costs", "Eunice Jean C. Patron",
            "Beyond its promises of technological advancement and economic growth, Pax Silica prompts a closer examination of how the initiative could shape Philippine society and affect ordinary Filipinos."),
        Article(4, "News", "What exactly is Pax Silica, and why is it sparking environmental concern?", "Melanie Uson",
            "While the project is expected to put the country on the map for emerging technologies, concerns are growing over what it could mean for the nation, with critics raising questions about its environmental, economic, and national security implications. Here's what you need to know about Pax Silica."),
        Article(5, "Lifestyle", "13 Daily Habits that Damage the Brain", "Dr. Rashita Narsaria",
            "The brain is probably the most important organ in our body and it deserves special care and attention to keep it active and functioning well. Here are thirteen daily habits, you must know that can cause damage to your brain."),
        Article(6, "Lifestyle", "7 Ways How Writing by Hand Improves Brain Power", "Shaun DMello",
            "Do you want to sharpen the way your brain works? Try writing by hand to sharpen your mind and increase your focus.")
    )

    println("Titles A-Z: ")
    articles.map { it.title }
        .sortedWith(String.CASE_INSENSITIVE_ORDER)
        .forEach { println("- $it" )}

    println("\nArticles per category: ")
    articles
        .groupBy { articlesCategory(it.category) }
        .forEach { (category, items) -> println("$category: ${items.size}") }

    println("\nPreview: ${preview(articles[0].body)}")
    println("Validate \"\": ${validateTitle("")}")
    println("Validate \"Hello\": ${validateTitle("Hello")}")
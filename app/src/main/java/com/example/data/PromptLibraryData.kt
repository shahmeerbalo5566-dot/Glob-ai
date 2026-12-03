package com.example.data

data class ReadyPrompt(
    val id: Int,
    val title: String,
    val category: String,
    val prompt: String
)

object PromptLibraryData {
    val categories: List<String> = listOf(
        "All",
        "Writing",
        "Coding",
        "Career & CV",
        "Cooking",
        "Learning",
        "Interview",
        "Creator & Business",
        "Productivity"
    )

    // 54 curated prompts — zero emojis
    val prompts: List<ReadyPrompt> = listOf(
        // Writing (7)
        ReadyPrompt(1, "Academic Essay Outline", "Writing", "Write a compelling, well-structured essay on the impact of artificial intelligence on modern education, with a strong thesis, 3 body arguments, counterargument, and conclusion."),
        ReadyPrompt(2, "Executive Email Polish", "Writing", "Rewrite my rough email into a polite, persuasive, executive-level message with a clear call to action: "),
        ReadyPrompt(3, "Storytelling Hook", "Writing", "Write an atmospheric opening scene for a futuristic mystery novel set in coastal Karachi during a monsoon storm."),
        ReadyPrompt(4, "Persuasive Speech", "Writing", "Write a 3-minute inspiring keynote speech on building resilience in an uncertain economy."),
        ReadyPrompt(5, "Blog Article Blueprint", "Writing", "Create an SEO-friendly, deeply engaging 1,200-word article on sustainable urban living with clear headings and takeaways."),
        ReadyPrompt(6, "Press Release Draft", "Writing", "Draft a crisp, journalistic press release announcing the launch of a new mobile productivity platform."),
        ReadyPrompt(7, "Proofread & Tighten", "Writing", "Proofread the following text for grammar, clarity, and conciseness, then explain the top 3 improvements made: "),

        // Coding (8)
        ReadyPrompt(8, "Kotlin Compose Screen", "Coding", "Write a clean, production-grade Jetpack Compose screen with a search bar, animated filter chips, and Material 3 cards."),
        ReadyPrompt(9, "REST API Architecture", "Coding", "Design a clean REST API structure for an e-commerce checkout service including endpoints, status codes, and validation rules."),
        ReadyPrompt(10, "Debug Stack Trace", "Coding", "Analyze this error and provide the root cause plus a step-by-step fix with corrected code: "),
        ReadyPrompt(11, "SQL Query Optimizer", "Coding", "Explain how to optimize a slow SQL query with millions of rows using composite indexes and query refactoring."),
        ReadyPrompt(12, "Python Automation Script", "Coding", "Write a clean Python script that organizes files in a folder by extension and date, with dry-run logging."),
        ReadyPrompt(13, "React + TypeScript Hook", "Coding", "Build a reusable TypeScript React custom hook for debounced search with cancellation and loading states."),
        ReadyPrompt(14, "System Design Interview", "Coding", "Walk me through designing a scalable real-time chat architecture supporting 10 million daily active users."),
        ReadyPrompt(15, "Unit Test Suite", "Coding", "Write comprehensive JUnit unit tests covering edge cases, empty inputs, and error recovery for a repository class."),

        // Career & CV (6)
        ReadyPrompt(16, "ATS-Ready Resume Builder", "Career & CV", "Help me create a modern, ATS-friendly CV tailored for a Software Developer role. Ask me 5 quick questions or draft a strong template with impact metrics."),
        ReadyPrompt(17, "Tailored Cover Letter", "Career & CV", "Write a concise, high-impact cover letter highlighting measurable achievements for a Senior Product Specialist position."),
        ReadyPrompt(18, "LinkedIn Headline & Bio", "Career & CV", "Craft 3 standout LinkedIn headlines and a compelling About summary for an ambitious tech graduate."),
        ReadyPrompt(19, "Salary Negotiation Script", "Career & CV", "Give me a respectful, confident script to negotiate a 15% higher compensation package after receiving a job offer."),
        ReadyPrompt(20, "Portfolio Case Study", "Career & CV", "Structure a crisp portfolio project case study covering Problem, Research, Architecture, Execution, and Impact."),
        ReadyPrompt(21, "90-Day Onboarding Plan", "Career & CV", "Create a practical 30-60-90 day success plan for starting a new leadership or engineering role."),

        // Cooking (7)
        ReadyPrompt(22, "Pakistani Chicken Karahi", "Cooking", "Give me an authentic restaurant-style Pakistani Chicken Karahi recipe with exact spice measurements, cooking times, and pro tips."),
        ReadyPrompt(23, "20-Minute Weeknight Pasta", "Cooking", "Share a fast, creamy garlic herb pasta recipe using pantry staples that takes under 20 minutes."),
        ReadyPrompt(24, "Healthy High-Protein Bowl", "Cooking", "Design a balanced high-protein meal prep bowl recipe with macro breakdown and dressing."),
        ReadyPrompt(25, "Fridge Leftover Chef", "Cooking", "I have eggs, tomatoes, onions, spinach, and rice. Suggest 3 creative recipes I can cook right now."),
        ReadyPrompt(26, "Crispy Smash Burger", "Cooking", "Teach me how to make an ultra-crispy diner-style smash burger with homemade special sauce."),
        ReadyPrompt(27, "Artisanal Chai Brew", "Cooking", "Give me a rich, spiced Kashmiri or Masala Chai recipe with temperature and steeping secrets."),
        ReadyPrompt(28, "No-Bake Dessert", "Cooking", "Give me an impressive, silky chocolate mousse or cheesecake recipe that requires zero oven baking."),

        // Learning (7)
        ReadyPrompt(29, "Feynman Concept Breakdown", "Learning", "Explain Quantum Computing or Neural Networks using the Feynman technique so a 14-year-old can truly grasp it."),
        ReadyPrompt(30, "Urdu to English Fluency", "Learning", "Give me 10 everyday professional English expressions with Urdu meanings and natural conversation examples."),
        ReadyPrompt(31, "Math Problem Solver", "Learning", "Explain step-by-step how to solve quadratic equations and verify the roots visually."),
        ReadyPrompt(32, "30-Day Coding Roadmap", "Learning", "Build a realistic 30-day beginner-to-intermediate roadmap to master Kotlin and Android Compose."),
        ReadyPrompt(33, "Active Recall Flashcards", "Learning", "Create 10 high-yield Q&A flashcards to master HTTP, REST, and Authentication concepts."),
        ReadyPrompt(34, "Arabic Vocabulary Builder", "Learning", "Teach me 15 essential Arabic conversational phrases with pronunciation guide and context."),
        ReadyPrompt(35, "Speed Reading Summary", "Learning", "Summarize the core frameworks of Atomic Habits into 7 actionable daily habits."),

        // Interview (6)
        ReadyPrompt(36, "Mock Behavioral Interview", "Interview", "Conduct a realistic behavioral interview using the STAR method. Ask me one tough question at a time and critique my answer."),
        ReadyPrompt(37, "Tell Me About Yourself", "Interview", "Craft a crisp 60-second 'Tell me about yourself' pitch for an engineering or product interview."),
        ReadyPrompt(38, "Android Senior Screening", "Interview", "Ask me 5 deep Android Jetpack Compose, Coroutines, and StateFlow interview questions one by one."),
        ReadyPrompt(39, "Weakness Reframe", "Interview", "Help me answer 'What is your biggest weakness?' honestly while showing growth and self-awareness."),
        ReadyPrompt(40, "Smart Questions to Ask", "Interview", "Give me 6 insightful questions to ask the hiring manager at the end of a final-round interview."),
        ReadyPrompt(41, "Case Study Walkthrough", "Interview", "Give me a product management estimation and prioritization case question and coach me through my thinking."),

        // Creator & Business (7)
        ReadyPrompt(42, "Viral YouTube Hook & Script", "Creator & Business", "Write a gripping 30-second YouTube video intro hook and structured 8-minute retention script for a tech review."),
        ReadyPrompt(43, "Thumbnail Concept Lab", "Creator & Business", "Give me 5 high-CTR YouTube thumbnail visual concepts and 3-word text overlays for a productivity video."),
        ReadyPrompt(44, "SaaS Startup Idea Validator", "Creator & Business", "Critique a micro-SaaS startup idea: identify target customer pain, pricing model, distribution channel, and biggest risk."),
        ReadyPrompt(45, "Cold Outreach DM", "Creator & Business", "Write a non-spammy, value-first cold outreach message to land freelance design or development clients."),
        ReadyPrompt(46, "Content Calendar Week", "Creator & Business", "Build a 7-day multi-platform content calendar for a personal brand in AI and tech."),
        ReadyPrompt(47, "Landing Page Copy", "Creator & Business", "Write conversion-focused hero headline, subheadline, 3 benefit blocks, and FAQ for a mobile app landing page."),
        ReadyPrompt(48, "Competitor SWOT Analysis", "Creator & Business", "Perform a structured SWOT analysis framework for launching a local food delivery brand."),

        // Productivity (6)
        ReadyPrompt(49, "Deep Work Daily Schedule", "Productivity", "Design a distraction-free daily time-blocking schedule balancing 4 hours of deep work, meetings, and rest."),
        ReadyPrompt(50, "Decision Matrix", "Productivity", "Build a weighted pros-and-cons decision matrix to choose between two career or business paths."),
        ReadyPrompt(51, "Weekly Review Template", "Productivity", "Give me a 15-minute Sunday weekly review template covering wins, bottlenecks, and top 3 priorities."),
        ReadyPrompt(52, "Meeting Notes to Actions", "Productivity", "Convert messy meeting notes into clear Decisions, Action Items with owners, and Open Questions: "),
        ReadyPrompt(53, "Beat Procrastination Plan", "Productivity", "I am feeling overwhelmed by a big project. Break it into 5 tiny 15-minute starter steps I can begin right now."),
        ReadyPrompt(54, "Travel Itinerary Builder", "Productivity", "Plan a crisp 4-day balanced itinerary for visiting Northern Pakistan (Hunza & Skardu) with logistics and food spots.")
    )
}

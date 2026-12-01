package com.example.data.seed

import com.example.data.local.BadgeEntity
import com.example.data.local.BookSummaryEntity
import com.example.data.local.MotivationCardEntity
import com.example.data.local.MotivationCategory
import com.example.data.local.QuestCategory
import com.example.data.local.QuestEntity

data class AssessmentAnswers(
    val userName: String = "",
    val primaryGoal: String = "Build Unbreakable Discipline",
    val lifestyleRhythm: String = "Busy Professional",
    val sleepTargetHours: Float = 7.5f,
    val fitnessLevel: String = "Moderate",
    val disciplineChallenge: String = "Mindless Scrolling",
    val productivityFocus: String = "Deep Work Blocks"
)

data class GeneratedProgram(
    val quests: List<QuestEntity>,
    val recommendedCalorieGoal: Int,
    val recommendedHydrationMl: Int,
    val recommendedSleepHours: Float,
    val recommendedScreenTimeMin: Int,
    val recommendedFocusMin: Int
)

object SeedCatalog {

    fun generatePersonalizedProgram(answers: AssessmentAnswers): GeneratedProgram {
        val quests = mutableListOf<QuestEntity>()
        var order = 0

        // Core Anchor Quests tailored to goals & challenges
        when (answers.primaryGoal) {
            "Peak Fitness & Energy" -> {
                quests += QuestEntity(
                    title = "45-Minute Strength or Cardio Session",
                    description = "Move intentionally every day—no zero days.",
                    category = QuestCategory.BODY.name,
                    xpReward = 70,
                    sortOrder = order++
                )
                quests += QuestEntity(
                    title = "Hit Clean Protein & Calorie Target",
                    description = "Log meals honestly inside the Calorie Tracker.",
                    category = QuestCategory.BODY.name,
                    xpReward = 45,
                    sortOrder = order++
                )
            }
            "Laser Focus & Career Mastery" -> {
                quests += QuestEntity(
                    title = "90 Minutes Uninterrupted Deep Work",
                    description = "Phone in another room; use the Pomodoro Focus Timer.",
                    category = QuestCategory.PRODUCTIVITY.name,
                    xpReward = 75,
                    sortOrder = order++
                )
                quests += QuestEntity(
                    title = "Plan Top 3 Priorities Night Before",
                    description = "Start the morning executing rather than reacting.",
                    category = QuestCategory.PRODUCTIVITY.name,
                    xpReward = 40,
                    sortOrder = order++
                )
            }
            "Mental Clarity & Calm" -> {
                quests += QuestEntity(
                    title = "10-Minute Guided Breathwork or Stillness",
                    description = "Use the Meditation Guide to anchor nervous system calm.",
                    category = QuestCategory.MIND.name,
                    xpReward = 55,
                    sortOrder = order++
                )
                quests += QuestEntity(
                    title = "Evening Reflection & Gratitude Journal",
                    description = "Capture one win, one lesson, and one gratitude.",
                    category = QuestCategory.MIND.name,
                    xpReward = 45,
                    sortOrder = order++
                )
            }
            else -> { // Build Unbreakable Discipline
                quests += QuestEntity(
                    title = "Morning Cold Focus Ritual (No Phone 45m)",
                    description = "Win the first 45 minutes of the day without feeds.",
                    category = QuestCategory.DISCIPLINE.name,
                    xpReward = 65,
                    sortOrder = order++
                )
                quests += QuestEntity(
                    title = "Complete 50-Minute Focus Sprint",
                    description = "Execute one high-leverage task before midday.",
                    category = QuestCategory.PRODUCTIVITY.name,
                    xpReward = 60,
                    sortOrder = order++
                )
            }
        }

        // Fitness Baseline Quest
        val workoutTitle = when (answers.fitnessLevel) {
            "Beginner" -> "20-Minute Brisk Walk or Mobility Flow"
            "Athlete" -> "60-Minute High-Output Training Session"
            else -> "35-Minute Resistance or Conditioning Workout"
        }
        if (quests.none { it.category == QuestCategory.BODY.name }) {
            quests += QuestEntity(
                title = workoutTitle,
                description = "Keep promises to your body even when motivation dips.",
                category = QuestCategory.BODY.name,
                xpReward = 60,
                sortOrder = order++
            )
        }

        // Discipline Challenge Quest
        val disciplineQuest = when (answers.disciplineChallenge) {
            "Mindless Scrolling" -> QuestEntity(
                title = "Stay Under Screen-Time Budget",
                description = "Keep leisure scrolling locked and track urges in Dopamine Detox.",
                category = QuestCategory.DISCIPLINE.name,
                xpReward = 55,
                sortOrder = order++
            )
            "Procrastination" -> QuestEntity(
                title = "Eat the Frog Within 2 Hours of Waking",
                description = "Finish your hardest avoided task first.",
                category = QuestCategory.PRODUCTIVITY.name,
                xpReward = 65,
                sortOrder = order++
            )
            "Inconsistent Routine" -> QuestEntity(
                title = "Execute Morning & Evening Anchor Stack",
                description = "Same wake time, hydration, and evening wind-down.",
                category = QuestCategory.DISCIPLINE.name,
                xpReward = 55,
                sortOrder = order++
            )
            else -> QuestEntity(
                title = "Zero Sugar & Impulse Snacking",
                description = "Fuel intentionally and log resisted cravings.",
                category = QuestCategory.DISCIPLINE.name,
                xpReward = 55,
                sortOrder = order++
            )
        }
        quests += disciplineQuest

        // Sleep Quest
        quests += QuestEntity(
            title = "Sleep ${answers.sleepTargetHours}h & Screens Off 30m Prior",
            description = "Log bedtime and morning energy in the Sleep Logger.",
            category = QuestCategory.SLEEP.name,
            xpReward = 50,
            sortOrder = order++
        )

        // Hydration & Reading anchor
        quests += QuestEntity(
            title = "Drink 2.5L Water & Read 10 Pages",
            description = "Track hydration and study one Book Summary insight.",
            category = QuestCategory.MIND.name,
            xpReward = 45,
            sortOrder = order++
        )

        val calories = when (answers.fitnessLevel) {
            "Beginner" -> 2100
            "Athlete" -> 2700
            else -> 2300
        }
        val hydration = when (answers.fitnessLevel) {
            "Athlete" -> 3250
            "Beginner" -> 2250
            else -> 2750
        }
        val screenLimit = when (answers.disciplineChallenge) {
            "Mindless Scrolling" -> 90
            else -> 120
        }
        val focusMin = when (answers.productivityFocus) {
            "Deep Work Blocks" -> 90
            "Creative Output" -> 60
            else -> 50
        }

        return GeneratedProgram(
            quests = quests,
            recommendedCalorieGoal = calories,
            recommendedHydrationMl = hydration,
            recommendedSleepHours = answers.sleepTargetHours,
            recommendedScreenTimeMin = screenLimit,
            recommendedFocusMin = focusMin
        )
    }

    fun initialBadges(): List<BadgeEntity> = listOf(
        BadgeEntity(
            id = "badge_first_spark",
            title = "First Ember",
            description = "Complete your first daily quest on Mayank's track.",
            category = "Milestone",
            xpBonus = 50,
            requirementType = "COMPLETIONS_TOTAL",
            targetValue = 1
        ),
        BadgeEntity(
            id = "badge_day_3",
            title = "Three-Day Pulse",
            description = "Maintain a 3-day consecutive completion streak.",
            category = "Streak",
            xpBonus = 75,
            requirementType = "STREAK",
            targetValue = 3
        ),
        BadgeEntity(
            id = "badge_day_7",
            title = "Iron Week",
            description = "Hold a full 7-day discipline streak without breaking.",
            category = "Streak",
            xpBonus = 150,
            requirementType = "STREAK",
            targetValue = 7
        ),
        BadgeEntity(
            id = "badge_day_21",
            title = "Neural Groove",
            description = "Reach a 21-day streak—discipline becomes automatic.",
            category = "Streak",
            xpBonus = 300,
            requirementType = "STREAK",
            targetValue = 21
        ),
        BadgeEntity(
            id = "badge_day_30",
            title = "Obsidian Month",
            description = "Complete 30 full days of your 66-day reset.",
            category = "Milestone",
            xpBonus = 400,
            requirementType = "DAYS_COMPLETED",
            targetValue = 30
        ),
        BadgeEntity(
            id = "badge_day_45",
            title = "Temple Ascent",
            description = "Cross Day 45 with unwavering consistency.",
            category = "Milestone",
            xpBonus = 500,
            requirementType = "DAYS_COMPLETED",
            targetValue = 45
        ),
        BadgeEntity(
            id = "badge_day_66",
            title = "Mayan Ascendant",
            description = "Finish all 66 days of Mayank's track.",
            category = "Legend",
            xpBonus = 1000,
            requirementType = "DAYS_COMPLETED",
            targetValue = 66
        ),
        BadgeEntity(
            id = "badge_xp_500",
            title = "Gold Initiate",
            description = "Accumulate 500 lifetime XP.",
            category = "Mastery",
            xpBonus = 75,
            requirementType = "XP",
            targetValue = 500
        ),
        BadgeEntity(
            id = "badge_xp_2500",
            title = "Sovereign Builder",
            description = "Accumulate 2,500 lifetime XP.",
            category = "Mastery",
            xpBonus = 250,
            requirementType = "XP",
            targetValue = 2500
        ),
        BadgeEntity(
            id = "badge_focus_5",
            title = "Deep Work Monk",
            description = "Complete 5 Focus/Pomodoro sessions.",
            category = "Tools",
            xpBonus = 120,
            requirementType = "FOCUS_SESSIONS",
            targetValue = 5
        ),
        BadgeEntity(
            id = "badge_meditation_5",
            title = "Stillness Seeker",
            description = "Complete 5 guided meditation or breathwork sessions.",
            category = "Tools",
            xpBonus = 120,
            requirementType = "MEDITATION_SESSIONS",
            targetValue = 5
        ),
        BadgeEntity(
            id = "badge_detox_5",
            title = "Trigger Master",
            description = "Log and resist 5 dopamine triggers.",
            category = "Tools",
            xpBonus = 150,
            requirementType = "TRIGGERS_RESISTED",
            targetValue = 5
        )
    )

    fun initialMotivationCards(): List<MotivationCardEntity> = listOf(
        // CONFIDENCE
        MotivationCardEntity(
            id = "card_conf_1",
            category = MotivationCategory.CONFIDENCE.name,
            quote = "Self-trust is not affirmed in the mirror; it is forged every time you keep a difficult promise to yourself.",
            author = "Mayan's Codex",
            reflectionPrompt = "Which small promise will prove your reliability today?"
        ),
        MotivationCardEntity(
            id = "card_conf_2",
            category = MotivationCategory.CONFIDENCE.name,
            quote = "Action cures hesitation. Move first, refine in motion, and let competence silence doubt.",
            author = "David J. Schwartz (Adapted)",
            reflectionPrompt = "What task have you been overthinking that takes 5 minutes to start?"
        ),
        MotivationCardEntity(
            id = "card_conf_3",
            category = MotivationCategory.CONFIDENCE.name,
            quote = "You do not rise to the level of your hopes; you stand on the foundation of your daily standards.",
            author = "Mayan's Codex",
            reflectionPrompt = "Raise one baseline standard by 10% before tonight."
        ),
        MotivationCardEntity(
            id = "card_conf_4",
            category = MotivationCategory.CONFIDENCE.name,
            quote = "Stand tall in rooms where you are still learning—curiosity paired with preparation is unbeatable.",
            author = "Seneca (Inspired)",
            reflectionPrompt = "Where can you show quiet composure today?"
        ),
        MotivationCardEntity(
            id = "card_conf_5",
            category = MotivationCategory.CONFIDENCE.name,
            quote = "Confidence is the receipt for effort already deposited when nobody was watching.",
            author = "Mayan's Codex",
            reflectionPrompt = "Name one unseen deposit you are making this week."
        ),

        // DISCIPLINE
        MotivationCardEntity(
            id = "card_disc_1",
            category = MotivationCategory.DISCIPLINE.name,
            quote = "Discipline is choosing between what you want right now and what you want most over the next 66 days.",
            author = "Mayan's Codex",
            reflectionPrompt = "What short-term impulse are you trading for long-term freedom today?"
        ),
        MotivationCardEntity(
            id = "card_disc_2",
            category = MotivationCategory.DISCIPLINE.name,
            quote = "Never negotiate with a mood at 6:00 AM. Execute the plan written by your clearest self.",
            author = "Mayan's Codex",
            reflectionPrompt = "Lock in tomorrow's first 30 minutes tonight."
        ),
        MotivationCardEntity(
            id = "card_disc_3",
            category = MotivationCategory.DISCIPLINE.name,
            quote = "We are what we repeatedly do. Excellence, then, is not an act, but a system of non-negotiables.",
            author = "Will Durant",
            reflectionPrompt = "Which daily quest is your non-negotiable anchor?"
        ),
        MotivationCardEntity(
            id = "card_disc_4",
            category = MotivationCategory.DISCIPLINE.name,
            quote = "The pain of discipline weighs ounces; the regret of drift weighs tons.",
            author = "Jim Rohn",
            reflectionPrompt = "Do the uncomfortable rep right now rather than carrying it all evening."
        ),
        MotivationCardEntity(
            id = "card_disc_5",
            category = MotivationCategory.DISCIPLINE.name,
            quote = "Protect your streak not out of perfectionism, but to prove to your nervous system that quitting is off the table.",
            author = "Mayan's Codex",
            reflectionPrompt = "If today feels heavy, scale the intensity—never zero out."
        ),

        // STRENGTH
        MotivationCardEntity(
            id = "card_str_1",
            category = MotivationCategory.STRENGTH.name,
            quote = "Strength does not arrive when life gets easy; it reveals itself the moment you refuse to fold under friction.",
            author = "Epictetus (Inspired)",
            reflectionPrompt = "What obstacle today is actually your training weight?"
        ),
        MotivationCardEntity(
            id = "card_str_2",
            category = MotivationCategory.STRENGTH.name,
            quote = "Train the body to obey the mind so the mind never surrenders to comfort.",
            author = "Mayan's Codex",
            reflectionPrompt = "Push one extra set or 10 extra minutes on your movement quest."
        ),
        MotivationCardEntity(
            id = "card_str_3",
            category = MotivationCategory.STRENGTH.name,
            quote = "Calmness under pressure is the highest form of physical and mental power.",
            author = "Marcus Aurelius (Inspired)",
            reflectionPrompt = "Take four slow breaths before responding to your next stressor."
        ),
        MotivationCardEntity(
            id = "card_str_4",
            category = MotivationCategory.STRENGTH.name,
            quote = "Endurance is built in the quiet middle—around Day 22, when the novelty fades and character takes over.",
            author = "Mayan's Codex",
            reflectionPrompt = "Remember why you started Day 1."
        ),
        MotivationCardEntity(
            id = "card_str_5",
            category = MotivationCategory.STRENGTH.name,
            quote = "Recover like an athlete: deep sleep, clean fuel, and relentless consistency.",
            author = "Mayan's Codex",
            reflectionPrompt = "Protect your sleep window tonight like a championship match."
        ),

        // WISDOM
        MotivationCardEntity(
            id = "card_wis_1",
            category = MotivationCategory.WISDOM.name,
            quote = "It is not that we have a short time to live, but that we waste much of it on things we never truly chose.",
            author = "Seneca",
            reflectionPrompt = "Cut one low-value habit that steals your evening."
        ),
        MotivationCardEntity(
            id = "card_wis_2",
            category = MotivationCategory.WISDOM.name,
            quote = "Master your environment and willpower becomes optional. Design friction for distractions and zero friction for good habits.",
            author = "Mayan's Codex",
            reflectionPrompt = "Put one distraction app or device out of arm's reach."
        ),
        MotivationCardEntity(
            id = "card_wis_3",
            category = MotivationCategory.WISDOM.name,
            quote = "Measure your life by inputs you control today, not outcomes delayed by weeks.",
            author = "Mayan's Codex",
            reflectionPrompt = "Focus 100% on today's checklist."
        ),
        MotivationCardEntity(
            id = "card_wis_4",
            category = MotivationCategory.WISDOM.name,
            quote = "When a trigger appears, pause for ten seconds between stimulus and response. Freedom lives inside that pause.",
            author = "Viktor Frankl (Inspired)",
            reflectionPrompt = "Log your next urge in the Dopamine Detox tool before acting."
        ),
        MotivationCardEntity(
            id = "card_wis_5",
            category = MotivationCategory.WISDOM.name,
            quote = "A setback is data, not identity. Adjust the lever and step back onto the track.",
            author = "Mayan's Codex",
            reflectionPrompt = "What lesson did yesterday teach you?"
        ),

        // FOCUS
        MotivationCardEntity(
            id = "card_foc_1",
            category = MotivationCategory.FOCUS.name,
            quote = "Attention is your scarcest currency. Every notification is an unapproved withdrawal.",
            author = "Mayan's Codex",
            reflectionPrompt = "Silence non-human notifications for your next focus sprint."
        ),
        MotivationCardEntity(
            id = "card_foc_2",
            category = MotivationCategory.FOCUS.name,
            quote = "One hour of undivided concentration outperforms six hours of fragmented multitasking.",
            author = "Cal Newport (Inspired)",
            reflectionPrompt = "Start a 25- or 50-minute Pomodoro block right now."
        ),
        MotivationCardEntity(
            id = "card_foc_3",
            category = MotivationCategory.FOCUS.name,
            quote = "Clarity precedes speed. Know the single target before you pull the bowstring.",
            author = "Mayan's Codex",
            reflectionPrompt = "Write down the single deliverable for your next work session."
        ),
        MotivationCardEntity(
            id = "card_foc_4",
            category = MotivationCategory.FOCUS.name,
            quote = "Boredom is the doorway to deep flow—resist reaching for the screen during idle moments.",
            author = "Mayan's Codex",
            reflectionPrompt = "Wait in line or ride today without opening social feeds."
        ),
        MotivationCardEntity(
            id = "card_foc_5",
            category = MotivationCategory.FOCUS.name,
            quote = "Finish what you open. Half-completed tabs drain mental RAM all day.",
            author = "Mayan's Codex",
            reflectionPrompt = "Close everything except your primary quest until done."
        )
    )

    fun initialBookSummaries(): List<BookSummaryEntity> = listOf(
        BookSummaryEntity(
            id = "book_atomic_habits",
            title = "Tiny Gains, Compound Systems",
            author = "Inspired by James Clear",
            category = "Habit Architecture",
            readMinutes = 4,
            coreThesis = "Lasting transformation rarely comes from heroic bursts; it comes from making 1% improvements automatic through cue, craving, response, and reward.",
            keyTakeaways = "Build identity-based habits ('I am someone who never misses workouts') rather than outcome-only goals.||Make good cues obvious in your physical space and hide friction-free distractions.||Use the 2-Minute Rule to start even on low-energy days so the streak stays alive.||Never miss twice in a row—one slip is an accident, two begins a new habit.",
            actionRule = "Pick one quest and stage everything needed for it the night before."
        ),
        BookSummaryEntity(
            id = "book_deep_work",
            title = "The Deep Focus Fortress",
            author = "Inspired by Cal Newport",
            category = "Productivity",
            readMinutes = 5,
            coreThesis = "In an economy flooded by shallow pings, the ability to concentrate without distraction on cognitively demanding work is a rare superpower.",
            keyTakeaways = "Schedule fixed deep-work blocks on your calendar like unbreakable appointments.||Treat attention residue seriously—checking messages 'just for a second' ruins the next 20 minutes.||Embrace productive boredom away from screens to strengthen your attention muscle.||End your workday with a crisp shutdown ritual so your mind recovers fully.",
            actionRule = "Run two 50-minute Pomodoro sprints before opening any messaging or social feed."
        ),
        BookSummaryEntity(
            id = "book_cant_hurt_me",
            title = "Callousing the Mind",
            author = "Inspired by David Goggins",
            category = "Mental Toughness",
            readMinutes = 4,
            coreThesis = "Most people stop at 40% of their true capacity when discomfort hits; deliberately seeking controlled friction expands your mental ceiling.",
            keyTakeaways = "Keep an 'Accountability Mirror'—state the blunt truth about where you are slipping and what needs fixing.||When your mind begs to quit, invoke the 40% Rule and push for just one more round.||Use past hardships and victories as fuel in your mental 'Cookie Jar' during tough days.||Consistency in mundane daily discipline beats dramatic once-a-year speeches.",
            actionRule = "Choose one uncomfortable task today and finish it without complaining."
        ),
        BookSummaryEntity(
            id = "book_meditations",
            title = "The Inner Citadel",
            author = "Inspired by Marcus Aurelius",
            category = "Stoic Philosophy",
            readMinutes = 5,
            coreThesis = "External events cannot disturb your peace unless your own judgment grants them permission; mastery begins with ruling your perceptions and reactions.",
            keyTakeaways = "Separate every situation into what is within your control (effort, integrity, response) and what is not.||Meet morning friction calmly—expect distractions and meet them with patience and steadiness.||Turn obstacles into raw material: delays teach composure, setbacks reveal strategy flaws.||Review your actions each evening without harshness, asking what can be sharper tomorrow.",
            actionRule = "Complete an Evening Reflection entry noting one thing you controlled well today."
        ),
        BookSummaryEntity(
            id = "book_why_we_sleep",
            title = "The Architecture of Sleep",
            author = "Inspired by Matthew Walker",
            category = "Recovery & Biology",
            readMinutes = 4,
            coreThesis = "Sleep is not lost productivity—it is the biological foundation that restores memory, willpower, hormone balance, and metabolic health.",
            keyTakeaways = "Keep a consistent wake and bedtime within a 30-minute window even on weekends.||Dim overhead lights and drop screens 45 minutes before bed to protect melatonin onset.||Cut caffeine at least 8–10 hours before bedtime so deep slow-wave sleep isn't blunted.||Cool, dark rooms dramatically improve sleep continuity and morning energy.",
            actionRule = "Log your bedtime, duration, and morning energy for 7 consecutive days."
        ),
        BookSummaryEntity(
            id = "book_dopamine_nation",
            title = "Resetting the Reward Pathway",
            author = "Inspired by Anna Lembke",
            category = "Digital Minimalism",
            readMinutes = 5,
            coreThesis = "Chronic exposure to cheap, high-stimulation digital rewards tips the brain's pleasure-pain balance toward anxiety and low motivation; voluntary abstinence restores baseline joy.",
            keyTakeaways = "Notice how cheap dopamine spikes (infinite feeds, sugar, hyper-novelty) leave an aftertaste of restlessness.||A deliberate 24-hour to 30-day fast from a top trigger recalibrates natural drive.||Replace mindless scrolling triggers with active effort—walking, cold water, reading, or creation.||Bind distractions using time locks and physical distance rather than relying on raw willpower.",
            actionRule = "Log every urge in the Dopamine Detox tool and ride it out for 10 minutes with a healthy swap."
        ),
        BookSummaryEntity(
            id = "book_essentialism",
            title = "The Disciplined Pursuit of Less",
            author = "Inspired by Greg McKeown",
            category = "Strategy",
            readMinutes = 4,
            coreThesis = "Doing everything poorly dilutes your life force; saying an intentional 'no' to trivial many unlocks breakthroughs on the vital few.",
            keyTakeaways = "If it isn't a clear 'Hell Yes', treat it as a polite 'No' to protect your 66-day bandwidth.||Create buffer time between commitments so unexpected friction doesn't derail your routine.||Identify the single bottleneck slowing down your goal and remove it first.||Routine turns high-value priorities into effortless daily defaults.",
            actionRule = "Audit your quests and pause anything that does not serve your core 66-day reset."
        ),
        BookSummaryEntity(
            id = "book_mindset",
            title = "Growth Over Fixed Labels",
            author = "Inspired by Carol Dweck",
            category = "Psychology",
            readMinutes = 4,
            coreThesis = "Believing abilities are fixed turns mistakes into verdicts; viewing skills as trainable turns every stumble into tactical feedback.",
            keyTakeaways = "Replace 'I failed' with 'I am building the rep I haven't mastered yet.'||Praise process, strategy, and persistence rather than effortless talent.||Seek challenges slightly above your current skill level where real neural adaptation occurs.||Track effort streaks visibly so your brain sees undeniable proof of growth.",
            actionRule = "Write down one skill you struggled with this week and one deliberate practice step for tomorrow."
        )
    )
}

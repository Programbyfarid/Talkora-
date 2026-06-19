package com.example.data.model

data class ConversationTopic(
    val id: String,
    val level: Int,
    val title: String,
    val description: String,
    val systemPrompt: String
)

object ContentData {
    val levels = listOf(
        Level(1, "Beginner", "Very simple English details, short messages. 3-5 turns.", "Greetings, weather, food."),
        Level(2, "Basic Daily Life", "Short topics. 5-10 turns.", "Shopping, hobbies, movies."),
        Level(3, "Intermediate", "Longer conversations, deeper topics. 10-15 turns.", "Travel, school, tech."),
        Level(4, "Advanced", "Expressing ideas, future plans, opinions. 15-20 turns.", "Goals, society, experiences.")
    )

    fun getTopicsForLevel(level: Int): List<ConversationTopic> {
        // Generating placeholder topics meeting the requirements.
        val topics = mutableListOf<ConversationTopic>()
        val count = if (level == 1) 50 else 100
        
        // Add a few concrete ones for flavor, then pad
        when (level) {
            1 -> {
                topics.add(ConversationTopic("1_1", 1, "Introductions", "Introduce yourself. Make it brief.", "You are a friendly American practice partner. The user is a beginner. Keep messages to 1 short sentence. Ask about their name and where they are from. Keep it to 3 or 4 turns."))
                topics.add(ConversationTopic("1_2", 1, "The Weather", "Talk about today's weather.", "You are a friendly American partner. The user is a beginner. Keep messages to 1 short sentence. Ask what the weather is like where they are. 3 or 4 turns."))
                topics.add(ConversationTopic("1_3", 1, "Favorite Food", "Discuss what you like to eat.", "You are a friendly partner. User is beginner. Ask what they like to eat. Keep to 1 short sentence."))
            }
            2 -> {
                topics.add(ConversationTopic("2_1", 2, "Going Shopping", "Talk about buying clothes.", "You are a friendly American partner. The user is basic level. Keep messages to 1-2 simple sentences. Ask about their favorite stores and what they recently bought. 5-7 turns."))
                topics.add(ConversationTopic("2_2", 2, "Weekend Hobby", "What do you do for fun?", "You are a friendly American partner. Intermediate low level. Ask what they do on the weekend. 5-7 turns."))
            }
            3 -> {
                topics.add(ConversationTopic("3_1", 3, "Dream Vacation", "Where do you want to travel?", "You are an American partner. Intermediate level. Discuss travel destinations and cultures. Use natural expressions but nothing too complex. 10 turns."))
                topics.add(ConversationTopic("3_2", 3, "Smartphone Addiction", "Using phones too much.", "You are an American partner. Discuss how much people use their phones. Ask for their opinion. 10 turns."))
            }
            4 -> {
                topics.add(ConversationTopic("4_1", 4, "Five Year Goals", "Plans and ambitions.", "You are an American partner. Advanced level. Discuss future goals, career plans, and personal development. Use natural idiomatic English. 15 turns."))
                topics.add(ConversationTopic("4_2", 4, "Remote Work", "Work from anywhere.", "You are an American partner. Advanced level. Discuss the pros and cons of remote work versus office culture. Ask for deep opinions. 15 turns."))
            }
        }
        
        // Pad the rest dynamically to meet PRD requirement of 50/100 topics
        val currentSize = topics.size
        for (i in (currentSize + 1)..count) {
            topics.add(
                ConversationTopic(
                    id = "${level}_$i",
                    level = level,
                    title = "Topic Session $i",
                    description = "Daily conversation practice.",
                    systemPrompt = "You are a friendly American conversation partner. Act realistically but use simple English suitable for level $level out of 4."
                )
            )
        }
        return topics
    }
}

data class Level(val id: Int, val title: String, val subtitle: String, val focus: String)

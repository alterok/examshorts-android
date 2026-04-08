package com.examshorts.android.core.ui

import com.examshorts.android.filter.domain.model.Catalog
import com.examshorts.android.feed.domain.model.Category
import com.examshorts.android.feed.domain.model.Course
import com.examshorts.android.feed.domain.model.Difficulty
import com.examshorts.android.feed.domain.model.Question
import com.examshorts.android.feed.domain.model.QuestionAttempt
import com.examshorts.android.feed.domain.model.QuestionOption
import com.examshorts.android.feed.domain.model.Subject
import com.examshorts.android.feed.domain.model.Topic

object PreviewData {
    val sampleQuestions: List<Question> = listOf(
        Question(
            questionId = 101,
            text = "Which data structure uses FIFO order?",
            imageUrl = null,
            solvingTimeSec = 45,
            difficulty = Difficulty.EASY,
            explanation = "Queue uses First-In-First-Out order.",
            options = listOf(
                QuestionOption(id = 1, text = "Stack", isCorrect = false),
                QuestionOption(id = 2, text = "Queue", isCorrect = true),
                QuestionOption(id = 3, text = "Tree", isCorrect = false),
                QuestionOption(id = 4, text = "Graph", isCorrect = false),
            ),
            topics = listOf(
                Topic(
                    id = 123,
                    subjectId = 234,
                    name = "Topic A",
                    description = "Topic A Description",
                    displayOrder = 2
                )
            ),
            subjectName = "C++",
            categoryName = "College",
            courseName = "Programming",
            attempt = QuestionAttempt(101, 1, false, System.currentTimeMillis())
        ),
        Question(
            questionId = 102,
            text = "What does JVM stand for?",
            imageUrl = null,
            solvingTimeSec = 30,
            difficulty = Difficulty.EASY,
            explanation = "JVM stands for Java Virtual Machine.",
            options = listOf(
                QuestionOption(id = 5, text = "Java Visual Model", isCorrect = false),
                QuestionOption(id = 6, text = "Java Virtual Machine", isCorrect = true),
                QuestionOption(id = 7, text = "Joint Variable Memory", isCorrect = false),
            ),
            topics = emptyList(),
            subjectName = "Java",
            categoryName = "College",
            courseName = "Programming",
            attempt = null
        ),
    )

    val sampleCatalog = Catalog(
        categories = listOf(

            Category(
                id = 1,
                name = "Physics",
                description = "Physics topics",
                displayOrder = 1,
                courses = listOf(

                    Course(
                        id = 101,
                        categoryId = 1,
                        name = "Class 11",
                        description = null,
                        displayOrder = 1,
                        subjects = listOf(

                            Subject(
                                id = 1001,
                                courseId = 101,
                                name = "Mechanics",
                                description = null,
                                displayOrder = 1,
                                topics = listOf(
                                    Topic(1, 1001, "Units & Measurements", null, 1),
                                    Topic(2, 1001, "Motion in 1D", null, 2),
                                    Topic(3, 1001, "Motion in 2D", null, 3),
                                    Topic(4, 1001, "Newton's Laws", null, 4),
                                    Topic(5, 1001, "Work Energy Power", null, 5)
                                )
                            ),

                            Subject(
                                id = 1002,
                                courseId = 101,
                                name = "Thermodynamics",
                                description = null,
                                displayOrder = 2,
                                topics = listOf(
                                    Topic(6, 1002, "Temperature", null, 1),
                                    Topic(7, 1002, "Heat Transfer", null, 2),
                                    Topic(8, 1002, "First Law", null, 3),
                                    Topic(9, 1002, "Second Law", null, 4),
                                    Topic(10, 1002, "Carnot Engine", null, 5)
                                )
                            ),


                            Subject(
                                id = 1005,
                                courseId = 101,
                                name = "Modern Physics",
                                description = null,
                                displayOrder = 2,
                                topics = listOf(
                                    Topic(160, 1005, "Photoelectric Effect", null, 1),
                                    Topic(170, 1005, "Bohr Model", null, 2),
                                    Topic(180, 1005, "De Broglie Waves", null, 3),
                                    Topic(190, 1005, "Nuclear Physics", null, 4),
                                    Topic(200, 1005, "Semiconductors", null, 5)
                                )
                            )
                        )
                    ),

                    Course(
                        id = 102,
                        categoryId = 1,
                        name = "Class 12",
                        description = null,
                        displayOrder = 2,
                        subjects = listOf(

                            Subject(
                                id = 1003,
                                courseId = 102,
                                name = "Electrodynamics",
                                description = null,
                                displayOrder = 1,
                                topics = listOf(
                                    Topic(11, 1003, "Electric Field", null, 1),
                                    Topic(12, 1003, "Gauss Law", null, 2),
                                    Topic(13, 1003, "Capacitance", null, 3),
                                    Topic(14, 1003, "Current Electricity", null, 4),
                                    Topic(15, 1003, "Kirchhoff Laws", null, 5)
                                )
                            ),

                            Subject(
                                id = 1004,
                                courseId = 102,
                                name = "Modern Physics",
                                description = null,
                                displayOrder = 2,
                                topics = listOf(
                                    Topic(16, 1004, "Photoelectric Effect", null, 1),
                                    Topic(17, 1004, "Bohr Model", null, 2),
                                    Topic(18, 1004, "De Broglie Waves", null, 3),
                                    Topic(19, 1004, "Nuclear Physics", null, 4),
                                    Topic(20, 1004, "Semiconductors", null, 5)
                                )
                            )
                        )
                    )
                )
            ),

            Category(
                id = 2,
                name = "Chemistry",
                description = "Chemistry topics",
                displayOrder = 2,
                courses = listOf(

                    Course(
                        id = 201,
                        categoryId = 2,
                        name = "Class 11",
                        description = null,
                        displayOrder = 1,
                        subjects = listOf(

                            Subject(
                                id = 2001,
                                courseId = 201,
                                name = "Physical Chemistry",
                                description = null,
                                displayOrder = 1,
                                topics = listOf(
                                    Topic(21, 2001, "Atomic Structure", null, 1),
                                    Topic(22, 2001, "Mole Concept", null, 2),
                                    Topic(23, 2001, "Thermochemistry", null, 3),
                                    Topic(24, 2001, "Chemical Equilibrium", null, 4),
                                    Topic(25, 2001, "Redox Reactions", null, 5)
                                )
                            )
                        )
                    )
                )
            )
        )
    )
}

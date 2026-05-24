// package com.quizai.repository;

// import com.quizai.entity.*;
// import com.quizai.entity.enums.QuizType;
// import org.springframework.data.domain.Page;
// import org.springframework.data.domain.Pageable;
// import org.springframework.data.jpa.repository.JpaRepository;
// import org.springframework.data.jpa.repository.Query;
// import org.springframework.data.repository.query.Param;
// import org.springframework.stereotype.Repository;
// import com.quizai.entity.enums.Difficulty;
// import com.quizai.entity.enums.QuestionType;

// import java.time.LocalDateTime;
// import java.util.List;
// import java.util.Optional;

// // ─── UserRepository ────────────────────────────────────────────────────────
// @Repository
// interface UserRepository extends JpaRepository<User, Long> {

//     Optional<User> findByEmail(String email);

//     boolean existsByEmail(String email);

//     /** Search users by name or email — for admin */
//     @Query("SELECT u FROM User u WHERE " +
//            "LOWER(u.name) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
//            "LOWER(u.email) LIKE LOWER(CONCAT('%', :q, '%'))")
//     Page<User> searchUsers(@Param("q") String query, Pageable pageable);

//     /** Count new registrations after a given date */
//     long countByCreatedAtAfter(LocalDateTime date);

//     /** Find all students (non-admin) */
//     Page<User> findByRole(User.Role role, Pageable pageable);
// }

// // ─── SubjectRepository ─────────────────────────────────────────────────────
// @Repository
// interface SubjectRepository extends JpaRepository<Subject, Long> {

//     List<Subject> findByActiveTrue();

//     Optional<Subject> findByNameIgnoreCase(String name);
// }

// // ─── ChapterRepository ─────────────────────────────────────────────────────
// @Repository
// interface ChapterRepository extends JpaRepository<Chapter, Long> {

//     List<Chapter> findBySubjectIdAndActiveTrueOrderByOrderIndex(Long subjectId);

//     Page<Chapter> findBySubjectId(Long subjectId, Pageable pageable);
// }

// // ─── QuestionRepository ────────────────────────────────────────────────────
// @Repository
// interface QuestionRepository extends JpaRepository<Question, Long> {

//     Page<Question> findByChapterId(Long chapterId, Pageable pageable);

//     Page<Question> findByChapterSubjectId(Long subjectId, Pageable pageable);

//     Page<Question> findByDifficulty(Difficulty difficulty, Pageable pageable);

//     Page<Question> findByQuestionType(QuestionType type, Pageable pageable);

//     /** Filter by multiple criteria */
//     @Query("SELECT q FROM Question q WHERE " +
//            "(:subjectId IS NULL OR q.chapter.subject.id = :subjectId) AND " +
//            "(:chapterId IS NULL OR q.chapter.id = :chapterId) AND " +
//            "(:difficulty IS NULL OR q.difficulty = :difficulty) AND " +
//            "(:type IS NULL OR q.questionType = :type) AND " +
//            "(:topic IS NULL OR LOWER(q.topicTag) LIKE LOWER(CONCAT('%', :topic, '%')))")
//     Page<Question> filterQuestions(
//         @Param("subjectId") Long subjectId,
//         @Param("chapterId") Long chapterId,
//         @Param("difficulty") Difficulty difficulty,
//         @Param("type") QuestionType type,
//         @Param("topic") String topic,
//         Pageable pageable
//     );

//     /** Fetch random questions for quiz generation */
//     @Query("SELECT q FROM Question q WHERE " +
//            "q.chapter.subject.id = :subjectId AND q.difficulty = :difficulty " +
//            "ORDER BY RAND()")
//     List<Question> findRandomBySubjectAndDifficulty(
//         @Param("subjectId") Long subjectId,
//         @Param("difficulty") Difficulty difficulty,
//         Pageable pageable
//     );

//     long countByChapterId(Long chapterId);

//     long countByChapterSubjectId(Long subjectId);
// }

// // ─── QuizRepository ────────────────────────────────────────────────────────
// @Repository
// interface QuizRepository extends JpaRepository<Quiz, Long> {

//     Page<Quiz> findByPublishedTrue(Pageable pageable);

//     Page<Quiz> findBySubjectIdAndPublishedTrue(Long subjectId, Pageable pageable);

//     Page<Quiz> findByChapterIdAndPublishedTrue(Long chapterId, Pageable pageable);

//     Page<Quiz> findByQuizTypeAndPublishedTrue(QuizType quizType, Pageable pageable);

//     @Query("SELECT q FROM Quiz q WHERE q.published = true AND " +
//            "(:subjectId IS NULL OR q.subject.id = :subjectId) AND " +
//            "(:type IS NULL OR q.quizType = :type) AND " +
//            "(LOWER(q.title) LIKE LOWER(CONCAT('%', :search, '%')))")
//     Page<Quiz> searchPublished(
//         @Param("subjectId") Long subjectId,
//         @Param("type") QuizType type,
//         @Param("search") String search,
//         Pageable pageable
//     );
// }

// // ─── QuizAttemptRepository ─────────────────────────────────────────────────
// @Repository
// interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {

//     List<QuizAttempt> findByUserIdOrderByStartedAtDesc(Long userId);

//     Page<QuizAttempt> findByUserIdOrderByStartedAtDesc(Long userId, Pageable pageable);

//     Optional<QuizAttempt> findByIdAndUserId(Long id, Long userId);

//     /** Check if a user has an in-progress attempt for a quiz */
//     Optional<QuizAttempt> findByUserIdAndQuizIdAndStatus(
//         Long userId, Long quizId, QuizAttempt.AttemptStatus status);

//     /** Count attempts on a quiz — for leaderboard ranking */
//     long countByQuizId(Long quizId);

//     /** Rank of a given score for a quiz (1-based) */
//     @Query("SELECT COUNT(a) + 1 FROM QuizAttempt a " +
//            "WHERE a.quiz.id = :quizId AND a.score > :score AND a.status = 'COMPLETED'")
//     int calculateRank(@Param("quizId") Long quizId, @Param("score") double score);

//     /** Top N attempts for leaderboard */
//     @Query("SELECT a FROM QuizAttempt a WHERE a.quiz.id = :quizId AND a.status = 'COMPLETED' " +
//            "ORDER BY a.score DESC, a.timeTakenSeconds ASC")
//     List<QuizAttempt> findTopByQuiz(@Param("quizId") Long quizId, Pageable pageable);

//     /** Average score per subject for a user */
//     @Query("SELECT a.quiz.subject.name, AVG(a.percentage) FROM QuizAttempt a " +
//            "WHERE a.user.id = :userId AND a.status = 'COMPLETED' AND a.quiz.subject IS NOT NULL " +
//            "GROUP BY a.quiz.subject.name")
//     List<Object[]> findAvgScoreBySubject(@Param("userId") Long userId);

//     /** Total time spent (seconds) by a user */
//     @Query("SELECT COALESCE(SUM(a.timeTakenSeconds), 0) FROM QuizAttempt a WHERE a.user.id = :userId")
//     Long totalTimeSpent(@Param("userId") Long userId);

//     long countByCreatedAtAfter(LocalDateTime date);
// }

// // ─── UserAnswerRepository ──────────────────────────────────────────────────
// @Repository
// interface UserAnswerRepository extends JpaRepository<UserAnswer, Long> {

//     List<UserAnswer> findByAttemptId(Long attemptId);

//     /** Find weak topics: questions user gets wrong most */
//     @Query("SELECT ua.question.topicTag, COUNT(ua) as wrongCount FROM UserAnswer ua " +
//            "WHERE ua.attempt.user.id = :userId AND ua.correct = false AND ua.question.topicTag IS NOT NULL " +
//            "GROUP BY ua.question.topicTag ORDER BY wrongCount DESC")
//     List<Object[]> findWeakTopics(@Param("userId") Long userId, Pageable pageable);
// }

// // ─── BookmarkRepository ────────────────────────────────────────────────────
// @Repository
// interface BookmarkRepository extends JpaRepository<Bookmark, Long> {

//     List<Bookmark> findByUserIdOrderByCreatedAtDesc(Long userId);

//     Optional<Bookmark> findByUserIdAndQuestionId(Long userId, Long questionId);

//     boolean existsByUserIdAndQuestionId(Long userId, Long questionId);

//     void deleteByUserIdAndQuestionId(Long userId, Long questionId);
// }

// // ─── NotificationRepository ────────────────────────────────────────────────
// @Repository
// interface NotificationRepository extends JpaRepository<Notification, Long> {

//     List<Notification> findByUserIdAndReadFalseOrderByCreatedAtDesc(Long userId);

//     Page<Notification> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

//     long countByUserIdAndReadFalse(Long userId);

//     /** Mark all notifications as read for a user */
//     @Query("UPDATE Notification n SET n.read = true WHERE n.user.id = :userId AND n.read = false")
//     void markAllReadByUserId(@Param("userId") Long userId);
// }

// // ─── VerificationTokenRepository ──────────────────────────────────────────
// @Repository
// interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {

//     Optional<VerificationToken> findByTokenAndType(
//         String token, VerificationToken.TokenType type);

//     void deleteByUserIdAndType(Long userId, VerificationToken.TokenType type);
// }

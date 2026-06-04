package com.quizai.config;

import com.quizai.entity.*;
import com.quizai.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final SubjectRepository subjectRepository;
    private final ChapterRepository chapterRepository;

    @Override
    public void run(String... args) throws Exception {
        // Create subjects if none exist
        if (subjectRepository.count() == 0) {
            Subject physics = new Subject();
            physics.setName("Physics");
            physics.setDescription("Study of matter and energy");
            physics.setIsActive(true);
            subjectRepository.save(physics);

            Subject chemistry = new Subject();
            chemistry.setName("Chemistry");
            chemistry.setDescription("Study of substances");
            chemistry.setIsActive(true);
            subjectRepository.save(chemistry);

            Subject biology = new Subject();
            biology.setName("Biology");
            biology.setDescription("Study of life");
            biology.setIsActive(true);
            subjectRepository.save(biology);

            // Add chapters for Physics
            Chapter mechanics = new Chapter();
            mechanics.setName("Mechanics");
            mechanics.setSubject(physics);
            mechanics.setOrderIndex(1);
            mechanics.setIsActive(true);
            chapterRepository.save(mechanics);

            System.out.println("Initialized sample subjects and chapters");
        }
    }
}
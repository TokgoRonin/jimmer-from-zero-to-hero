package com.tokgoronin.advancedfeatures.view_properties;

import com.tokgoronin.advancedfeatures.entity.*;
import jakarta.annotation.Resource;
import org.babyfish.jimmer.sql.JSqlClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

@Profile("many-to-many-view")
@Component
public class ManyToManyViewRunner implements ApplicationRunner {
    private static final Logger LOGGER = LoggerFactory.getLogger(ManyToManyViewRunner.class);
    @Resource
    JSqlClient sqlClient;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // Query which courses the student has enrolled in.
        // Even if this query does not care about the exam score field in the intermediate table,
        // and only wants to query the names of the selected courses,
        // the object fetcher still needs to start from the student,
        // associate with learning_link, and then associate with course to get the course name.
        // This clearly adds an extra layer of learningLinks.
        LOGGER.info("Scenario 1: Fetching associations through intermediate entities (Traditional Mode)");
        StudentFetcher fetcher1 = StudentFetcher
                .$.name()
                  // This layer is redundant
                  .learningLinks(
                          LearningLinkFetcher
                                  .$
                                  // This is the desired course name
                                  .course(CourseFetcher.$.name())
                  );
        Student student1 = sqlClient.findById(fetcher1, 1);
        LOGGER.info("student1 = {}", student1);

        // With @ManyToManyView, you can associate directly with courses in StudentFetcher, eliminating the intermediate entity layer.
        LOGGER.info("Scenario 2: Fetching associations directly using @ManyToManyView property");
        StudentFetcher fetcher2 = StudentFetcher.$.name().courses(CourseFetcher.$.name());
        Student student2 = sqlClient.findById(fetcher2, 1);
        LOGGER.info("student2 = {}", student2);

        // The @ManyToManyView property is not limited to Fetchers;
        // it can also be used in other contexts, such as query conditions.
        LOGGER.info("Scenario 3: Using @ManyToManyView property in query 'where' conditions");
        StudentTable table = StudentTable.$;
        List<Student> studentsWithMath = sqlClient
                .createQuery(table)
                .where(table.courses(course -> course.name().eq("Math")))
                .select(table.fetch(fetcher2))
                .execute();
        LOGGER.info("studentsWithMath = {}", studentsWithMath);
    }
}

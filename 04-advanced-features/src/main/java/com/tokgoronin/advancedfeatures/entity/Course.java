package com.tokgoronin.advancedfeatures.entity;

import org.babyfish.jimmer.sql.*;

import java.util.List;

@Entity
public interface Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id();

    @Key
    String name();

    int academicCredit();

    // @ManyToMany(mappedBy = "courses")
    // List<Student> students();

    @OneToMany(mappedBy = "course")
    List<LearningLink> learningLinks();

    // Many-to-many view property
    // prop: The association property `learningLinks` pointing from the current entity to the intermediate entity
    // deeperProp: The association property `student` pointing from the intermediate entity to the target entity (optional)
    @ManyToManyView(prop = "learningLinks", deeperProp = "student")
    List<Student> students();
}

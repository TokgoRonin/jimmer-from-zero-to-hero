package com.tokgoronin.advancedfeatures.entity;

import org.babyfish.jimmer.sql.*;

import java.util.List;

@Entity
public interface Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id();

    @Key
    String name();

    // This original many-to-many association property must be commented out, otherwise an exception will be thrown at runtime.
    // @ManyToMany
    // @JoinTable(name = "learning_link")
    // List<Course> courses();

    @OneToMany(mappedBy = "student")
    List<LearningLink> learningLinks();

    // Many-to-many view property
    // prop: The association property `learningLinks` pointing from the current entity to the intermediate entity
    // deeperProp: The association property `course` pointing from the intermediate entity to the target entity (optional)
    @ManyToManyView(prop = "learningLinks", deeperProp = "course")
    List<Course> courses();
}

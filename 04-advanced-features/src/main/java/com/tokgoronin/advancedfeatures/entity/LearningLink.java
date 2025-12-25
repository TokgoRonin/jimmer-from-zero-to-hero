package com.tokgoronin.advancedfeatures.entity;

import org.babyfish.jimmer.sql.*;

@Entity
public interface LearningLink {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id();

    @Key
    @ManyToOne
    Student student();

    @Key
    @ManyToOne
    Course course();

    Integer score();

}

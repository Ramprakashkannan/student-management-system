package com.cse.sms.entity;

/** Role targeted by an announcement. ALL applies to every authenticated user. */
public enum AnnouncementTarget {
    ALL,
    ADMIN,
    TEACHER,
    STUDENT
}

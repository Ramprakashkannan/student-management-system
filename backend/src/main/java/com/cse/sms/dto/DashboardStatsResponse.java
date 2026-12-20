package com.cse.sms.dto;

import com.cse.sms.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** Role-aware dashboard counters. Fields not relevant to the caller stay zero/null. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsResponse {

    private Role role;
    private long totalUsers;
    private long totalStudents;
    private long totalTeachers;
    private long totalCourses;
    private long totalSubjects;
    private long pendingFees;
    private long publishedAnnouncements;
    private long assignedSubjects;
    private long assignedStudents;
    private long enrolledSubjects;
    private long marksRecorded;
    private BigDecimal attendancePercentage;
}

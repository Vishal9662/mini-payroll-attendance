package com.payroll.repository;

import com.payroll.domain.entity.Attendance;
import com.payroll.domain.enums.AttendanceStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findByEmployeeIdOrderByAttendanceDateDesc(Long employeeId);

    Optional<Attendance> findByEmployeeIdAndAttendanceDate(Long employeeId, LocalDate attendanceDate);

    @Query("""
            SELECT COUNT(a) FROM Attendance a
            WHERE a.employee.id = :employeeId
              AND a.status = :status
              AND a.attendanceDate BETWEEN :start AND :end
            """)
    long countByEmployeeAndStatusBetween(
            @Param("employeeId") Long employeeId,
            @Param("status") AttendanceStatus status,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end);

    @Query("""
            SELECT COALESCE(SUM(a.overtimeHours), 0) FROM Attendance a
            WHERE a.employee.id = :employeeId
              AND a.status = com.payroll.domain.enums.AttendanceStatus.PRESENT
              AND a.attendanceDate BETWEEN :start AND :end
            """)
    BigDecimal sumOvertimeHours(
            @Param("employeeId") Long employeeId,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end);

    List<Attendance> findByAttendanceDateBetweenOrderByAttendanceDateDesc(LocalDate start, LocalDate end);
}

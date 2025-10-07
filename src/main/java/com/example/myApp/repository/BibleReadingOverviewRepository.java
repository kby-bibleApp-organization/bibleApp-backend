package com.example.myApp.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.myApp.dto.readingoverview.MonthlyStatsProjection;
import com.example.myApp.dto.readingoverview.WeeklyStatsProjection;
import com.example.myApp.dto.readingoverview.YearlyStatsProjection;
import com.example.myApp.model.BibleReadingOverView;
import com.example.myApp.model.User;

public interface BibleReadingOverviewRepository extends JpaRepository<BibleReadingOverView, Long>{

	public Page<BibleReadingOverView> findByUser(User user, Pageable pageable);
	
	//public long countDistinctByUserAndBible_book(User user, String book);
	
	@Query("SELECT DISTINCT ov.startVerse.book FROM BibleReadingOverView ov WHERE ov.user = :user")
    List<String> findDistinctBooksByUser(@Param("user") User user);
	
	List<BibleReadingOverView> findAllByUserAndStartVerse_Book(User user,String book);
	
	@Query(value = """
            WITH RECURSIVE all_dates (a_date) AS (
                SELECT CAST(:regdate AS DATE) UNION ALL SELECT a_date + INTERVAL 1 DAY FROM all_dates WHERE a_date < CURDATE()
            ), calendar_years AS (
                SELECT DISTINCT YEAR(a_date) AS year_num FROM all_dates
            ), user_stats AS (
                SELECT YEAR(brov.recorded_date) AS year, COUNT(brov.ov_id) AS totalCount
                FROM bible_reading_over_view brov JOIN User u ON brov.user_id = u.user_id
                WHERE u.us_id = :usId AND brov.recorded_date >= :regdate
                GROUP BY year
            )
            SELECT
                CAST(cy.year_num AS SIGNED) AS year,
                COALESCE(us.totalCount, 0) AS totalCount
            FROM calendar_years cy
            LEFT JOIN user_stats us ON cy.year_num = us.year
            """,
            countQuery = """
            WITH RECURSIVE all_dates (a_date) AS (
                SELECT CAST(:regdate AS DATE) UNION ALL SELECT a_date + INTERVAL 1 DAY FROM all_dates WHERE a_date < CURDATE()
            )
            SELECT COUNT(DISTINCT YEAR(a_date)) FROM all_dates
            """,
            nativeQuery = true)
    Page<YearlyStatsProjection> findYearlyStatsWithZeros(Pageable pageable, @Param("usId") String usId, @Param("regdate") LocalDate regdate);

    @Query(value = """
            WITH RECURSIVE all_dates (a_date) AS (
                SELECT CAST(:regdate AS DATE) UNION ALL SELECT a_date + INTERVAL 1 DAY FROM all_dates WHERE a_date < CURDATE()
            ), calendar_months AS (
                SELECT DISTINCT YEAR(a_date) AS year_num, MONTH(a_date) AS month_num FROM all_dates
            ), user_stats AS (
                SELECT YEAR(brov.recorded_date) AS year, MONTH(brov.recorded_date) AS month, COUNT(brov.ov_id) AS totalCount
                FROM bible_reading_over_view brov JOIN User u ON brov.user_id = u.user_id
                WHERE u.us_id = :usId AND brov.recorded_date >= :regdate
                GROUP BY year, month
            )
            SELECT
                CAST(cm.year_num AS SIGNED) AS year,
                CAST(cm.month_num AS SIGNED) AS month,
                COALESCE(us.totalCount, 0) AS totalCount
            FROM calendar_months cm
            LEFT JOIN user_stats us ON cm.year_num = us.year AND cm.month_num = us.month
            """,
            countQuery = """
            WITH RECURSIVE all_dates (a_date) AS (
                SELECT CAST(:regdate AS DATE) UNION ALL SELECT a_date + INTERVAL 1 DAY FROM all_dates WHERE a_date < CURDATE()
            )
            SELECT COUNT(*) FROM (SELECT DISTINCT YEAR(a_date), MONTH(a_date) FROM all_dates) AS sub
            """,
            nativeQuery = true)
    Page<MonthlyStatsProjection> findMonthlyStatsWithZeros(Pageable pageable, @Param("usId") String usId, @Param("regdate") LocalDate regdate);

    @Query(value = """
            WITH RECURSIVE all_dates (a_date) AS (
                SELECT CAST(:regdate AS DATE) UNION ALL SELECT a_date + INTERVAL 1 DAY FROM all_dates WHERE a_date < CURDATE()
            ), calendar_weeks AS (
                SELECT DISTINCT
                    YEAR(a_date) AS year_num, MONTH(a_date) AS month_num,
                    CAST(CEIL((DAYOFMONTH(a_date) + WEEKDAY(DATE_SUB(a_date, INTERVAL DAYOFMONTH(a_date)-1 DAY))) / 7) AS SIGNED) AS week_num
                FROM all_dates
            ), user_stats AS (
                SELECT
                    YEAR(brov.recorded_date) AS year, MONTH(brov.recorded_date) AS month,
                    CAST(CEIL((DAYOFMONTH(brov.recorded_date) + WEEKDAY(DATE_SUB(brov.recorded_date, INTERVAL DAYOFMONTH(brov.recorded_date)-1 DAY))) / 7) AS SIGNED) AS weekOfMonth,
                    COUNT(brov.ov_id) AS totalCount
                FROM bible_reading_over_view brov JOIN User u ON brov.user_id = u.user_id
                WHERE u.us_id = :usId AND brov.recorded_date >= :regdate
                GROUP BY year, month, weekOfMonth
            )
            SELECT
                CAST(cw.year_num AS SIGNED) AS year,
                CAST(cw.month_num AS SIGNED) AS month,
                CAST(cw.week_num AS SIGNED) AS weekOfMonth,
                COALESCE(us.totalCount, 0) AS totalCount
            FROM calendar_weeks cw
            LEFT JOIN user_stats us ON cw.year_num = us.year AND cw.month_num = us.month AND cw.week_num = us.weekOfMonth
            """,
            countQuery = """
            WITH RECURSIVE all_dates (a_date) AS (
                SELECT CAST(:regdate AS DATE) UNION ALL SELECT a_date + INTERVAL 1 DAY FROM all_dates WHERE a_date < CURDATE()
            )
            SELECT COUNT(*) FROM (
                SELECT DISTINCT YEAR(a_date), MONTH(a_date), CAST(CEIL((DAYOFMONTH(a_date) + WEEKDAY(DATE_SUB(a_date, INTERVAL DAYOFMONTH(a_date)-1 DAY))) / 7) AS SIGNED)
                FROM all_dates
            ) AS sub
            """,
            nativeQuery = true)
    Page<WeeklyStatsProjection> findWeeklyStatsWithZeros(Pageable pageable, @Param("usId") String usId, @Param("regdate") LocalDate regdate);
	
}

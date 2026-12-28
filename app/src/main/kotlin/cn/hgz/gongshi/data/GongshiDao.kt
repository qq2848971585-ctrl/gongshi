package cn.hgz.gongshi.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface GongshiDao {
    @Query("SELECT * FROM members ORDER BY sortOrder")
    suspend fun members(): List<MemberEntity>

    @Query("SELECT * FROM jobs ORDER BY memberRowId, sortOrder")
    suspend fun jobs(): List<JobEntity>

    @Query("SELECT * FROM rates ORDER BY jobRowId, sortOrder")
    suspend fun rates(): List<RateEntity>

    @Query("SELECT * FROM days ORDER BY jobRowId, sortOrder")
    suspend fun days(): List<DayEntity>

    @Query("SELECT * FROM day_costs ORDER BY dayRowId, sortOrder")
    suspend fun dayCosts(): List<DayCostEntity>

    @Query("SELECT * FROM payouts ORDER BY jobRowId, sortOrder")
    suspend fun payouts(): List<PayoutEntity>

    @Query("SELECT * FROM deductions ORDER BY jobRowId, sortOrder")
    suspend fun deductions(): List<DeductionEntity>

    @Query("SELECT * FROM meta WHERE id = 1")
    suspend fun meta(): MetaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembers(rows: List<MemberEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJobs(rows: List<JobEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRates(rows: List<RateEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDays(rows: List<DayEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDayCosts(rows: List<DayCostEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayouts(rows: List<PayoutEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeductions(rows: List<DeductionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeta(row: MetaEntity)

    @Query("DELETE FROM day_costs")
    suspend fun clearDayCosts()

    @Query("DELETE FROM days")
    suspend fun clearDays()

    @Query("DELETE FROM rates")
    suspend fun clearRates()

    @Query("DELETE FROM payouts")
    suspend fun clearPayouts()

    @Query("DELETE FROM deductions")
    suspend fun clearDeductions()

    @Query("DELETE FROM jobs")
    suspend fun clearJobs()

    @Query("DELETE FROM members")
    suspend fun clearMembers()

    @Query("DELETE FROM meta")
    suspend fun clearMeta()
}

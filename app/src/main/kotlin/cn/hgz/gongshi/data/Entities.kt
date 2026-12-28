package cn.hgz.gongshi.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room schema for the 6.0 ledger. Row ids are deterministic surrogate keys
 * assigned by [stateToRows]; original business ids, order and all optional
 * fields are preserved in dedicated columns.
 */
@Entity(tableName = "members")
data class MemberEntity(
    @PrimaryKey val rowId: Long,
    val memberId: String,
    val name: String,
    val color: String,
    val goalType: String?,
    val goalValue: Double?,
    val goalMonth: String?,
    val sortOrder: Int,
)

@Entity(
    tableName = "jobs",
    foreignKeys = [
        ForeignKey(
            entity = MemberEntity::class,
            parentColumns = ["rowId"],
            childColumns = ["memberRowId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("memberRowId"), Index("jobId")],
)
data class JobEntity(
    @PrimaryKey val rowId: Long,
    val memberRowId: Long,
    val jobId: String,
    val name: String,
    val color: String,
    val sortOrder: Int,
)

@Entity(
    tableName = "rates",
    foreignKeys = [
        ForeignKey(
            entity = JobEntity::class,
            parentColumns = ["rowId"],
            childColumns = ["jobRowId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("jobRowId")],
)
data class RateEntity(
    @PrimaryKey val rowId: Long,
    val jobRowId: Long,
    val effectiveFrom: String,
    val rate: Double,
    val sortOrder: Int,
)

@Entity(
    tableName = "days",
    foreignKeys = [
        ForeignKey(
            entity = JobEntity::class,
            parentColumns = ["rowId"],
            childColumns = ["jobRowId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("jobRowId"), Index(value = ["jobRowId", "date"], unique = true)],
)
data class DayEntity(
    @PrimaryKey val rowId: Long,
    val jobRowId: Long,
    val date: String,
    val hours: Double,
    val note: String,
    val rawNumber: Boolean,
    val tagsJson: String?,
    val sortOrder: Int,
)

@Entity(
    tableName = "day_costs",
    foreignKeys = [
        ForeignKey(
            entity = DayEntity::class,
            parentColumns = ["rowId"],
            childColumns = ["dayRowId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("dayRowId")],
)
data class DayCostEntity(
    @PrimaryKey val rowId: Long,
    val dayRowId: Long,
    val name: String,
    val amount: Double,
    val sortOrder: Int,
)

@Entity(
    tableName = "payouts",
    foreignKeys = [
        ForeignKey(
            entity = JobEntity::class,
            parentColumns = ["rowId"],
            childColumns = ["jobRowId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("jobRowId")],
)
data class PayoutEntity(
    @PrimaryKey val rowId: Long,
    val jobRowId: Long,
    val payoutId: String?,
    val date: String,
    val amount: Double,
    val method: String,
    val note: String,
    val notePresent: Boolean,
    val sortOrder: Int,
)

@Entity(
    tableName = "deductions",
    foreignKeys = [
        ForeignKey(
            entity = JobEntity::class,
            parentColumns = ["rowId"],
            childColumns = ["jobRowId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("jobRowId")],
)
data class DeductionEntity(
    @PrimaryKey val rowId: Long,
    val jobRowId: Long,
    val deductionId: String?,
    val date: String,
    val amount: Double,
    val kind: String,
    val note: String,
    val sortOrder: Int,
)

@Entity(tableName = "meta")
data class MetaEntity(
    @PrimaryKey val id: Int = 1,
    val profileYear: Int,
    val activeMember: String?,
    val activeJob: String?,
    val createdAt: String?,
    val updatedAt: String?,
    val accent: String?,
    val remindEnabled: Boolean?,
    val remindGapDays: Int?,
    val extraJson: String?,
)

/** All rows of a saved ledger, ordered by deterministic surrogate ids. */
data class StateRows(
    val members: List<MemberEntity>,
    val jobs: List<JobEntity>,
    val rates: List<RateEntity>,
    val days: List<DayEntity>,
    val dayCosts: List<DayCostEntity>,
    val payouts: List<PayoutEntity>,
    val deductions: List<DeductionEntity>,
    val meta: MetaEntity?,
)

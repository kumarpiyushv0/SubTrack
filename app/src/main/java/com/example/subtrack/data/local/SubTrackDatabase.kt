package com.example.subtrack.data.local

import androidx.room.Database
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.subtrack.domain.model.BillingIntervalUnit
import com.example.subtrack.domain.model.Category
import com.example.subtrack.domain.model.Subscription
import com.example.subtrack.domain.model.SubscriptionStatus
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate

@Entity(tableName = "subscriptions")
data class SubscriptionEntity(
    @PrimaryKey val id: String,
    val name: String,
    val amountMinor: Long,
    val currencyCode: String,
    val intervalUnit: BillingIntervalUnit,
    val intervalCount: Int,
    val nextBillingDate: LocalDate,
    val startDate: LocalDate?,
    val categoryId: String?,
    val paymentMethodLabel: String?,
    val status: SubscriptionStatus,
    val trialEndDate: LocalDate?,
    val expectedFirstChargeMinor: Long?,
    val expectedFirstChargeDate: LocalDate?,
    val reminderLeadDays: Int?,
    val notes: String?,
    val websiteUrl: String?,
    val isSample: Boolean,
    val createdAt: Instant,
    val updatedAt: Instant,
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val iconKey: String,
    val isBuiltIn: Boolean,
    val sortOrder: Int,
)

class SubTrackTypeConverters {
    @TypeConverter
    fun fromLocalDate(value: LocalDate?): String? = value?.toString()

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? = value?.let(LocalDate::parse)

    @TypeConverter
    fun fromInstant(value: Instant?): Long? = value?.toEpochMilli()

    @TypeConverter
    fun toInstant(value: Long?): Instant? = value?.let(Instant::ofEpochMilli)

    @TypeConverter
    fun fromIntervalUnit(value: BillingIntervalUnit): String = value.name

    @TypeConverter
    fun toIntervalUnit(value: String): BillingIntervalUnit = BillingIntervalUnit.valueOf(value)

    @TypeConverter
    fun fromStatus(value: SubscriptionStatus): String = value.name

    @TypeConverter
    fun toStatus(value: String): SubscriptionStatus = SubscriptionStatus.valueOf(value)
}

@Dao
interface SubscriptionDao {
    @Query("SELECT * FROM subscriptions ORDER BY nextBillingDate ASC")
    fun observeAll(): Flow<List<SubscriptionEntity>>

    @Query("SELECT * FROM subscriptions WHERE id = :id")
    fun observeById(id: String): Flow<SubscriptionEntity?>

    @Query("SELECT * FROM subscriptions WHERE id = :id")
    suspend fun getById(id: String): SubscriptionEntity?

    @Query("SELECT * FROM subscriptions")
    suspend fun getAllOnce(): List<SubscriptionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: SubscriptionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<SubscriptionEntity>)

    @Query("DELETE FROM subscriptions WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM subscriptions WHERE isSample = 1")
    suspend fun deleteSampleData()

    @Query("DELETE FROM subscriptions")
    suspend fun deleteAll()
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, name ASC")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, name ASC")
    suspend fun getAllOnce(): List<CategoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CategoryEntity)

    @Query("DELETE FROM categories WHERE isBuiltIn = 0")
    suspend fun deleteCustomCategories()
}

@Database(
    entities = [SubscriptionEntity::class, CategoryEntity::class],
    version = 1,
    exportSchema = false,
)
@TypeConverters(SubTrackTypeConverters::class)
abstract class SubTrackDatabase : RoomDatabase() {
    abstract fun subscriptionDao(): SubscriptionDao
    abstract fun categoryDao(): CategoryDao
}

fun SubscriptionEntity.toDomain(): Subscription = Subscription(
    id = id,
    name = name,
    amountMinor = amountMinor,
    currencyCode = currencyCode,
    intervalUnit = intervalUnit,
    intervalCount = intervalCount,
    nextBillingDate = nextBillingDate,
    startDate = startDate,
    categoryId = categoryId,
    paymentMethodLabel = paymentMethodLabel,
    status = status,
    trialEndDate = trialEndDate,
    expectedFirstChargeMinor = expectedFirstChargeMinor,
    expectedFirstChargeDate = expectedFirstChargeDate,
    reminderLeadDays = reminderLeadDays,
    notes = notes,
    websiteUrl = websiteUrl,
    isSample = isSample,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun Subscription.toEntity(): SubscriptionEntity = SubscriptionEntity(
    id = id,
    name = name,
    amountMinor = amountMinor,
    currencyCode = currencyCode,
    intervalUnit = intervalUnit,
    intervalCount = intervalCount,
    nextBillingDate = nextBillingDate,
    startDate = startDate,
    categoryId = categoryId,
    paymentMethodLabel = paymentMethodLabel,
    status = status,
    trialEndDate = trialEndDate,
    expectedFirstChargeMinor = expectedFirstChargeMinor,
    expectedFirstChargeDate = expectedFirstChargeDate,
    reminderLeadDays = reminderLeadDays,
    notes = notes,
    websiteUrl = websiteUrl,
    isSample = isSample,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    name = name,
    iconKey = iconKey,
    isBuiltIn = isBuiltIn,
    sortOrder = sortOrder,
)

fun Category.toEntity(): CategoryEntity = CategoryEntity(
    id = id,
    name = name,
    iconKey = iconKey,
    isBuiltIn = isBuiltIn,
    sortOrder = sortOrder,
)

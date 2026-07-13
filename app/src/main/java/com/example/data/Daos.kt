package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppSettingsDao {
    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    fun getSettingsFlow(): Flow<AppSettings?>

    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettings(): AppSettings?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(settings: AppSettings)
}

@Dao
interface EmailSequenceDao {
    @Query("SELECT * FROM email_sequences ORDER BY createdAt DESC")
    fun getAllSequencesFlow(): Flow<List<EmailSequence>>

    @Query("SELECT * FROM email_sequences WHERE id = :id LIMIT 1")
    suspend fun getSequenceById(id: Int): EmailSequence?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(sequence: EmailSequence): Long

    @Update
    suspend fun update(sequence: EmailSequence)

    @Query("DELETE FROM email_sequences WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface SocialPostDao {
    @Query("SELECT * FROM social_posts ORDER BY createdAt DESC")
    fun getAllPostsFlow(): Flow<List<SocialPost>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(post: SocialPost): Long

    @Update
    suspend fun update(post: SocialPost)

    @Query("DELETE FROM social_posts WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface LandingPageDao {
    @Query("SELECT * FROM landing_pages ORDER BY createdAt DESC")
    fun getAllPagesFlow(): Flow<List<LandingPage>>

    @Query("SELECT * FROM landing_pages WHERE pageSlug = :slug LIMIT 1")
    suspend fun getPageBySlug(slug: String): LandingPage?

    @Query("SELECT * FROM landing_pages WHERE id = :id LIMIT 1")
    suspend fun getPageById(id: Int): LandingPage?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(page: LandingPage): Long

    @Update
    suspend fun update(page: LandingPage)

    @Query("DELETE FROM landing_pages WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface CustomerProfileDao {
    @Query("SELECT * FROM customer_profiles ORDER BY createdAt DESC")
    fun getAllProfilesFlow(): Flow<List<CustomerProfile>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: CustomerProfile): Long

    @Update
    suspend fun update(profile: CustomerProfile)

    @Query("DELETE FROM customer_profiles WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface PersonalizedContentDao {
    @Query("SELECT * FROM personalized_content ORDER BY createdAt DESC")
    fun getAllPersonalizedContentFlow(): Flow<List<PersonalizedContent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(content: PersonalizedContent): Long

    @Query("DELETE FROM personalized_content WHERE id = :id")
    suspend fun deleteById(id: Int)
}


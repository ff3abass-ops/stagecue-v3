package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.model.AdvisorMessage
import com.example.model.AdvisorRecommendation
import com.example.model.CueBehavior
import com.example.model.MoodCategory
import com.example.model.SceneCue
import com.example.model.SynthPreset
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "scene_cues")
data class SceneCueEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val behaviorName: String,
    val presetKey: String?,
    val customAudioPath: String?,
    val customAudioName: String?,
    val bpmHint: String,
    val categoryName: String,
    val volume: Float = 1.0f,
    val isDefault: Boolean,
    val createdAt: Long
) {
    fun toDomain(): SceneCue = SceneCue(
        id = id,
        title = title,
        description = description,
        behavior = CueBehavior.entries.firstOrNull { it.name == behaviorName } ?: CueBehavior.LOOP,
        preset = SynthPreset.fromKey(presetKey),
        customAudioPath = customAudioPath,
        customAudioName = customAudioName,
        bpmHint = bpmHint,
        category = MoodCategory.entries.firstOrNull { it.name == categoryName } ?: MoodCategory.CUSTOM,
        volume = volume.coerceIn(0f, 1f),
        isDefault = isDefault,
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(cue: SceneCue): SceneCueEntity = SceneCueEntity(
            id = cue.id,
            title = cue.title,
            description = cue.description,
            behaviorName = cue.behavior.name,
            presetKey = cue.preset?.name,
            customAudioPath = cue.customAudioPath,
            customAudioName = cue.customAudioName,
            bpmHint = cue.bpmHint,
            categoryName = cue.category.name,
            volume = cue.volume.coerceIn(0f, 1f),
            isDefault = cue.isDefault,
            createdAt = cue.createdAt
        )
    }
}

@Entity(tableName = "advisor_messages")
data class AdvisorMessageEntity(
    @PrimaryKey val id: String,
    val isFromUser: Boolean,
    val text: String,
    val recDetectedMood: String?,
    val recMusicalStyle: String?,
    val recBpmRange: String?,
    val recDramaticReasoning: String?,
    val recCueTitle: String?,
    val recCueDescription: String?,
    val recPresetKey: String?,
    val recBehaviorName: String?,
    val recCategoryName: String?,
    val isAddedToBoard: Boolean,
    val isSampleMode: Boolean,
    val createdAt: Long
) {
    fun toDomain(): AdvisorMessage {
        val preset = SynthPreset.fromKey(recPresetKey)
        val recommendation = if (
            recDetectedMood != null &&
            recMusicalStyle != null &&
            recBpmRange != null &&
            recDramaticReasoning != null &&
            recCueTitle != null &&
            recCueDescription != null &&
            preset != null
        ) {
            AdvisorRecommendation(
                detectedMood = recDetectedMood,
                musicalStyle = recMusicalStyle,
                bpmRange = recBpmRange,
                dramaticReasoning = recDramaticReasoning,
                cueTitle = recCueTitle,
                cueDescription = recCueDescription,
                preset = preset,
                behavior = CueBehavior.entries.firstOrNull { it.name == recBehaviorName }
                    ?: preset.defaultBehavior,
                category = MoodCategory.entries.firstOrNull { it.name == recCategoryName }
                    ?: preset.defaultCategory
            )
        } else {
            null
        }
        return AdvisorMessage(
            id = id,
            isFromUser = isFromUser,
            text = text,
            recommendation = recommendation,
            isAddedToBoard = isAddedToBoard,
            isSampleMode = isSampleMode,
            createdAt = createdAt
        )
    }

    companion object {
        fun fromDomain(msg: AdvisorMessage): AdvisorMessageEntity = AdvisorMessageEntity(
            id = msg.id,
            isFromUser = msg.isFromUser,
            text = msg.text,
            recDetectedMood = msg.recommendation?.detectedMood,
            recMusicalStyle = msg.recommendation?.musicalStyle,
            recBpmRange = msg.recommendation?.bpmRange,
            recDramaticReasoning = msg.recommendation?.dramaticReasoning,
            recCueTitle = msg.recommendation?.cueTitle,
            recCueDescription = msg.recommendation?.cueDescription,
            recPresetKey = msg.recommendation?.preset?.name,
            recBehaviorName = msg.recommendation?.behavior?.name,
            recCategoryName = msg.recommendation?.category?.name,
            isAddedToBoard = msg.isAddedToBoard,
            isSampleMode = msg.isSampleMode,
            createdAt = msg.createdAt
        )
    }
}

@Dao
interface StageCueDao {
    @Query("SELECT * FROM scene_cues ORDER BY createdAt ASC")
    fun observeCues(): Flow<List<SceneCueEntity>>

    @Query("SELECT COUNT(*) FROM scene_cues")
    suspend fun getCueCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCue(cue: SceneCueEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCues(cues: List<SceneCueEntity>)

    @Query("UPDATE scene_cues SET volume = :volume WHERE id = :id")
    suspend fun updateCueVolume(id: String, volume: Float)

    @Query("DELETE FROM scene_cues WHERE id = :id")
    suspend fun deleteCueById(id: String)

    @Query("SELECT * FROM scene_cues WHERE id = :id LIMIT 1")
    suspend fun getCueById(id: String): SceneCueEntity?

    @Query("SELECT * FROM advisor_messages ORDER BY createdAt ASC")
    fun observeMessages(): Flow<List<AdvisorMessageEntity>>

    @Query("SELECT COUNT(*) FROM advisor_messages")
    suspend fun getMessageCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: AdvisorMessageEntity)

    @Query("UPDATE advisor_messages SET isAddedToBoard = 1 WHERE id = :messageId")
    suspend fun markMessageAdded(messageId: String)

    @Query("DELETE FROM advisor_messages")
    suspend fun clearMessages()
}

@Database(
    entities = [SceneCueEntity::class, AdvisorMessageEntity::class],
    version = 2,
    exportSchema = false
)
abstract class StageCueDatabase : RoomDatabase() {
    abstract fun stageCueDao(): StageCueDao

    companion object {
        @Volatile
        private var INSTANCE: StageCueDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE scene_cues ADD COLUMN volume REAL NOT NULL DEFAULT 1.0")
            }
        }

        fun getInstance(context: Context): StageCueDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    StageCueDatabase::class.java,
                    "stagecue_db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

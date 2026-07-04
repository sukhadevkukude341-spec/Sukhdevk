package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ==========================================
// 1. ROOM ENTITIES
// ==========================================

@Entity(tableName = "grampanchayat_bills")
data class GrampanchayatBill(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val amount: Double,
    val consumerId: String,
    val billDate: String,
    val status: String, // "Paid" or "Unpaid"
    val billType: String // "Water" (पाणीपट्टी), "Tax" (घरपट्टी), "Electricity" (दिवाबत्ती)
)

@Entity(tableName = "village_news_events")
data class VillageNewsOrEvent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val imageUrl: String?, // String description/URI or drawable resource name
    val createdAt: Long = System.currentTimeMillis(),
    val type: String, // "News" (बातमी), "Notice" (सूचना), "Event" (घटना / नियोजन)
    val meetingDate: String? = null,
    val venue: String? = null,
    val isOfficial: Boolean = false
)

@Entity(tableName = "chat_groups")
data class ChatGroup(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val groupName: String,
    val createdBy: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val groupId: Int,
    val senderName: String,
    val senderRole: String, // "Admin" or "Villager"
    val messageText: String,
    val fileType: String?, // "Photo", "Video", "Audio", "Document", or null for text
    val fileUrl: String?,  // Local mock resource name or URI for the attachment
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "users")
data class User(
    @PrimaryKey val phoneNumber: String, // Mobile number
    val fullName: String,
    val passwordHash: String, // Stored password
    val role: String, // "Admin", "Villager", "Superadmin"
    val token: String? = null, // Simulated JWT token
    val isApproved: Boolean = true
)

@Entity(tableName = "sheet_records")
data class SheetRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val citizenPhone: String,
    val fullName: String,
    val title: String,
    val amount: Double,
    val dueDate: String,
    val status: String,
    val extraDetails: String
)

// ==========================================
// 2. ROOM DAOS
// ==========================================

@Dao
interface VillageDao {
    // Users
    @Query("SELECT * FROM users WHERE phoneNumber = :phoneNumber LIMIT 1")
    suspend fun getUserByPhoneNumber(phoneNumber: String): User?

    @Query("SELECT * FROM users ORDER BY role ASC, fullName ASC")
    fun getAllUsers(): Flow<List<User>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    // Bills
    @Query("SELECT * FROM grampanchayat_bills ORDER BY id DESC")
    fun getAllBills(): Flow<List<GrampanchayatBill>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBill(bill: GrampanchayatBill)

    @Update
    suspend fun updateBill(bill: GrampanchayatBill)

    @Delete
    suspend fun deleteBill(bill: GrampanchayatBill)

    // News & Notices & Events
    @Query("SELECT * FROM village_news_events ORDER BY createdAt DESC")
    fun getAllNewsOrEvents(): Flow<List<VillageNewsOrEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNewsOrEvent(item: VillageNewsOrEvent)

    @Update
    suspend fun updateNewsOrEvent(item: VillageNewsOrEvent)

    @Delete
    suspend fun deleteNewsOrEvent(item: VillageNewsOrEvent)

    // Chat Groups
    @Query("SELECT * FROM chat_groups ORDER BY groupName ASC")
    fun getAllGroups(): Flow<List<ChatGroup>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: ChatGroup): Long

    @Delete
    suspend fun deleteGroup(group: ChatGroup)

    // Chat Messages
    @Query("SELECT * FROM chat_messages WHERE groupId = :groupId ORDER BY timestamp ASC")
    fun getMessagesForGroup(groupId: Int): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage)

    @Delete
    suspend fun deleteMessage(message: ChatMessage)

    // Sheet Records
    @Query("SELECT * FROM sheet_records ORDER BY id DESC")
    fun getAllSheetRecords(): Flow<List<SheetRecord>>

    @Query("SELECT * FROM sheet_records WHERE citizenPhone = :phone ORDER BY id DESC")
    fun getSheetRecordsByPhone(phone: String): Flow<List<SheetRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSheetRecords(records: List<SheetRecord>)

    @Query("DELETE FROM sheet_records")
    suspend fun clearAllSheetRecords()
}

// ==========================================
// 3. ROOM DATABASE
// ==========================================

@Database(
    entities = [
        GrampanchayatBill::class,
        VillageNewsOrEvent::class,
        ChatGroup::class,
        ChatMessage::class,
        User::class,
        SheetRecord::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun villageDao(): VillageDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "amdi_maze_gaon_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// ==========================================
// 4. REPOSITORY
// ==========================================

class VillageRepository(private val villageDao: VillageDao) {
    val allBills: Flow<List<GrampanchayatBill>> = villageDao.getAllBills()
    val allNewsOrEvents: Flow<List<VillageNewsOrEvent>> = villageDao.getAllNewsOrEvents()
    val allGroups: Flow<List<ChatGroup>> = villageDao.getAllGroups()
    val allUsers: Flow<List<User>> = villageDao.getAllUsers()
    val allSheetRecords: Flow<List<SheetRecord>> = villageDao.getAllSheetRecords()

    fun getSheetRecordsByPhone(phone: String): Flow<List<SheetRecord>> = villageDao.getSheetRecordsByPhone(phone)
    suspend fun insertSheetRecords(records: List<SheetRecord>) = villageDao.insertSheetRecords(records)
    suspend fun clearAllSheetRecords() = villageDao.clearAllSheetRecords()

    suspend fun getUserByPhoneNumber(phoneNumber: String): User? = villageDao.getUserByPhoneNumber(phoneNumber)
    suspend fun insertUser(user: User) = villageDao.insertUser(user)

    suspend fun insertBill(bill: GrampanchayatBill) = villageDao.insertBill(bill)
    suspend fun updateBill(bill: GrampanchayatBill) = villageDao.updateBill(bill)
    suspend fun deleteBill(bill: GrampanchayatBill) = villageDao.deleteBill(bill)

    suspend fun insertNewsOrEvent(item: VillageNewsOrEvent) = villageDao.insertNewsOrEvent(item)
    suspend fun updateNewsOrEvent(item: VillageNewsOrEvent) = villageDao.updateNewsOrEvent(item)
    suspend fun deleteNewsOrEvent(item: VillageNewsOrEvent) = villageDao.deleteNewsOrEvent(item)

    suspend fun insertGroup(group: ChatGroup): Long = villageDao.insertGroup(group)
    suspend fun deleteGroup(group: ChatGroup) = villageDao.deleteGroup(group)

    fun getMessagesForGroup(groupId: Int): Flow<List<ChatMessage>> = villageDao.getMessagesForGroup(groupId)
    suspend fun insertMessage(message: ChatMessage) = villageDao.insertMessage(message)
    suspend fun deleteMessage(message: ChatMessage) = villageDao.deleteMessage(message)
}

package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface IqraDao {

    // --- Dynamic Inserts ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: StudentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParent(parent: ParentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParentStudent(parentStudent: ParentStudentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClass(classEntity: ClassEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeacher(teacher: TeacherEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: StudentAttendanceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceList(attendance: List<StudentAttendanceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeeStructure(feeStructure: FeeStructureEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeeChallan(challan: FeeChallanEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeeChallanList(challans: List<FeeChallanEntity>)

    // --- Query Operations ---
    @Query("SELECT * FROM users WHERE role = :role")
    fun getUsersByRole(role: UserRole): Flow<List<UserEntity>>

    @Query("SELECT * FROM classes")
    fun getAllClasses(): Flow<List<ClassEntity>>

    @Query("SELECT * FROM classes WHERE id = :classId")
    suspend fun getClassById(classId: Int): ClassEntity?

    @Query("""
        SELECT s.id, s.userId, u.fullName, s.grNo, s.fatherName, s.dob, s.admissionDate, 
               s.classId, c.className, c.section, s.gender, s.address, u.phoneNumber, p.emergencyContact
        FROM students s
        INNER JOIN users u ON s.userId = u.id
        INNER JOIN classes c ON s.classId = c.id
        LEFT JOIN parent_student ps ON s.id = ps.studentId
        LEFT JOIN parents p ON ps.parentId = p.id
        ORDER BY u.fullName ASC
    """)
    fun getAllStudentsWithDetails(): Flow<List<StudentWithDetails>>

    @Query("""
        SELECT s.id, s.userId, u.fullName, s.grNo, s.fatherName, s.dob, s.admissionDate, 
               s.classId, c.className, c.section, s.gender, s.address, u.phoneNumber, p.emergencyContact
        FROM students s
        INNER JOIN users u ON s.userId = u.id
        INNER JOIN classes c ON s.classId = c.id
        LEFT JOIN parent_student ps ON s.id = ps.studentId
        LEFT JOIN parents p ON ps.parentId = p.id
        WHERE s.classId = :classId
        ORDER BY s.grNo ASC
    """)
    fun getStudentsByClass(classId: Int): Flow<List<StudentWithDetails>>

    @Query("""
        SELECT s.id, s.userId, u.fullName, s.grNo, s.fatherName, s.dob, s.admissionDate, 
               s.classId, c.className, c.section, s.gender, s.address, u.phoneNumber, p.emergencyContact
        FROM students s
        INNER JOIN users u ON s.userId = u.id
        INNER JOIN classes c ON s.classId = c.id
        LEFT JOIN parent_student ps ON s.id = ps.studentId
        LEFT JOIN parents p ON ps.parentId = p.id
        WHERE s.id = :studentId
        LIMIT 1
    """)
    fun getStudentDetailsById(studentId: Int): Flow<StudentWithDetails?>

    @Query("""
        SELECT s.id, s.userId, u.fullName, s.grNo, s.fatherName, s.dob, s.admissionDate, 
               s.classId, c.className, c.section, s.gender, s.address, u.phoneNumber, p.emergencyContact
        FROM students s
        INNER JOIN users u ON s.userId = u.id
        INNER JOIN classes c ON s.classId = c.id
        LEFT JOIN parent_student ps ON s.id = ps.studentId
        LEFT JOIN parents p ON ps.parentId = p.id
        WHERE u.fullName LIKE '%' || :query || '%' OR s.grNo LIKE '%' || :query || '%'
        ORDER BY u.fullName ASC
    """)
    fun searchStudents(query: String): Flow<List<StudentWithDetails>>

    @Query("SELECT * FROM student_attendance WHERE classId = :classId AND date = :date")
    fun getAttendanceByClassAndDate(classId: Int, date: String): Flow<List<StudentAttendanceEntity>>

    @Query("SELECT * FROM student_attendance WHERE studentId = :studentId ORDER BY date DESC")
    fun getAttendanceForStudent(studentId: Int): Flow<List<StudentAttendanceEntity>>

    @Query("""
        SELECT f.id, f.studentId, u.fullName AS studentName, c.className, c.section, s.grNo, s.fatherName, 
               f.monthYear, f.totalAmount, f.dueDate, f.status, f.paidDate, u.phoneNumber AS emergencyContact
        FROM fee_challans f
        INNER JOIN students s ON f.studentId = s.id
        INNER JOIN users u ON s.userId = u.id
        INNER JOIN classes c ON s.classId = c.id
        ORDER BY f.dueDate DESC
    """)
    fun getAllFeeChallansWithDetails(): Flow<List<FeeChallanWithDetails>>

    @Query("""
        SELECT f.id, f.studentId, u.fullName AS studentName, c.className, c.section, s.grNo, s.fatherName, 
               f.monthYear, f.totalAmount, f.dueDate, f.status, f.paidDate, u.phoneNumber AS emergencyContact
        FROM fee_challans f
        INNER JOIN students s ON f.studentId = s.id
        INNER JOIN users u ON s.userId = u.id
        INNER JOIN classes c ON s.classId = c.id
        WHERE f.studentId = :studentId
        ORDER BY f.monthYear DESC
    """)
    fun getFeeChallansForStudent(studentId: Int): Flow<List<FeeChallanWithDetails>>

    @Query("UPDATE fee_challans SET status = :status, paidDate = :paidDate WHERE id = :challanId")
    suspend fun updateChallanStatus(challanId: Int, status: FeeStatus, paidDate: String?)

    @Query("SELECT COUNT(*) FROM students")
    fun getStudentCountFlow(): Flow<Int>

    @Query("SELECT COUNT(*) FROM teachers")
    fun getTeacherCountFlow(): Flow<Int>

    @Query("SELECT COUNT(*) FROM fee_challans WHERE status = 'Paid'")
    fun getPaidChallanCountFlow(): Flow<Int>

    @Query("SELECT COUNT(*) FROM fee_challans")
    fun getTotalChallanCountFlow(): Flow<Int>

    @Query("SELECT SUM(totalAmount) FROM fee_challans WHERE status = 'Paid'")
    fun getCollectedFeesFlow(): Flow<Double?>

    @Query("SELECT SUM(totalAmount) FROM fee_challans")
    fun getTotalFeesFlow(): Flow<Double?>

    @Query("SELECT COUNT(*) FROM student_attendance WHERE date = :date AND status = 'Present'")
    fun getPresentCountTodayFlow(date: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM student_attendance WHERE date = :date")
    fun getTotalAttendanceCountTodayFlow(date: String): Flow<Int>

    @Transaction
    suspend fun registerNewStudent(
        fullName: String,
        fatherName: String,
        className: String,
        section: String,
        phoneNumber: String,
        gender: String,
        bFormNo: String?,
        dob: String,
        admissionFee: Double,
        tuitionFee: Double
    ): Long {
        // 1. Core user record
        val username = fullName.lowercase().replace(" ", "") + (100..999).random()
        val userId = insertUser(
            UserEntity(
                username = username,
                passwordHash = "hashed_pw", // Simulating encrypted auth tokens
                role = UserRole.Student,
                email = "$username@iqra.edu.pk",
                phoneNumber = phoneNumber,
                fullName = fullName,
                avatarUrl = null
            )
        ).toInt()

        // 2. Class lookup (or create)
        // Since we'll pre-populate classes, we find or use default. If not found, insert a fallback class.
        // Let's assume we retrieve the classId correctly based on the exact className & section.
        // To be secure, let's write a lookup query
        val classId = findClassIdByNameAndSection(className, section) ?: insertClass(
            ClassEntity(className = className, section = section, roomNumber = "Room ${(1..20).random()}")
        ).toInt()

        // 3. General register GR number generator
        val lastGr = (1000..9999).random()
        val grNo = "GR-$lastGr"

        val studentId = insertStudent(
            StudentEntity(
                userId = userId,
                grNo = grNo,
                fatherName = fatherName,
                motherName = "Bibi",
                dob = dob,
                admissionDate = "2026-06-04",
                classId = classId,
                gender = gender,
                address = "Sufaid Sung, Peshawar",
                bFormNo = bFormNo
            )
        ).toInt()

        // 4. Create Parent User
        val parentUsername = "parent_${username}"
        val parentUserId = insertUser(
            UserEntity(
                username = parentUsername,
                passwordHash = "hashed_pw",
                role = UserRole.Parent,
                email = "$parentUsername@iqra.edu.pk",
                phoneNumber = phoneNumber,
                fullName = "Father of $fullName",
                avatarUrl = null
            )
        ).toInt()

        val parentId = insertParent(
            ParentEntity(
                userId = parentUserId,
                cnic = "17301-${(1000000..9999999).random()}-1",
                occupation = "Business",
                emergencyContact = phoneNumber
            )
        ).toInt()

        // 5. Parent student mapping
        insertParentStudent(ParentStudentEntity(parentId, studentId))

        // 6. Generate Admission Fee Challan & Tuition monthly challan
        val totalAmount = admissionFee + tuitionFee
        insertFeeChallan(
            FeeChallanEntity(
                studentId = studentId,
                monthYear = "2026-06",
                totalAmount = totalAmount,
                dueDate = "2026-06-15",
                status = FeeStatus.Unpaid
            )
        )

        return studentId.toLong()
    }

    @Query("SELECT id FROM classes WHERE className = :className AND section = :section LIMIT 1")
    suspend fun findClassIdByNameAndSection(className: String, section: String): Int?
}

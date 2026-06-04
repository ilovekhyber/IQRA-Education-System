package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

// Enum definitions matching SQL Schema enums
enum class UserRole {
    Admin, Principal, Teacher, Student, Parent, Accountant
}

enum class AttendanceStatus {
    Present, Absent, Leave, Late
}

enum class FeeStatus {
    Paid, Unpaid, Partial
}

@Entity(
    tableName = "users",
    indices = [Index(value = ["username"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val passwordHash: String,
    val role: UserRole,
    val email: String?,
    val phoneNumber: String,
    val fullName: String,
    val avatarUrl: String?,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "classes",
    indices = [Index(value = ["className", "section"], unique = true)]
)
data class ClassEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val className: String, // e.g., "Class 9", "Matric"
    val section: String,   // e.g., "A", "B"
    val roomNumber: String?
)

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int, // Refers to users.id
    val grNo: String, // General Register Number, unique
    val fatherName: String,
    val motherName: String?,
    val dob: String, // "YYYY-MM-DD"
    val admissionDate: String, // "YYYY-MM-DD"
    val classId: Int, // Refers to classes.id
    val gender: String, // "Male", "Female"
    val address: String = "Gulab Baba Road, Sufaid Sung, Peshawar",
    val bFormNo: String?
)

@Entity(tableName = "parents")
data class ParentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int, // Refers to users.id
    val cnic: String,
    val occupation: String?,
    val emergencyContact: String
)

@Entity(
    tableName = "parent_student",
    primaryKeys = ["parentId", "studentId"]
)
data class ParentStudentEntity(
    val parentId: Int,
    val studentId: Int
)

@Entity(tableName = "teachers")
data class TeacherEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int, // Refers to users.id
    val qualification: String,
    val joiningDate: String,
    val designation: String,
    val basicSalary: Double
)

@Entity(
    tableName = "student_attendance",
    indices = [Index(value = ["studentId", "date"], unique = true)]
)
data class StudentAttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Int,
    val classId: Int,
    val date: String, // Format: "YYYY-MM-DD"
    val status: AttendanceStatus,
    val remarks: String?
)

@Entity(tableName = "fee_structures")
data class FeeStructureEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val classId: Int,
    val tuitionFee: Double,
    val admissionFee: Double = 0.0,
    val examFee: Double = 0.0
)

@Entity(tableName = "fee_challans")
data class FeeChallanEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int,
    val monthYear: String, // Format: "2026-05"
    val totalAmount: Double,
    val dueDate: String, // "YYYY-MM-DD"
    val status: FeeStatus = FeeStatus.Unpaid,
    val paidDate: String? = null
)

// Combined structures for clean query return types and UI consumption (no entities)
data class StudentWithDetails(
    val id: Int,
    val userId: Int,
    val fullName: String,
    val grNo: String,
    val fatherName: String,
    val dob: String,
    val admissionDate: String,
    val classId: Int,
    val className: String,
    val section: String,
    val gender: String,
    val address: String,
    val phoneNumber: String,
    val emergencyContact: String? = null
)

data class FeeChallanWithDetails(
    val id: Int,
    val studentId: Int,
    val studentName: String,
    val className: String,
    val section: String,
    val grNo: String,
    val fatherName: String,
    val monthYear: String,
    val totalAmount: Double,
    val dueDate: String,
    val status: FeeStatus,
    val paidDate: String?,
    val emergencyContact: String
)

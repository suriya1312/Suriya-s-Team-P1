package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "contacts")
data class Contact(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val dateOfBirth: String, // YYYY-MM-DD
    val timeOfBirth: String? = null, // HH:MM
    val birthStarId: Int, // 1-27
    val birthMonthId: Int, // 0-11
    val relationship: String, // Self, Father, Mother, Spouse, Son, Daughter, Brother, Sister, Friend, Colleague, Other
    val notes: String? = null
) : Serializable

@Entity(tableName = "documents")
data class Document(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // Passport, Driving Licence, Vehicle Insurance, Health Insurance, Aadhaar, PAN Card, Visa, Subscription, Other
    val number: String? = null,
    val expiryDate: String, // YYYY-MM-DD
    val issuingCountry: String? = null,
    val remindDaysBefore: Int = 30, // Default 30 days
    val notes: String? = null
) : Serializable

@Entity(tableName = "milestones")
data class Milestone(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val date: String, // YYYY-MM-DD
    val type: String, // Anniversary, Achievement, Memorial, Custom
    val notes: String? = null
) : Serializable

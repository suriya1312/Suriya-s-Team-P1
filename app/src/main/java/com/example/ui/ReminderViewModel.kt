package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.util.AstroEngine
import com.example.util.MonthInfo
import com.example.util.NakshatraInfo
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

enum class EventType {
    STAR_BIRTHDAY,
    GREGORIAN_BIRTHDAY,
    DOCUMENT_EXPIRY,
    MILESTONE
}

data class UpcomingEvent(
    val id: String, // format: "star_id", "greg_id", "doc_id", "milestone_id"
    val title: String,
    val date: LocalDate,
    val type: EventType,
    val subtitle: String,
    val daysRemaining: Long,
    val originName: String,
    val relationship: String? = null
)

class ReminderViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ReminderRepository
    val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    val allContacts: StateFlow<List<Contact>>
    val allDocuments: StateFlow<List<Document>>
    val allMilestones: StateFlow<List<Milestone>>

    // Consolidated loading / success / error dashboard state
    val upcomingEvents: StateFlow<List<UpcomingEvent>>

    init {
        val appDao = AppDatabase.getDatabase(application).appDao()
        repository = ReminderRepository(appDao)

        allContacts = repository.allContacts.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allDocuments = repository.allDocuments.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allMilestones = repository.allMilestones.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Combine all items into a single sorted upcoming events feed
        upcomingEvents = combine(allContacts, allDocuments, allMilestones) { contacts, docs, milestones ->
            val eventsList = mutableListOf<UpcomingEvent>()
            val today = LocalDate.now()
            val currentYear = today.year

            // 1. Process Contacts for Standard Gregorian Birthdays and Star Birthdays
            contacts.forEach { contact ->
                try {
                    val dob = LocalDate.parse(contact.dateOfBirth, dateFormatter)
                    val age = currentYear - dob.year

                    // --- Gregorian Birthday ---
                    var gregBday = dob.withYear(currentYear)
                    if (gregBday.isBefore(today)) {
                        gregBday = gregBday.withYear(currentYear + 1)
                    }
                    val gregAge = if (gregBday.year > currentYear) age + 1 else age
                    val gregDaysLeft = ChronoUnit.DAYS.between(today, gregBday)
                    
                    eventsList.add(
                        UpcomingEvent(
                            id = "greg_${contact.id}",
                            title = "${contact.name}'s Birthday (Gregorian)",
                            date = gregBday,
                            type = EventType.GREGORIAN_BIRTHDAY,
                            subtitle = "${gregAge}th Birthday • ${gregBday.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))}",
                            daysRemaining = gregDaysLeft,
                            originName = contact.name,
                            relationship = contact.relationship
                        )
                    )

                    // --- Nakshatra (Star) Birthday (FLAGSHIP FEATURE) ---
                    val starInfo = AstroEngine.NAKSHATRAS.getOrNull(contact.birthStarId - 1)
                        ?: AstroEngine.NAKSHATRAS[0]

                    // Calculate correct date in target years (current and next)
                    val starBdayThisYear = AstroEngine.findNakshatraBirthdayForYear(
                        birthNakshatraId = contact.birthStarId,
                        birthTamilMonthId = contact.birthMonthId,
                        targetYear = currentYear
                    )
                    
                    var starBday = starBdayThisYear
                    if (starBday.isBefore(today)) {
                        starBday = AstroEngine.findNakshatraBirthdayForYear(
                            birthNakshatraId = contact.birthStarId,
                            birthTamilMonthId = contact.birthMonthId,
                            targetYear = currentYear + 1
                        )
                    }

                    val starAge = if (starBday.year > currentYear) age + 1 else age
                    val starDaysLeft = ChronoUnit.DAYS.between(today, starBday)

                    eventsList.add(
                        UpcomingEvent(
                            id = "star_${contact.id}",
                            title = "${contact.name}'s Star Birthday",
                            date = starBday,
                            type = EventType.STAR_BIRTHDAY,
                            subtitle = "Celebrating ${starAge} Years • ${starInfo.nameTa} (${starInfo.nameEn}) • ${starBday.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))}",
                            daysRemaining = starDaysLeft,
                            originName = contact.name,
                            relationship = contact.relationship
                        )
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            // 2. Process Documents for Expirations
            docs.forEach { doc ->
                try {
                    val expiry = LocalDate.parse(doc.expiryDate, dateFormatter)
                    if (!expiry.isBefore(today)) {
                        val daysLeft = ChronoUnit.DAYS.between(today, expiry)
                        val numStr = if (!doc.number.isNullOrBlank()) " (${doc.number})" else ""
                        eventsList.add(
                            UpcomingEvent(
                                id = "doc_${doc.id}",
                                title = "${doc.type} Renewal$numStr",
                                date = expiry,
                                type = EventType.DOCUMENT_EXPIRY,
                                subtitle = "Expires on ${expiry.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))} • Lead time alerts set",
                                daysRemaining = daysLeft,
                                originName = doc.type
                            )
                        )
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            // 3. Process Milestones
            milestones.forEach { m ->
                try {
                    val mDate = LocalDate.parse(m.date, dateFormatter)
                    var targetOccur = mDate.withYear(currentYear)
                    if (targetOccur.isBefore(today)) {
                        targetOccur = targetOccur.withYear(currentYear + 1)
                    }
                    val yearsElapsed = targetOccur.year - mDate.year
                    val daysLeft = ChronoUnit.DAYS.between(today, targetOccur)
                    val yearLabel = if (yearsElapsed > 0) " (${yearsElapsed}th Anniversary)" else ""

                    eventsList.add(
                        UpcomingEvent(
                            id = "milestone_${m.id}",
                            title = m.name,
                            date = targetOccur,
                            type = EventType.MILESTONE,
                            subtitle = "${m.type}$yearLabel • ${targetOccur.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))}",
                            daysRemaining = daysLeft,
                            originName = m.name
                        )
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            // Sort consolidated list by date ascending
            eventsList.sortedBy { it.daysRemaining }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    // --- CRUD Actions ---

    fun addContact(name: String, dob: String, time: String?, relationship: String, notes: String?) {
        viewModelScope.launch {
            try {
                val date = LocalDate.parse(dob, dateFormatter)
                val (star, month) = AstroEngine.calculateBirthDetails(date, time)
                val contact = Contact(
                    name = name,
                    dateOfBirth = dob,
                    timeOfBirth = if (time.isNullOrBlank()) null else time,
                    birthStarId = star.id,
                    birthMonthId = month.id,
                    relationship = relationship,
                    notes = notes
                )
                repository.insertContact(contact)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateContact(contact: Contact) {
        viewModelScope.launch {
            try {
                // Re-calculate details just in case birthdate changed or time was corrected
                val date = LocalDate.parse(contact.dateOfBirth, dateFormatter)
                val (star, month) = AstroEngine.calculateBirthDetails(date, contact.timeOfBirth)
                val updated = contact.copy(
                    birthStarId = star.id,
                    birthMonthId = month.id
                )
                repository.updateContact(updated)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deleteContact(contact: Contact) {
        viewModelScope.launch {
            repository.deleteContact(contact)
        }
    }

    fun addDocument(type: String, number: String?, expiryDate: String, issuingCountry: String?, remindDays: Int, notes: String?) {
        viewModelScope.launch {
            val doc = Document(
                type = type,
                number = number,
                expiryDate = expiryDate,
                issuingCountry = issuingCountry,
                remindDaysBefore = remindDays,
                notes = notes
            )
            repository.insertDocument(doc)
        }
    }

    fun updateDocument(doc: Document) {
        viewModelScope.launch {
            repository.updateDocument(doc)
        }
    }

    fun deleteDocument(doc: Document) {
        viewModelScope.launch {
            repository.deleteDocument(doc)
        }
    }

    fun addMilestone(name: String, date: String, type: String, notes: String?) {
        viewModelScope.launch {
            val milestone = Milestone(
                name = name,
                date = date,
                type = type,
                notes = notes
            )
            repository.insertMilestone(milestone)
        }
    }

    fun updateMilestone(milestone: Milestone) {
        viewModelScope.launch {
            repository.updateMilestone(milestone)
        }
    }

    fun deleteMilestone(milestone: Milestone) {
        viewModelScope.launch {
            repository.deleteMilestone(milestone)
        }
    }

    // Seeding beautiful prototype sample data
    fun seedSampleData() {
        viewModelScope.launch {
            // Check if we already have data to prevent double seeding
            if (allContacts.value.isNotEmpty() || allDocuments.value.isNotEmpty() || allMilestones.value.isNotEmpty()) {
                return@launch
            }

            // Seed Contacts with birth dates calculated to fall nicely in the future
            val suriyaDob = "1990-03-15" // star 4 Rohini, month 11 Panguni
            val lakshDob = "1968-11-05" // star 2 Bharani, month 6 Aippasi
            val venkDob = "1963-08-20"  // star 11 Pooram, month 4 Aavani
            val priyaDob = "1995-12-10" // star 7 Punarvasu, month 7 Karthigai

            addContact("Suriya", suriyaDob, "08:15", "Self", "Software Architect researching Nakshatra tracking.")
            addContact("Venkatesh S.", venkDob, "11:30", "Father", "Enjoys traditional festivals, insists on star dates.")
            addContact("Lakshmi S.", lakshDob, null, "Mother", "Loves traditional cooking, tracks everyone's star birthday.")
            addContact("Priyanka S.", priyaDob, "18:45", "Sister", "Living in Toronto diaspora. Reminders keep her connected!")

            // Seed Documents expiring at different intervals (e.g. 8 days, 35 days, 85 days)
            val today = LocalDate.now()
            
            val vehicleInsExp = today.plusDays(8).format(dateFormatter)
            val passportExp = today.plusDays(42).format(dateFormatter)
            val driverLicExp = today.plusDays(85).format(dateFormatter)

            addDocument("Vehicle Insurance", "INS-3482-TN", vehicleInsExp, "India", 7, "Annual renewal premium reminder.")
            addDocument("Passport", "Z8403982", passportExp, "India", 90, "Primary identification, requires appointment.")
            addDocument("Driving Licence", "DL-9304-TN22", driverLicExp, "India", 30, "Requires medical certificate for renewal.")

            // Seed Milestones
            val parentsAnniv = "1988-06-15" // 15th June
            addMilestone("Parents' Wedding Anniversary", parentsAnniv, "Anniversary", "Golden jubilee plan coming up in a few years.")
            addMilestone("College Graduation Day", "2012-05-18", "Achievement", "Marking academic success milestones.")
        }
    }
}

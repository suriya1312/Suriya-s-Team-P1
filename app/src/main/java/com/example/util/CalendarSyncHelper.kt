package com.example.util

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.provider.CalendarContract
import android.util.Log
import com.example.ui.UpcomingEvent
import java.time.ZoneId
import java.util.TimeZone

object CalendarSyncHelper {

    private const val TAG = "CalendarSyncHelper"
    private const val SYNC_MARKER = "[Natchathiram Birthday Reminders Sync]"

    fun getPrimaryCalendarId(context: Context): Long? {
        val projection = arrayOf(
            CalendarContract.Calendars._ID,
            CalendarContract.Calendars.ACCOUNT_NAME,
            CalendarContract.Calendars.ACCOUNT_TYPE,
            CalendarContract.Calendars.VISIBLE
        )
        try {
            val cursor = context.contentResolver.query(
                CalendarContract.Calendars.CONTENT_URI,
                projection,
                null,
                null,
                null
            )
            cursor?.use {
                var bestCalId: Long? = null
                var fallbackCalId: Long? = null
                
                val idxId = it.getColumnIndex(CalendarContract.Calendars._ID)
                val idxAccType = it.getColumnIndex(CalendarContract.Calendars.ACCOUNT_TYPE)
                val idxVisible = it.getColumnIndex(CalendarContract.Calendars.VISIBLE)

                while (it.moveToNext()) {
                    val id = it.getLong(idxId)
                    val accType = it.getString(idxAccType)
                    val visible = it.getInt(idxVisible)

                    if (visible == 1) {
                        if (accType == "com.google") {
                            bestCalId = id
                            break
                        } else if (fallbackCalId == null) {
                            fallbackCalId = id
                        }
                    }
                }
                return bestCalId ?: fallbackCalId ?: (if (it.count > 0) {
                    it.moveToFirst()
                    it.getLong(idxId)
                } else null)
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "No permission to read calendars", e)
        } catch (e: Exception) {
            Log.e(TAG, "Error seeking calendar", e)
        }
        return null
    }

    fun syncEventsToGoogleCalendar(context: Context, events: List<UpcomingEvent>): Int {
        val calId = getPrimaryCalendarId(context) ?: return -1
        
        // Step 1: Clean up previously synced events to prevent duplication
        deleteSyncedEvents(context, calId)

        // Step 2: Insert the current batch of active events with standard reminders
        var successCount = 0
        events.forEach { event ->
            try {
                val startEpoch = event.date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                val endEpoch = startEpoch + (24 * 60 * 60 * 1000) // All day

                val eventValues = ContentValues().apply {
                    put(CalendarContract.Events.CALENDAR_ID, calId)
                    put(CalendarContract.Events.TITLE, event.title)
                    put(CalendarContract.Events.DESCRIPTION, "${event.subtitle}\n\n$SYNC_MARKER")
                    put(CalendarContract.Events.DTSTART, startEpoch)
                    put(CalendarContract.Events.DTEND, endEpoch)
                    put(CalendarContract.Events.ALL_DAY, 1)
                    put(CalendarContract.Events.EVENT_TIMEZONE, TimeZone.getDefault().id)
                }

                val eventUri = context.contentResolver.insert(CalendarContract.Events.CONTENT_URI, eventValues)
                if (eventUri != null) {
                    successCount++
                    val eventId = ContentUris.parseId(eventUri)

                    // Add dynamic reminder for push notifications: 1 day before
                    val reminderValues = ContentValues().apply {
                        put(CalendarContract.Reminders.EVENT_ID, eventId)
                        put(CalendarContract.Reminders.METHOD, CalendarContract.Reminders.METHOD_ALERT)
                        put(CalendarContract.Reminders.MINUTES, 1440) // 1 day before
                    }
                    context.contentResolver.insert(CalendarContract.Reminders.CONTENT_URI, reminderValues)
                    
                    // Same-day reminder (sound at event time or event day)
                    val baseReminder = ContentValues().apply {
                        put(CalendarContract.Reminders.EVENT_ID, eventId)
                        put(CalendarContract.Reminders.METHOD, CalendarContract.Reminders.METHOD_ALERT)
                        put(CalendarContract.Reminders.MINUTES, 0) // Exact day morning
                    }
                    context.contentResolver.insert(CalendarContract.Reminders.CONTENT_URI, baseReminder)
                }
            } catch (e: SecurityException) {
                Log.e(TAG, "SecurityException inserting event", e)
                return -2 // Permission missing
            } catch (e: Exception) {
                Log.e(TAG, "Error inserting event", e)
            }
        }

        return successCount
    }

    fun deleteSyncedEvents(context: Context, calId: Long) {
        val selection = "${CalendarContract.Events.CALENDAR_ID} = ? AND ${CalendarContract.Events.DESCRIPTION} LIKE ?"
        val selectionArgs = arrayOf(calId.toString(), "%$SYNC_MARKER%")
        try {
            context.contentResolver.delete(
                CalendarContract.Events.CONTENT_URI,
                selection,
                selectionArgs
            )
        } catch (e: SecurityException) {
            Log.e(TAG, "No permission to modify calendars", e)
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting legacy events", e)
        }
    }
}

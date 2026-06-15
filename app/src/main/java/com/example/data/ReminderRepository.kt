package com.example.data

import kotlinx.coroutines.flow.Flow

class ReminderRepository(private val appDao: AppDao) {
    val allContacts: Flow<List<Contact>> = appDao.getAllContacts()
    val allDocuments: Flow<List<Document>> = appDao.getAllDocuments()
    val allMilestones: Flow<List<Milestone>> = appDao.getAllMilestones()

    suspend fun insertContact(contact: Contact) = appDao.insertContact(contact)
    suspend fun updateContact(contact: Contact) = appDao.updateContact(contact)
    suspend fun deleteContact(contact: Contact) = appDao.deleteContact(contact)
    suspend fun getContactById(id: Int) = appDao.getContactById(id)

    suspend fun insertDocument(document: Document) = appDao.insertDocument(document)
    suspend fun updateDocument(document: Document) = appDao.updateDocument(document)
    suspend fun deleteDocument(document: Document) = appDao.deleteDocument(document)

    suspend fun insertMilestone(milestone: Milestone) = appDao.insertMilestone(milestone)
    suspend fun updateMilestone(milestone: Milestone) = appDao.updateMilestone(milestone)
    suspend fun deleteMilestone(milestone: Milestone) = appDao.deleteMilestone(milestone)
}

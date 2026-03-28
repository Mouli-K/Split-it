package com.mouli.splitit.data

import android.content.ContentResolver
import android.content.Context
import android.database.Cursor
import android.provider.ContactsContract
import com.mouli.splitit.core.DeviceContact

interface ContactsRepository {
    suspend fun search(query: String): List<DeviceContact>
}

class AndroidContactsRepository(
    private val context: Context,
) : ContactsRepository {

    override suspend fun search(query: String): List<DeviceContact> {
        val normalized = query.trim()
        if (normalized.isBlank()) return emptyList()

        val contacts = linkedMapOf<String, DeviceContact>()
        searchEmails(context.contentResolver, normalized, contacts)
        searchPhones(context.contentResolver, normalized, contacts)
        return contacts.values.take(20)
    }

    private fun searchEmails(
        resolver: ContentResolver,
        query: String,
        contacts: MutableMap<String, DeviceContact>,
    ) {
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Email.CONTACT_ID,
            ContactsContract.CommonDataKinds.Email.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Email.ADDRESS,
        )

        resolver.query(
            ContactsContract.CommonDataKinds.Email.CONTENT_URI,
            projection,
            "${ContactsContract.CommonDataKinds.Email.DISPLAY_NAME} LIKE ? OR ${ContactsContract.CommonDataKinds.Email.ADDRESS} LIKE ?",
            arrayOf("%$query%", "%$query%"),
            "${ContactsContract.CommonDataKinds.Email.DISPLAY_NAME} ASC",
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getStringOrNull(0) ?: continue
                val name = cursor.getStringOrNull(1) ?: "Unknown"
                val email = cursor.getStringOrNull(2)
                contacts[id] = DeviceContact(
                    id = id,
                    name = name,
                    email = email,
                    phone = contacts[id]?.phone,
                )
            }
        }
    }

    private fun searchPhones(
        resolver: ContentResolver,
        query: String,
        contacts: MutableMap<String, DeviceContact>,
    ) {
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
        )

        resolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            projection,
            "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ? OR ${ContactsContract.CommonDataKinds.Phone.NUMBER} LIKE ?",
            arrayOf("%$query%", "%$query%"),
            "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC",
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getStringOrNull(0) ?: continue
                val name = cursor.getStringOrNull(1) ?: "Unknown"
                val phone = cursor.getStringOrNull(2)
                val existing = contacts[id]
                contacts[id] = DeviceContact(
                    id = id,
                    name = existing?.name ?: name,
                    email = existing?.email,
                    phone = phone,
                )
            }
        }
    }
}

private fun Cursor.getStringOrNull(index: Int): String? = if (isNull(index)) null else getString(index)


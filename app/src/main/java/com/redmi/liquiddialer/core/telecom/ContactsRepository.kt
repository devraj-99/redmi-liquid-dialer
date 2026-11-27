package com.redmi.liquiddialer.core.telecom

import android.annotation.SuppressLint
import android.content.Context
import android.provider.ContactsContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ContactsRepository(private val context: Context) {

    private val t9Map = mapOf(
        'a' to '2', 'b' to '2', 'c' to '2',
        'd' to '3', 'e' to '3', 'f' to '3',
        'g' to '4', 'h' to '4', 'i' to '4',
        'j' to '5', 'k' to '5', 'l' to '5',
        'm' to '6', 'n' to '6', 'o' to '6',
        'p' to '7', 'q' to '7', 'r' to '7', 's' to '7',
        't' to '8', 'u' to '8', 'v' to '8',
        'w' to '9', 'x' to '9', 'y' to '9', 'z' to '9'
    )

    @SuppressLint("Range")
    suspend fun getContacts(): List<ContactItem> = withContext(Dispatchers.IO) {
        val list = mutableListOf<ContactItem>()
        try {
            val cursor = context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER,
                    ContactsContract.CommonDataKinds.Phone.PHOTO_URI
                ),
                null,
                null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
            )

            cursor?.use { c ->
                while (c.moveToNext()) {
                    val id = c.getLong(c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.CONTACT_ID))
                    val name = c.getString(c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)) ?: "Unnamed"
                    val number = c.getString(c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)) ?: ""
                    val photoUri = c.getString(c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.PHOTO_URI))
                    list.add(ContactItem(id, name, number, photoUri))
                }
            }
        } catch (e: Exception) {
            return@withContext getSampleContacts()
        }
        if (list.isEmpty()) {
            return@withContext getSampleContacts()
        }
        list
    }

    fun searchT9(contacts: List<ContactItem>, query: String): List<ContactItem> {
        if (query.isBlank()) return contacts
        val cleanQuery = query.filter { it.isDigit() }

        return contacts.filter { contact ->
            val numberMatch = contact.number.filter { it.isDigit() }.contains(cleanQuery)
            val nameT9 = contact.name.lowercase().mapNotNull { t9Map[it] }.joinToString("")
            numberMatch || nameT9.contains(cleanQuery)
        }
    }

    private fun getSampleContacts(): List<ContactItem> {
        return listOf(
            ContactItem(1, "Amit Patel", "+91 98220 11223"),
            ContactItem(2, "Ananya Roy", "+91 97711 22334"),
            ContactItem(3, "Deepak Joshi", "+91 97654 32109"),
            ContactItem(4, "Karan Malhotra", "+91 98111 55667"),
            ContactItem(5, "Pooja Verma", "+91 99887 76655"),
            ContactItem(6, "Rahul Sharma", "+91 98765 00001"),
            ContactItem(7, "Ramesh Sharma", "+91 98765 43210"),
            ContactItem(8, "Rohit Kumar", "+91 98450 99887"),
            ContactItem(9, "Sneha Kapoor", "+91 99000 11223"),
            ContactItem(10, "Vikram Singh", "+91 98333 44556")
        )
    }
}

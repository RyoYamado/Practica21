package com.example.practica21_pavlenko

import android.app.Application
import android.content.ContentValues
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class UserViewModel(application: Application) : AndroidViewModel(application) {

    private val dbHelper = DatabaseHelper(application)

    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users: StateFlow<List<User>> = _users.asStateFlow()

    init {
        loadUsers()
    }

    fun loadUsers() {
        viewModelScope.launch {
            val list = withContext(Dispatchers.IO) {
                val db = dbHelper.readableDatabase
                val cursor = db.rawQuery("SELECT * FROM ${DatabaseHelper.TABLE}", null)
                val users = mutableListOf<User>()
                if (cursor.moveToFirst()) {
                    do {
                        val id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID))
                        val name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME))
                        val year = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_YEAR))
                        users.add(User(id, name, year))
                    } while (cursor.moveToNext())
                }
                cursor.close()
                db.close()
                users
            }
            _users.value = list
        }
    }

    fun getUserById(id: Long, callback: (User?) -> Unit) {
        viewModelScope.launch {
            val user = withContext(Dispatchers.IO) {
                val db = dbHelper.readableDatabase
                val cursor = db.rawQuery(
                    "SELECT * FROM ${DatabaseHelper.TABLE} WHERE ${DatabaseHelper.COLUMN_ID}=?",
                    arrayOf(id.toString())
                )
                val result = if (cursor.moveToFirst()) {
                    User(
                        cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_YEAR))
                    )
                } else null
                cursor.close()
                db.close()
                result
            }
            callback(user)
        }
    }

    fun addUser(name: String, year: Int) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val db = dbHelper.writableDatabase
                val cv = ContentValues().apply {
                    put(DatabaseHelper.COLUMN_NAME, name)
                    put(DatabaseHelper.COLUMN_YEAR, year)
                }
                db.insert(DatabaseHelper.TABLE, null, cv)
                db.close()
            }
            loadUsers()
        }
    }

    fun updateUser(id: Long, name: String, year: Int) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val db = dbHelper.writableDatabase
                val cv = ContentValues().apply {
                    put(DatabaseHelper.COLUMN_NAME, name)
                    put(DatabaseHelper.COLUMN_YEAR, year)
                }
                db.update(DatabaseHelper.TABLE, cv, "${DatabaseHelper.COLUMN_ID}=?", arrayOf(id.toString()))
                db.close()
            }
            loadUsers()
        }
    }

    fun deleteUser(id: Long) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val db = dbHelper.writableDatabase
                db.delete(DatabaseHelper.TABLE, "${DatabaseHelper.COLUMN_ID}=?", arrayOf(id.toString()))
                db.close()
            }
            loadUsers()
        }
    }
}
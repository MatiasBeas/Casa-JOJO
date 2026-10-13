package com.example.nuestraapp.data.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [UsuarioEntity:: class],
    version = 2,
    exportSchema = false)
abstract class AppDataBase : RoomDatabase(){
    abstract fun usuarioDao(): UsuarioDao

    companion object{
        @Volatile
        private var instance : AppDataBase?= null

        fun getInstance(context: Context): AppDataBase{
            return  instance ?: synchronized(this){
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDataBase::class.java,
                    "usuarios_bd"
                ).build().also { instance= it }
            }
        }
    }

}
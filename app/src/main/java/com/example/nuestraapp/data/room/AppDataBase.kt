package com.example.nuestraapp.data.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

private val MIGRACION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `pedidos` (" +
                    "`id` INTEGER NOT NULL, `cliente` TEXT NOT NULL, `plato` TEXT NOT NULL, " +
                    "`cantidad` INTEGER NOT NULL, `detalle` TEXT NOT NULL, `notas` TEXT NOT NULL, " +
                    "`pago` TEXT NOT NULL, `hora` TEXT NOT NULL, `total` INTEGER NOT NULL, " +
                    "`estado` TEXT NOT NULL, `pagado` INTEGER NOT NULL, `visto` INTEGER NOT NULL, " +
                    "`notificadoListo` INTEGER NOT NULL, PRIMARY KEY(`id`))"
        )
    }
}

@Database(
    entities = [UsuarioEntity::class, PedidoEntity::class],
    version = 3,
    exportSchema = false
)
abstract class AppDataBase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun pedidoDao(): PedidoDao

    companion object {
        @Volatile
        private var instance: AppDataBase? = null

        fun getInstance(context: Context): AppDataBase {
            return instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDataBase::class.java,
                    "usuarios_bd"
                )
                    .addMigrations(MIGRACION_2_3)
                    .build().also { instance = it }
            }
        }
    }
}
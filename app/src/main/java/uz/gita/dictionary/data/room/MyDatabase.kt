package uz.gita.dictionary.data.room

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import uz.gita.dictionary.app.MyApp
import uz.gita.dictionary.data.dao.WordDao
import uz.gita.dictionary.data.model.WordEntity


@Database(entities = [WordEntity::class], version = 1)
abstract class WordDataBase : RoomDatabase() {
    abstract fun wordDao(): WordDao

    companion object {
        private var instance: WordDataBase? = null
        fun getInstance(): WordDataBase {
            if (instance == null) {
                instance =
                    Room.databaseBuilder(MyApp.context, WordDataBase::class.java, "wordDataBase.db")
                        .createFromAsset("dictionary.db")
                        .allowMainThreadQueries()
                        .build()
            }
            return instance!!
        }
    }
}
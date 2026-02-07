package uz.gita.dictionary.data.dao

import android.database.Cursor
import androidx.room.Dao
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import uz.gita.dictionary.data.model.WordEntity

@Dao
interface WordDao {
    @Query("SELECT * FROM dictionary ORDER by Lower(english)")
    fun getAllEngWords(): Cursor

    @Query("SELECT * FROM dictionary ORDER by Lower(uzbek)")
    fun getAllUzWords(): Cursor

    @Query("SELECT * FROM dictionary WHERE dictionary.is_favourite == 1")
    fun getAllFavouriteWords(): Cursor

    @Query("SELECT * FROM dictionary WHERE dictionary.english LIKE '%'|| :query || '%' ")
    fun searchEnglishWord(query: String): Cursor

    @Query("SELECT * FROM dictionary WHERE dictionary.uzbek LIKE '%'|| :query || '%' ")
    fun searchUzbekWord(query: String): Cursor

    @Update(onConflict = OnConflictStrategy.IGNORE)
    fun updateWord(wordEntity: WordEntity)
}
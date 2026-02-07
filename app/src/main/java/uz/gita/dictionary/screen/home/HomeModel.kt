package uz.gita.dictionary.screen.home

import android.database.Cursor
import uz.gita.dictionary.data.model.WordEntity
import uz.gita.dictionary.data.room.WordDataBase

class HomeModel : HomeContract.Model {
    private val dao = WordDataBase.getInstance().wordDao()

    override fun getAllUzbek(): Cursor {
        return dao.getAllUzWords()
    }

    override fun getAllEnglish(): Cursor {
        return dao.getAllEngWords()
    }

    override fun updateWord(wordEntity: WordEntity) {
        dao.updateWord(wordEntity)
    }

    override fun searUzbek(query: String): Cursor {
        return dao.searchUzbekWord(query)
    }

    override fun searEnglish(query: String): Cursor {
      return  dao.searchEnglishWord(query)
    }
}
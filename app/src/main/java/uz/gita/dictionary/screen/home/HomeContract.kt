package uz.gita.dictionary.screen.home

import android.database.Cursor
import uz.gita.dictionary.data.model.WordEntity

interface HomeContract {
    interface Model{

        fun getAllUzbek():Cursor
        fun getAllEnglish():Cursor
        fun updateWord(wordEntity: WordEntity)
        fun searUzbek(query : String):Cursor
        fun searEnglish(query : String):Cursor
    }

    interface View{
        fun updateLanguage(bool : Boolean)
        fun updateList(cursor: Cursor)
        fun openWordScreen(wordEntity: WordEntity)
        fun openFavouriteScreen()
        fun openInfoScreen()
    }

    interface Presenter{
        fun clickWord(wordEntity: WordEntity)
        fun clickFavourite(wordEntity: WordEntity)
        fun searchQuery(query: String)
        fun updateWord(wordEntity: WordEntity)
        fun clickLanguage()
        fun clickFavouriteScreen()
        fun clickInfoScreen()
    }
}
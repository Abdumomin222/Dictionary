package uz.gita.dictionary.screen.home

import android.database.Cursor
import uz.gita.dictionary.app.MyApp
import uz.gita.dictionary.data.model.WordEntity

class HomePresenter (val view : HomeContract.View): HomeContract.Presenter {
    val model : HomeContract.Model = HomeModel()
    val preferences = MyApp.preferences

    var isEnglish = true

    init {
        isEnglish = preferences.getBoolean("isEng",false)
        view.updateList(getWord())
        view.updateLanguage(isEnglish)
    }

    fun getWord() : Cursor{
        return if (isEnglish) model.getAllEnglish()
        else model.getAllUzbek()
    }

    override fun clickWord(wordEntity: WordEntity) {
        view.openWordScreen(wordEntity)
    }

    override fun clickFavourite(wordEntity: WordEntity) {
        model.updateWord(wordEntity.copy(isFavourite = if (wordEntity.isFavourite == 1) 0 else 1))
        view.updateList(getWord())    }

    override fun searchQuery(query: String) {
        if (isEnglish){
            view.updateList(model.searEnglish(query))
        }else{
            view.updateList(model.searUzbek(query))
        }
    }

    override fun updateWord(wordEntity: WordEntity) {
        model.updateWord(wordEntity)
//        view.updateList(getWord())
    }

    override fun clickLanguage() {
        isEnglish = !isEnglish
        preferences.edit().putBoolean("isEng", isEnglish).apply()
        view.updateList(getWord())
        view.updateLanguage(isEnglish)
    }

    override fun clickFavouriteScreen() {
        view.openFavouriteScreen()
    }

    override fun clickInfoScreen() {
        view.openInfoScreen()
    }
}
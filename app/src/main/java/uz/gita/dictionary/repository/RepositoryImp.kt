//package uz.gita.dictionary.repository
//
//import android.content.Context
//import uz.gita.dictionary.data.model.DictionaryModel
//import uz.gita.dictionary.data.room.DictionaryDatabase
//
//class RepositoryImp private constructor(private val db : DictionaryDatabase) : Repository{
//
//        companion object {
//            private var INSTANCE: RepositoryImp? = null
//
//            fun getInstance(context: Context): RepositoryImp {
//                if (INSTANCE == null) {
//                    INSTANCE = RepositoryImp(DictionaryDatabase.getInstance())
//                }
//                return INSTANCE!!
//            }
//        }
//
//    override suspend fun getAllWords(): List<DictionaryModel> {
//       return db.getDao().getAllWords()
//    }
//
//
//    override fun getWordById(id: Int): DictionaryModel {
//        TODO("Not yet implemented")
//    }
//
//    override fun updateFavourite(id: Int, isFavourite: String) {
//        TODO("Not yet implemented")
//    }
//
//}
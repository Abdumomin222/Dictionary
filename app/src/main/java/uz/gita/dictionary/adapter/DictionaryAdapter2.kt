package uz.gita.dictionary.adapter
import android.annotation.SuppressLint
import android.database.Cursor
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import uz.gita.dictionary.R
import uz.gita.dictionary.app.MyApp
import uz.gita.dictionary.data.model.WordEntity
import uz.gita.dictionary.databinding.ItemWordBinding
import uz.gita.dictionary.extentions.createSpannable

class DictionaryAdapter2() : RecyclerView.Adapter<DictionaryAdapter2.DictionaryViewHolder>() {
    private var cursor: Cursor? = null
    private var isEng = MyApp.preferences.getBoolean("isEng", false)
    private lateinit var listener: (WordEntity) -> Unit
    private lateinit var updateListener: (WordEntity) -> Unit
    private lateinit var speakListener : ((String,String) -> Unit)

    fun setOnSpeakListener(block : (String,String) -> Unit){
        speakListener = block
    }

    @SuppressLint("Range")
    inner class DictionaryViewHolder(val binding: ItemWordBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(wordEntity: WordEntity, position: Int) {
            binding.itemWord.text = if (isEng) wordEntity.english?.createSpannable(spanText) else wordEntity.uzbek?.createSpannable(spanText)
            itemView.setOnClickListener {
                cursor?.let {
                    cursor!!.moveToPosition(position)
                    val id = cursor!!.getInt(cursor!!.getColumnIndex("id"))
                    val english = cursor!!.getString(cursor!!.getColumnIndex("english"))
                    val type = cursor!!.getString(cursor!!.getColumnIndex("type"))
                    val transcript = cursor!!.getString(cursor!!.getColumnIndex("transcript"))
                    val uzbek = cursor!!.getString(cursor!!.getColumnIndex("uzbek"))
                    val countable = cursor!!.getString(cursor!!.getColumnIndex("countable"))
                    val isFavourite = cursor!!.getInt(cursor!!.getColumnIndex("is_favourite"))
                    listener.invoke(
                        WordEntity(id, english, type, transcript, uzbek, countable, isFavourite))
                }
            }
            binding.favourite.setBackgroundResource(if (wordEntity.isFavourite == 1) R.drawable.ic_favourite_select else R.drawable.ic_favourite)
            binding.favourite.setOnClickListener {
                if (wordEntity.isFavourite == 1) {
                    wordEntity.isFavourite = 0
                    binding.favourite.setBackgroundResource(R.drawable.ic_favourite)
                    updateListener.invoke(wordEntity)
                } else {
                    wordEntity.isFavourite = 1
                    binding.favourite.setBackgroundResource(R.drawable.ic_favourite_select)
                    updateListener.invoke(wordEntity)
                }
            }
            binding.ibSpeak.setOnClickListener{
                wordEntity.english?.let { it1 -> wordEntity.uzbek?.let { it2 ->
                    speakListener?.invoke(it1,
                        it2
                    )
                } }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DictionaryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_word, parent, false)
        return DictionaryViewHolder(ItemWordBinding.bind(view))
    }

    override fun getItemCount(): Int = cursor?.count ?: 0

    @SuppressLint("Range")
    override fun onBindViewHolder(holder: DictionaryViewHolder, position: Int) {
        cursor?.let {
            cursor!!.moveToPosition(position)
            val id = cursor!!.getInt(cursor!!.getColumnIndex("id"))
            val english = cursor!!.getString(cursor!!.getColumnIndex("english"))
            val type = cursor!!.getString(cursor!!.getColumnIndex("type"))
            val transcript = cursor!!.getString(cursor!!.getColumnIndex("transcript"))
            val uzbek = cursor!!.getString(cursor!!.getColumnIndex("uzbek"))
            val countable = cursor!!.getString(cursor!!.getColumnIndex("countable"))
            val isFavourite = cursor!!.getInt(cursor!!.getColumnIndex("is_favourite"))
            holder.bind(WordEntity(id, english, type, transcript, uzbek, countable, isFavourite), position)

        }
    }

    fun submitCursor(cursor: Cursor) {
        this.cursor = cursor
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateLang(isEng: Boolean) {
        this.isEng = isEng
        notifyDataSetChanged()
    }


    fun setOnListener(listener: (WordEntity) -> Unit) {
        this.listener = listener
    }

    fun setUpdateListener1(listener: (WordEntity) -> Unit) {
        this.updateListener = listener
    }

    private var spanText = ""

    fun setSpanText(text: String) {
        spanText = text
    }
}
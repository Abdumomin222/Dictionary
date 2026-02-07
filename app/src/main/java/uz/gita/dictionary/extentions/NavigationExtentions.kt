package uz.gita.dictionary.extentions
import android.graphics.Color
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import uz.gita.dictionary.R
import java.util.UUID


fun FragmentActivity.addScreen(fm:Fragment){
    supportFragmentManager.beginTransaction()
        .add(R.id.main,fm)
        .commit()
}

fun FragmentActivity.editScreen(fm:Fragment){
    supportFragmentManager.beginTransaction()
        .add(R.id.main,fm)
        .commit()
}

fun FragmentActivity.popBackStack() {
    supportFragmentManager.popBackStack()
}

fun FragmentActivity.openFragment(
    fragment: Fragment,
    containerId: Int = R.id.main,
    addToBackStack: Boolean = true
) {
    val transaction = supportFragmentManager.beginTransaction()
        .replace(containerId, fragment)

    if (addToBackStack) {
        transaction.addToBackStack(null)
    }
    transaction.commit()
}

fun Fragment.openScreenSaveStack(fm:Fragment,arg:Bundle? = null){
    fm.arguments = arg
    requireActivity().openScreenSaveStack(fm)
}


fun FragmentActivity.openScreenSaveStack(fm: Fragment) {
    supportFragmentManager.beginTransaction()
        .replace(R.id.main, fm)
        .addToBackStack(UUID.randomUUID().toString())
        .commit()
}


fun String.createSpannable(query: String): SpannableString {
    val spannable = SpannableString(this)
    val startIndex = this.indexOf(query)
    val endIndex = startIndex + query.length
    if (startIndex < 0 || endIndex > this.length) return spannable
    spannable.setSpan(
        ForegroundColorSpan(Color.GREEN),
        startIndex, // start
        endIndex, // end
        Spannable.SPAN_EXCLUSIVE_INCLUSIVE
    )
    return spannable
}




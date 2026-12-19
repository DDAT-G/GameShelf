package com.example.gameshelf.ui
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.gameshelf.data.AppDatabase
val statuses = listOf("미플레이", "플레이 중", "완료")
val platforms = listOf("PC", "PS5", "PS4", "Switch", "Xbox", "모바일", "기타")
fun Spinner.options(values: List<String>) {
    adapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, values).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
}
fun Fragment.db() = AppDatabase.get(requireContext())
fun Fragment.message(text: String) = Toast.makeText(requireContext(), text, Toast.LENGTH_SHORT).show()

package com.example.gameshelf.ui
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.gameshelf.R
import com.example.gameshelf.data.GameEntity
import com.example.gameshelf.databinding.FragmentGameFormBinding
import kotlinx.coroutines.launch
class GameFormFragment : Fragment(R.layout.fragment_game_form) {
    private var binding: FragmentGameFormBinding? = null
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = FragmentGameFormBinding.bind(view); binding = b
        val id = arguments?.getLong("gameId") ?: 0L
        b.heading.text = if (id == 0L) "게임 등록" else "게임 정보 수정"
        b.platform.options(platforms); b.status.options(statuses)
        b.cancel.setOnClickListener { findNavController().popBackStack() }
        if (id != 0L) {
            b.save.isEnabled = false
            viewLifecycleOwner.lifecycleScope.launch {
                val game = db().games().find(id)
                if (game == null) { message("게임을 찾을 수 없습니다."); findNavController().popBackStack(); return@launch }
                if (savedInstanceState == null) {
                    b.title.setText(game.title); b.genre.setText(game.genre); b.memo.setText(game.memo); b.rating.rating = game.rating
                    b.platform.setSelection(platforms.indexOf(game.platform).coerceAtLeast(0)); b.status.setSelection(statuses.indexOf(game.status).coerceAtLeast(0))
                }
                b.save.isEnabled = true
            }
        }
        b.save.setOnClickListener {
            val title = b.title.text.toString().trim()
            if (title.isEmpty()) { b.title.error = "게임명을 입력하세요."; return@setOnClickListener }
            val game = GameEntity(id, title, b.platform.selectedItem.toString(), b.genre.text.toString().trim(), b.status.selectedItem.toString(), b.rating.rating, b.memo.text.toString().trim())
            b.save.isEnabled = false
            viewLifecycleOwner.lifecycleScope.launch {
                if (id == 0L) db().games().insert(game) else db().games().update(game)
                message("저장되었습니다."); findNavController().popBackStack()
            }
        }
    }
    override fun onDestroyView() { binding = null; super.onDestroyView() }
}

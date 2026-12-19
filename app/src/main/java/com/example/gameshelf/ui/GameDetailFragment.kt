package com.example.gameshelf.ui
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.gameshelf.R
import com.example.gameshelf.data.GameEntity
import com.example.gameshelf.databinding.FragmentGameDetailBinding
import com.example.gameshelf.util.*
import kotlinx.coroutines.launch
class GameDetailFragment : Fragment(R.layout.fragment_game_detail) {
    private var binding: FragmentGameDetailBinding? = null
    private var game: GameEntity? = null
    private val gameId get() = requireArguments().getLong("gameId")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = FragmentGameDetailBinding.bind(view); binding = b
        b.back.setOnClickListener { findNavController().popBackStack() }
        b.records.setOnClickListener { if (game != null) findNavController().navigate(R.id.detail_to_records, bundleOf("gameId" to gameId)) }
        b.edit.setOnClickListener { if (game != null) findNavController().navigate(R.id.detail_to_form, bundleOf("gameId" to gameId)) }
        b.delete.setOnClickListener {
            val selected = game ?: return@setOnClickListener
            AlertDialog.Builder(requireContext()).setTitle("게임 삭제").setMessage("게임과 연결된 플레이 기록, 업적이 모두 삭제됩니다.")
                .setNegativeButton("취소", null).setPositiveButton("삭제") { _, _ ->
                    viewLifecycleOwner.lifecycleScope.launch { db().games().delete(selected); findNavController().popBackStack() }
                }.show()
        }
    }
    override fun onResume() {
        super.onResume()
        viewLifecycleOwner.lifecycleScope.launch {
            val database = db(); val selected = database.games().find(gameId)
            if (selected == null) { message("게임을 찾을 수 없습니다."); findNavController().popBackStack(); return@launch }
            val total = database.plays().total(gameId); val list = database.achievements().list(gameId)
            val b = binding ?: return@launch; game = selected
            b.title.text = selected.title; b.metadata.text = "${selected.platform} · ${selected.genre.ifBlank { "미분류" }}\n${selected.status}"
            b.rating.text = "평점 ${selected.rating}/5"; b.memo.text = "메모: ${selected.memo.ifBlank { "없음" }}"
            b.time.text = duration(total); val done = list.count { it.isUnlocked }; val p = percent(done, list.size)
            b.achievements.text = "$done / ${list.size}  ($p%)"; b.progress.progress = p
        }
    }
    override fun onDestroyView() { binding = null; game = null; super.onDestroyView() }
}

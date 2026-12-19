package com.example.gameshelf.ui
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.gameshelf.R
import com.example.gameshelf.data.GameEntity
import com.example.gameshelf.databinding.FragmentGameListBinding
import kotlinx.coroutines.launch
class GameListFragment : Fragment(R.layout.fragment_game_list) {
    private var binding: FragmentGameListBinding? = null
    private val adapter = EntryAdapter()
    private var data: List<GameEntity> = emptyList()
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = FragmentGameListBinding.bind(view); binding = b
        b.games.layoutManager = LinearLayoutManager(requireContext()); b.games.adapter = adapter
        b.filter.options(listOf("전체 상태") + statuses)
        b.search.doAfterTextChanged { render() }
        b.filter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) = render()
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        b.add.setOnClickListener { findNavController().navigate(R.id.list_to_form) }
    }
    override fun onResume() {
        super.onResume()
        viewLifecycleOwner.lifecycleScope.launch { data = db().games().all(); render() }
    }
    private fun render() {
        val b = binding ?: return
        val query = b.search.text.toString().trim()
        val status = b.filter.selectedItem?.toString() ?: "전체 상태"
        val shown = data.filter { it.title.contains(query, ignoreCase = true) && (status == "전체 상태" || it.status == status) }
        b.summary.text = "전체 ${data.size}개 · 표시 ${shown.size}개"
        b.empty.isVisible = shown.isEmpty()
        b.empty.text = if (data.isEmpty()) "등록된 게임이 없습니다. 아래 버튼으로 추가하세요." else "검색 조건에 맞는 게임이 없습니다."
        adapter.submit(shown.map { game -> Entry(game.title, "${game.platform} · ${game.genre.ifBlank { "미분류" }} · ${game.status}", "평점 ${game.rating}/5  · 상세 보기 ›") {
            if (findNavController().currentDestination?.id == R.id.gameListFragment) findNavController().navigate(R.id.list_to_detail, bundleOf("gameId" to game.gameId))
        } })
    }
    override fun onDestroyView() { binding?.games?.adapter = null; binding = null; super.onDestroyView() }
}

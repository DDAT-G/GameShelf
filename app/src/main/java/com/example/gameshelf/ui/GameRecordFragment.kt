package com.example.gameshelf.ui
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.CheckBox
import android.text.InputType
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.gameshelf.R
import com.example.gameshelf.data.*
import com.example.gameshelf.databinding.FragmentGameRecordBinding
import com.example.gameshelf.util.*
import kotlinx.coroutines.launch
class GameRecordFragment : Fragment(R.layout.fragment_game_record) {
    private var binding: FragmentGameRecordBinding? = null
    private val adapter = EntryAdapter()
    private var showAchievements = false
    private val id get() = requireArguments().getLong("gameId")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = FragmentGameRecordBinding.bind(view); binding = b
        showAchievements = savedInstanceState?.getBoolean("achievements") ?: false
        b.items.layoutManager = LinearLayoutManager(requireContext()); b.items.adapter = adapter
        b.back.setOnClickListener { findNavController().popBackStack() }
        b.plays.setOnClickListener { showAchievements = false; refresh() }
        b.achievements.setOnClickListener { showAchievements = true; refresh() }
        b.add.setOnClickListener { if (showAchievements) achievementDialog(null) else playDialog(null) }
        refresh()
    }
    override fun onSaveInstanceState(outState: Bundle) { super.onSaveInstanceState(outState); outState.putBoolean("achievements", showAchievements) }
    private fun refresh() {
        viewLifecycleOwner.lifecycleScope.launch {
            val database = db(); val game = database.games().find(id)
            if (game == null) { findNavController().popBackStack(); return@launch }
            val plays = database.plays().list(id); val achievements = database.achievements().list(id)
            val b = binding ?: return@launch
            val done = achievements.count { it.isUnlocked }
            b.heading.text = game.title; b.summary.text = "누적 ${duration(plays.sumOf { it.playMinutes.toLong() })}\n업적 $done / ${achievements.size} (${percent(done, achievements.size)}%)"
            b.section.text = if (showAchievements) "업적 목록" else "플레이 기록"
            b.add.text = if (showAchievements) "＋ 업적 추가" else "＋ 플레이 기록 추가"
            val rows = if (showAchievements) achievements.map { a -> Entry(if(a.isUnlocked) "✓ ${a.name}" else "○ ${a.name}", if(a.isUnlocked) "달성일: ${a.unlockedDate ?: "미입력"}" else "미달성", "${a.memo}  · 탭하여 관리") { achievementDialog(a) } }
            else plays.map { p -> Entry(p.playDate, duration(p.playMinutes.toLong()), "${p.note}  · 탭하여 수정/삭제") { playDialog(p) } }
            b.empty.isVisible = rows.isEmpty(); adapter.submit(rows)
        }
    }
    private fun fields(): LinearLayout = LinearLayout(requireContext()).apply { orientation = LinearLayout.VERTICAL; val pad = (20 * resources.displayMetrics.density).toInt(); setPadding(pad, 8, pad, 0) }
    private fun field(box: LinearLayout, hintText: String, value: String, type: Int = InputType.TYPE_CLASS_TEXT): EditText = EditText(requireContext()).apply { hint = hintText; inputType = type; setText(value); box.addView(this) }
    private fun playDialog(old: PlayRecordEntity?) {
        val box = fields(); val date = field(box,"날짜 YYYY-MM-DD",old?.playDate ?: today()); val minutes = field(box,"플레이 시간(분)",old?.playMinutes?.toString() ?: "",InputType.TYPE_CLASS_NUMBER); val note = field(box,"메모(선택)",old?.note ?: "")
        val builder = AlertDialog.Builder(requireContext()).setTitle(if(old == null) "플레이 기록 추가" else "플레이 기록 수정").setView(box).setNegativeButton("취소",null).setPositiveButton("저장",null)
        if(old != null) builder.setNeutralButton("삭제") { _,_ -> confirmDelete { db().plays().delete(old) } }
        val dialog = builder.create(); dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val d = date.text.toString().trim(); val m = minutes.text.toString().toIntOrNull()
                if(!validDate(d)) { date.error = "올바른 날짜를 입력하세요."; return@setOnClickListener }
                if(m == null || m !in 1..1440) { minutes.error = "1~1440분 사이로 입력하세요."; return@setOnClickListener }
                val record = PlayRecordEntity(old?.recordId ?: 0L,id,d,m,note.text.toString().trim(),old?.createdAt ?: today())
                dialog.dismiss(); viewLifecycleOwner.lifecycleScope.launch { if(old == null) db().plays().insert(record) else db().plays().update(record); refresh() }
            }
        }; dialog.show()
    }
    private fun achievementDialog(old: AchievementEntity?) {
        val box = fields(); val name = field(box,"업적 이름",old?.name ?: ""); val check = CheckBox(requireContext()).apply { text = "달성 완료"; isChecked = old?.isUnlocked ?: false; box.addView(this) }
        val date = field(box,"달성일 YYYY-MM-DD",old?.unlockedDate ?: today()); date.isEnabled = check.isChecked; check.setOnCheckedChangeListener { _, checked -> date.isEnabled = checked }
        val note = field(box,"메모(선택)",old?.memo ?: "")
        val builder = AlertDialog.Builder(requireContext()).setTitle(if(old == null) "업적 추가" else "업적 관리").setView(box).setNegativeButton("취소",null).setPositiveButton("저장",null)
        if(old != null) builder.setNeutralButton("삭제") { _,_ -> confirmDelete { db().achievements().delete(old) } }
        val dialog = builder.create(); dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val n = name.text.toString().trim(); val d = date.text.toString().trim()
                if(n.isEmpty()) { name.error = "업적 이름을 입력하세요."; return@setOnClickListener }
                if(check.isChecked && !validDate(d)) { date.error = "올바른 날짜를 입력하세요."; return@setOnClickListener }
                val a = AchievementEntity(old?.achievementId ?: 0L,id,n,check.isChecked,if(check.isChecked) d else null,note.text.toString().trim())
                dialog.dismiss(); viewLifecycleOwner.lifecycleScope.launch { if(old == null) db().achievements().insert(a) else db().achievements().update(a); refresh() }
            }
        }; dialog.show()
    }
    private fun confirmDelete(action: suspend () -> Unit) {
        AlertDialog.Builder(requireContext()).setTitle("기록 삭제").setMessage("이 기록을 삭제할까요?").setNegativeButton("취소",null).setPositiveButton("삭제") { _,_ -> viewLifecycleOwner.lifecycleScope.launch { action(); refresh() } }.show()
    }
    override fun onDestroyView() { binding?.items?.adapter = null; binding = null; super.onDestroyView() }
}

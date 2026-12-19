package com.example.gameshelf.ui
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.gameshelf.databinding.ItemEntryBinding
data class Entry(val title: String, val subtitle: String, val hint: String, val click: () -> Unit)
class EntryAdapter : RecyclerView.Adapter<EntryAdapter.Holder>() {
    private var rows: List<Entry> = emptyList()
    fun submit(items: List<Entry>) { rows = items; notifyDataSetChanged() }
    class Holder(val binding: ItemEntryBinding) : RecyclerView.ViewHolder(binding.root)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(ItemEntryBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun getItemCount() = rows.size
    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = rows[position]
        holder.binding.apply {
            title.text = item.title; subtitle.text = item.subtitle; hint.text = item.hint
            root.setOnClickListener { item.click() }
        }
    }
}

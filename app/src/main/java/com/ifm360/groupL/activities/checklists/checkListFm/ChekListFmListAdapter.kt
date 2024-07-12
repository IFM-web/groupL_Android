package com.ifm360.groupL.activities.checklists.checkListFm

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.widget.SwitchCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.ifm360.groupL.R
import com.ifm360.groupL.activities.checklists.checklist__model.CheckListFm
import com.ifm360.groupL.adapters.LeaveRecordAdapter
import com.ifm360.groupL.modelclasses.LeaveRecordResponseItem

class ChekListFmListAdapter(
    private val ctx: Context,
    private val checkList: List<CheckListFm>,
   /// private val onSwitchToggle: (CheckListFm, Boolean, String) -> Unit,
    private val onAddPhotoClick: (CheckListFm) -> Unit,
    private val onViewPhotoClick: (CheckListFm) -> Unit
) : RecyclerView.Adapter<ChekListFmListAdapter.CheckListViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CheckListViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.cecklistfm_view, parent, false)
        return CheckListViewHolder(view)
    }

    override fun onBindViewHolder(holder: CheckListViewHolder, position: Int) {
        holder.bind(checkList[position], position)
    }

    override fun getItemCount(): Int {
        return checkList.size
    }

    inner class CheckListViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val questionName: TextView = itemView.findViewById(R.id.work_txt)
        private val addPhoto: Button = itemView.findViewById(R.id.btn_addphotoV)
        private val viewPhoto: Button = itemView.findViewById(R.id.btn_viewPhoto)
        private val remarks: EditText = itemView.findViewById(R.id.userInput_Txt)
      //  private val switchButton: Switch = itemView.findViewById(R.id.switchButton)
        private val statusText:TextView = itemView.findViewById(R.id.statusDone_pending)
        private var currentItem: CheckListFm? = null

        init {
            /*switchButton.setOnCheckedChangeListener { _, isChecked ->
                currentItem?.let {
                    it.isChecked = isChecked
                    onSwitchToggle(it, isChecked, remarks.text.toString())
                    if (isChecked) {
                        statusText.text = "Completed"
                        addPhoto.isClickable = false
                        switchButton.isEnabled = true
                        switchButton.isClickable = false
                        remarks.isClickable = false
                        remarks.isEnabled = false
                    } else {
                        statusText.text = "Pending"
                        addPhoto.isClickable = true
                        remarks.isClickable = true
                        remarks.isEnabled = true
                      //  switchButton.isEnabled = false
                        switchButton.isClickable = true
                    }
                }
            }*/

            addPhoto.setOnClickListener {
                currentItem?.let {
                    onAddPhotoClick(it)
                }
            }
            viewPhoto.setOnClickListener {
                currentItem?.let{
                    onViewPhotoClick(it)
                }
            }

            remarks.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    currentItem?.remarks = s.toString()
                }
            })
        }

        fun bind(item: CheckListFm, position: Int) {
            currentItem = item
            questionName.text = "${position + 1}. ${item.ChecklistName}"
           // switchButton.isChecked = item.isChecked
            remarks.setText(item.remarks)
            /*if (item.isChecked) {
                statusText.text = "Completed"
                addPhoto.isClickable = false
                switchButton.isEnabled = true
                switchButton.isClickable = false
                remarks.isClickable = false
                remarks.isEnabled = false
            } else {
                statusText.text = "Pending"
                addPhoto.isClickable = true
                remarks.isClickable = true
                remarks.isEnabled = true
                switchButton.isClickable = true
            }*/


        }
    }
    fun getUpdatedCheckList(): List<CheckListFm> {
        return checkList
    }
}








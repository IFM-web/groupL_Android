package com.ifm360.grouplapp.task

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.widget.AppCompatTextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.ifm360.groupL.activities.checklists.checklist__model.CheckListModelItem
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CommonClass
import com.ifm360.grouplapp.common.CustomToast
import java.util.Calendar

class ExecutionCkAdapter(
    private val context: Context, private var listener: Clicked) :
    RecyclerView.Adapter<ExecutionCkAdapter.DocumentsViewHolder>() {
    private var retrofitInstance = RetrofitInstance.apiInstance
    var checkList = ArrayList<CheckListModelItem>()
    var switchButton: Switch? = null

    class DocumentsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var workTxt: TextView = itemView.findViewById(R.id.work_txt)
        var statusPendingDone: TextView = itemView.findViewById(R.id.statusDone_pending)
        var addPhoto: Button = itemView.findViewById(R.id.btn_addphoto)
        var viewPhoto: Button = itemView.findViewById(R.id.btn_viewPhoto)
        var switchButton: Switch = itemView.findViewById(R.id.switchButton)
        var userInputText: EditText = itemView.findViewById(R.id.userInput_Txt)
        var spinnerType: ConstraintLayout = itemView.findViewById(R.id.spinnerType)
        var spinnerSpn: Spinner = itemView.findViewById(R.id.spinnerSpn)
        var dateTxt: AppCompatTextView = itemView.findViewById(R.id.dateTxt)
        var timeTxt: AppCompatTextView = itemView.findViewById(R.id.timeTxt)
        var showText: AppCompatTextView = itemView.findViewById(R.id.showText)
        var afterPhotoLL: LinearLayout = itemView.findViewById(R.id.btnsAfter_LL)
        var addAfterPhoto: Button = itemView.findViewById(R.id.btn_addAfterphoto)
        var viewAfterPhoto: Button = itemView.findViewById(R.id.btn_viewAfterPhoto)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DocumentsViewHolder {
        val view =
            DocumentsViewHolder(
                LayoutInflater.from(parent.context)
                    .inflate(R.layout.checklist_for_housekeeping_item, parent, false)
            )

        view.afterPhotoLL.visibility = View.VISIBLE

        view.addPhoto.setOnClickListener {
            listener.onAddPhotoClick(checkList[view.adapterPosition], view.adapterPosition)
        }
        view.viewPhoto.setOnClickListener {
            listener.onViewPhotoClick(checkList[view.adapterPosition], view.adapterPosition)
        }
        view.addAfterPhoto.setOnClickListener {
            listener.onAddAfterPhotoClick(checkList[view.adapterPosition], view.adapterPosition)

        }
        view.viewAfterPhoto.setOnClickListener {
            listener.onViewAfterPhotoClick(checkList[view.adapterPosition], view.adapterPosition)

        }
        /*  view.switchButton.setOnClickListener {
              listener.onSwitchOnClick(checkList[view.adapterPosition],view.adapterPosition,*//*useinputtext*//*)
         }*/

        return view
    }

    override fun getItemCount(): Int {
        return checkList.size
    }

    fun getSwitch(): Switch? {
        return switchButton
    }

    @SuppressLint("ServiceCast")
    override fun onBindViewHolder(holder: DocumentsViewHolder, position: Int) {
        val currentItem = checkList[position]

        holder.workTxt.text = currentItem.ChecklistName
        holder.statusPendingDone.text = currentItem.Status
        Log.d("TAEEEEEEEEEEEEE", "onBindViewHolder: ids ${currentItem.ChecklistAutoID}")

        holder.userInputText.visibility = View.GONE
        holder.spinnerType.visibility = View.GONE
        holder.dateTxt.visibility = View.GONE
        holder.timeTxt.visibility = View.GONE
        holder.showText.visibility = View.GONE
        holder.addPhoto.text = "Add Before Photo"
        holder.viewPhoto.text = "View Before Photo"


        // Hide keyboard when "Enter" is pressed in the userInputText EditText
        holder.userInputText.setOnEditorActionListener { v, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                // Hide the keyboard
                val imm = v.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(v.windowToken, 0)
                holder.userInputText.clearFocus()  // Optionally clear focus after hiding the keyboard
                true
            } else {
                false
            }
        }

        if (currentItem.Status == CommonClass.CHECKLIST_STATUS_PENDING) {
            holder.switchButton.isClickable = true
            holder.switchButton.isChecked = false
            holder.addPhoto.isClickable = true
            holder.userInputText.setText(currentItem.Remarks)
            holder.userInputText.isEnabled = true


            holder.switchButton.setOnClickListener {
                switchButton = holder.switchButton
                val finalRemark = getFinalRemarks(holder).trim()
                if (finalRemark != "") {
                    //CustomToast.showToast(context, finalRemark)
                    listener.onSwitchOnClick(checkList[position], position, finalRemark)
                } else {
                    holder.switchButton.isChecked = false
                }
            }

            for (dataTypeModel in getDataType(currentItem.DataType)) {
                when (dataTypeModel.DataType) {
                    CommonClass.DATA_TYPE_DROP_DOWN -> {
                        val spinnerDataList = dataTypeModel.Value!!.split(",")
                        val adapterSelectionShift = ArrayAdapter(
                            context,
                            com.google.android.material.R.layout.support_simple_spinner_dropdown_item,
                            ArrayList<String>()
                        )
                        adapterSelectionShift.addAll(spinnerDataList)
                        adapterSelectionShift.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        holder.spinnerSpn.adapter = adapterSelectionShift
                        holder.spinnerType.visibility = View.VISIBLE
                    }

                    CommonClass.DATA_TYPE_TEXTVIEW -> {
                        holder.userInputText.visibility = View.VISIBLE

                    }

                    CommonClass.DATA_TYPE_DATE -> {
                        holder.dateTxt.visibility = View.VISIBLE
                        holder.dateTxt.setOnClickListener {
                            datePicker(holder.dateTxt)
                        }
                    }

                    CommonClass.DATA_TYPE_TIME -> {
                        holder.timeTxt.visibility = View.VISIBLE
                        holder.timeTxt.setOnClickListener {
                            timePicker(holder.timeTxt)
                        }
                    }
                }
            }
        } else {
            holder.switchButton.isClickable = false
            holder.switchButton.isChecked = true
            holder.addPhoto.isClickable = false
            holder.showText.text = currentItem.Remarks
            holder.showText.visibility = View.VISIBLE
        }
    }

    private fun datePicker(tv: AppCompatTextView) {
        val c: Calendar = Calendar.getInstance()
        val mYear: Int = c.get(Calendar.YEAR) // current year
        val mMonth: Int = c.get(Calendar.MONTH) // current month
        val mDay: Int = c.get(Calendar.DAY_OF_MONTH) // current day
        // date picker dialog
        DatePickerDialog(context,
            { view, year, monthOfYear, dayOfMonth -> // set day of month , month and year value in the edit text
                tv.text =
                    "${CommonClass.getTwoDigitDate(dayOfMonth)}-${CommonClass.getTwoDigitDate(monthOfYear + 1)}-$year"
            }, mYear, mMonth, mDay).show()
    }

    private fun timePicker(tv: AppCompatTextView) {
        val c: Calendar = Calendar.getInstance()
        TimePickerDialog(context,
            { view, hourOfDay, minute ->
                tv.text = "$hourOfDay:$minute"
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true
        ).show()
    }

    private fun getFinalRemarks(holder: DocumentsViewHolder): String {
        var commaAddedRemarks = ""
        if (holder.dateTxt.visibility == View.VISIBLE) {
            if (holder.dateTxt.text.trim().isEmpty()) {
                CustomToast.showToast(context, "Enter Date")
                return ""
            } else {
                commaAddedRemarks = holder.dateTxt.text.toString().trim()
            }
        }
        if (holder.timeTxt.visibility == View.VISIBLE) {
            if (holder.timeTxt.text.trim().isEmpty()) {
                CustomToast.showToast(context, "Enter Time")
                return ""
            } else {
                if (commaAddedRemarks == "")
                    commaAddedRemarks = holder.timeTxt.text.toString().trim()
                else {
                    commaAddedRemarks += "," + holder.timeTxt.text.toString().trim()
                }
            }
        }
        if (holder.userInputText.visibility == View.VISIBLE) {
            if (holder.userInputText.text.trim().isEmpty()) {
                CustomToast.showToast(context, "Enter Text")
                return ""
            } else {
                if (commaAddedRemarks == "")
                    commaAddedRemarks = holder.userInputText.text.toString().trim()
                else {
                    commaAddedRemarks += "," + holder.userInputText.text.toString().trim()
                }
            }
        }
        if (holder.spinnerType.visibility == View.VISIBLE) {
            if (commaAddedRemarks == "")
                commaAddedRemarks = holder.spinnerSpn.selectedItem.toString()
            else {
                commaAddedRemarks += "," + holder.spinnerSpn.selectedItem.toString().trim()
            }
        }
        return commaAddedRemarks
    }

    private fun getDataType(commaSeparatedDataType: String): ArrayList<DataTypeMasterModel> {
        val listOfDataTypesModel = ArrayList<DataTypeMasterModel>()
        for (dataType in commaSeparatedDataType.split(",")) {
            if (!CommonClass.dataTypeMasterModelList.isNullOrEmpty()) {
                for (dataMasterModel in CommonClass.dataTypeMasterModelList!!) {
                    if (dataMasterModel.DataTypeAutoId == dataType)
                        listOfDataTypesModel.add(dataMasterModel)
                }
            }
        }
        return listOfDataTypesModel
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(newList: List<CheckListModelItem>) {
        // val diffCallback = DocumentsDiffCallback(checkList, newList)
        // val diffResult = DiffUtil.calculateDiff(diffCallback)

        checkList.clear()
        checkList.addAll(newList)

        notifyDataSetChanged()
    }

    interface Clicked {
        fun onAddPhotoClick(checkListModel: CheckListModelItem, position: Int)
        fun onViewPhotoClick(checkListModel: CheckListModelItem, position: Int)

        fun onAddAfterPhotoClick(checkListModel: CheckListModelItem, position: Int)
        fun onViewAfterPhotoClick(checkListModel: CheckListModelItem, position: Int)
        fun onSwitchOnClick(checkListModel: CheckListModelItem, position: Int, text: String)
    }

    fun markStatusToComplete() {

    }
}
package com.ifm360.grouplapp.task

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.ifm360.groupL.activities.tasks.taskapi_response.TaskApiResponseItem
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.databinding.FragmentTodoTaskBinding
import com.ifm360.grouplapp.home.MainActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


class TodoTaskFragment() : Fragment(),
    TasksAdapter.Clicked {
    private lateinit var binding: FragmentTodoTaskBinding
    private lateinit var tasksAdapter: TasksAdapter
    private var siteSelect: String = ""


    private var todoLists: ArrayList<TaskApiResponseItem> = arrayListOf()
    private var isExecutionTask: Boolean = false

    companion object {
        private const val ARG_SITE_SELECT = "arg_site_select"
        private const val ARG_TODO_LIST = "arg_todo_list"
        private const val ARG_IS_EXECUTION_TASK = "arg_is_execution_task"

        fun newInstance(siteSelect: String, todoLists: ArrayList<TaskApiResponseItem>,isExecutionTask: Boolean): TodoTaskFragment {
            val fragment = TodoTaskFragment()
            val args = Bundle().apply {
                putString(ARG_SITE_SELECT, siteSelect)
                // Use putSerializable if your class implements java.io.Serializable instead
                putParcelableArrayList( ARG_TODO_LIST, todoLists)
                putBoolean(ARG_IS_EXECUTION_TASK, isExecutionTask)
            }
            fragment.arguments = args
            return fragment
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 3. Unpack your arguments safely before the views are inflated
        arguments?.let {
            siteSelect = it.getString(TodoTaskFragment.Companion.ARG_SITE_SELECT, "")
            todoLists = it.getParcelableArrayList<TaskApiResponseItem>(TodoTaskFragment.Companion. ARG_TODO_LIST) ?: arrayListOf()
            isExecutionTask = it.getBoolean(TodoTaskFragment.Companion.ARG_IS_EXECUTION_TASK,false)
        }
        println("isExx $isExecutionTask")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_todo_task, container, false)
        tasksAdapter = TasksAdapter(this,R.layout.todo_fragment_item)

        binding.todoRecyclerview.layoutManager = LinearLayoutManager(requireContext())
        binding.todoRecyclerview.adapter = tasksAdapter
        val mList = ArrayList<TaskModel>()
        val currentDate = getFormattedDate()

        if (todoLists.isNotEmpty()) {
            for (i in 0 until todoLists.size) {
                // Safe fallback extraction: convert to int safely, default to loop index if null
                val tourId = todoLists[i].TourAutoID?.toIntOrNull() ?: (i + 1)
                val tourDesc = todoLists[i].TourDesc?.toString() ?: "No Description"

                mList.add(TaskModel(tourId, tourDesc, currentDate, "TODO"))
            }
            tasksAdapter.updateList(mList)
        } else {
            CustomToast.showToast(requireContext(), "No Checklist Found")
            tasksAdapter.updateList(emptyList())
        }

        return binding.root
    }
    private fun getFormattedDate(): String {
        val currentDate = Calendar.getInstance().time
        val dateFormat = SimpleDateFormat("EEE d MMM", Locale.getDefault())
        return dateFormat.format(currentDate)
    }

    override fun onclick(model: TaskModel, position: Int) {
        if(isExecutionTask){
            val intent = Intent(requireContext(), ChecklistExecutionActivity::class.java)
            intent.putExtra("siteSelect", siteSelect)
            intent.putExtra("position", (position+1).toString())
            intent.putExtra("tourCode",model.id.toString())
            intent.putExtra("isExecutionTask",isExecutionTask)
            Log.d("TAGGGGGGGGGGG", "onCreate: 22222.......${model.id}")
            startActivity(intent)

        } else {
            val intent = Intent(requireContext(), CheckListForHousekeeping::class.java)
            intent.putExtra("siteSelect", siteSelect)
            intent.putExtra("position", (position+1).toString())
            intent.putExtra("tourCode",model.id.toString())
            Log.d("TAGGGGGGGGGGG", "onCreate: 22222.......${model.id}")
            startActivity(intent)

        }

    }


}
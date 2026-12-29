package com.ifm360.grouplapp.task

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.ifm360.groupL.activities.tasks.taskapi_response.TaskApiResponseItem
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.databinding.FragmentUpComingTaskBinding
import com.ifm360.grouplapp.home.MainActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


class UpComingTaskFragment : Fragment(), TasksAdapter.Clicked {

    private lateinit var binding: FragmentUpComingTaskBinding
    private lateinit var tasksAdapter: TasksAdapter

    private var siteSelect: String = ""
    private var upcomingLists: ArrayList<TaskApiResponseItem> = arrayListOf()
    private var isExecutionTask: Boolean = false

    // 2. Add the factory pattern companion object
    companion object {
        private const val ARG_SITE_SELECT = "arg_site_select"
        private const val ARG_UPCOMING_LIST = "arg_upcoming_list"
        private const val ARG_IS_EXECUTION_TASK = "arg_is_execution_task"

        fun newInstance(siteSelect: String, upcomingLists: ArrayList<TaskApiResponseItem>,isExecutionTask: Boolean): UpComingTaskFragment {
            val fragment = UpComingTaskFragment()
            val args = Bundle().apply {
                putString(ARG_SITE_SELECT, siteSelect)
                // Use putSerializable if your class implements java.io.Serializable instead
                putParcelableArrayList(ARG_UPCOMING_LIST, upcomingLists)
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
            siteSelect = it.getString(ARG_SITE_SELECT, "")
            upcomingLists = it.getParcelableArrayList<TaskApiResponseItem>(ARG_UPCOMING_LIST) ?: arrayListOf()
            isExecutionTask = it.getBoolean(ARG_IS_EXECUTION_TASK,false)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_up_coming_task, container, false)
        tasksAdapter = TasksAdapter(this, R.layout.upcoming_fragment_item)

        binding.upComingTaskRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.upComingTaskRecyclerView.adapter = tasksAdapter

        val mList = ArrayList<TaskModel>()
        val currentDate = getFormattedDate()

        if (upcomingLists.isNotEmpty()) {
            for (i in 0 until upcomingLists.size) {
                // Fixed a minor bug: you defined var count = 1 inside the loop,
                // meaning it reset back to 1 every iteration. Move it outside or use 'i + 1'
                val count = i + 1
                mList.add(TaskModel(count, upcomingLists[i].TourDesc.toString(), currentDate, "New"))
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
        val intent = Intent(requireContext(), CheckListForHousekeeping::class.java).apply {
            putExtra("siteSelect", siteSelect)
            putExtra("position", (position + 1).toString())
            putExtra("tourCode", model.id)
            putExtra("isExecutionTask",isExecutionTask)
        }
        startActivity(intent)
    }
}


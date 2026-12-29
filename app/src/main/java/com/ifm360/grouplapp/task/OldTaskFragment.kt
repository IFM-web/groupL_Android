package com.ifm360.grouplapp.task

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.FragmentOldTaskBinding
import com.ifm360.grouplapp.menu.eregister.ERegisterFragment
import com.ifm360.grouplapp.shared_preference.SaveUsersInSharedPreference

class OldTaskFragment : Fragment() {
    private lateinit var binding: FragmentOldTaskBinding
    private var pin: String? = null
    private var empId: String? = null
    private var isExecutionTask: Boolean = false

    companion object {
        private const val ARG_PIN = "pin"
        private const val ARG_EMP_ID = "empId"
        private const val CAMERA_PERMISSION_REQUEST_CODE = 100

        fun newInstance(pin: String, empId: String): OldTaskFragment {
            val fragment = OldTaskFragment()
            val args = Bundle()
            args.putString(ARG_PIN, pin)
            args.putString(ARG_EMP_ID, empId)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            pin = it.getString(OldTaskFragment.ARG_PIN)
            empId = it.getString(OldTaskFragment.ARG_EMP_ID)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentOldTaskBinding.inflate(layoutInflater)
        isExecutionTask = arguments?.getBoolean("EXECUTION_TASK", false) ?:false
        println("ISExectuionTask $isExecutionTask")


        binding.englishRadioBtn.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                SaveUsersInSharedPreference.setHindiEnglish(requireContext(),"english")

                //  binding.hindiRadioBtn.isChecked = false
                binding.btnDone.setBackgroundResource(R.drawable.button_back)
                binding.btnDone.setTextColor(resources.getColor(R.color.white))
            }
        }

        binding.btnDone.setOnClickListener {
            languageSelectionDone()
        }


        return binding.root

       // return inflater.inflate(R.layout.fragment_old_task, container, false)
    }

    private fun languageSelectionDone() {

        if (binding.englishRadioBtn.isChecked) {
            var intent = Intent(requireContext(), TaskProfileScreen::class.java)
            intent.putExtra("empId", UserObject.userId)
            intent.putExtra("isExecutionTask",isExecutionTask)
            startActivity(intent)
        }
    }
    private fun isFragmentAttached(): Boolean {
        return isAdded && activity != null
    }


}
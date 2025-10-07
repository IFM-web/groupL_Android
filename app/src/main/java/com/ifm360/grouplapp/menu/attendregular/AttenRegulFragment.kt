package com.ifm360.grouplapp.menu.attendregular

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.databinding.FragmentAttenRegulBinding
import com.ifm360.grouplapp.databinding.FragmentLeaveBinding
import com.ifm360.grouplapp.menu.leaves.LeaveFragment


class AttenRegulFragment : Fragment() {
    private lateinit var binding: FragmentAttenRegulBinding
    private var empId: String? = null
    private var empName: String? = null
    private var pin: String? = null

    companion object {
        private const val ARG_PIN = "pin"
        private const val ARG_EMP_ID = "empId"
        private const val CAMERA_PERMISSION_REQUEST_CODE = 100

        fun newInstance(pin: String, empId: String): AttenRegulFragment {
            val fragment = AttenRegulFragment()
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
            pin = it.getString(AttenRegulFragment.ARG_PIN)
            empId = it.getString(AttenRegulFragment.ARG_EMP_ID)

        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_atten_regul, container, false)

        binding.attendRegul.setOnClickListener {
            val intent = Intent(requireContext(), AttendRegularisation::class.java)
            startActivity(intent)

        }
        binding.attendanceRegulStatus.setOnClickListener {
            val intent = Intent(requireContext(), AttendRegulStatus::class.java)
            startActivity(intent)


        }

        return binding.root
    }


}
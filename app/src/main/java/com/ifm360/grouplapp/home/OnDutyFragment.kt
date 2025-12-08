package com.ifm360.grouplapp.home

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.databinding.FragmentAttenRegulBinding
import com.ifm360.grouplapp.databinding.FragmentOnDutyBinding
import com.ifm360.grouplapp.menu.attendregular.AttenRegulFragment
import com.ifm360.grouplapp.menu.attendregular.AttendRegulStatus
import com.ifm360.grouplapp.menu.attendregular.AttendRegularisation
import com.ifm360.grouplapp.onDuty.ApplyForOnDuty
import com.ifm360.grouplapp.onDuty.OnDutyStatus

class OnDutyFragment : Fragment() {
    private lateinit var binding: FragmentOnDutyBinding
    private var empId: String? = null
    private var empName: String? = null
    private var pin: String? = null

    companion object {
        private const val ARG_PIN = "pin"
        private const val ARG_EMP_ID = "empId"
        private const val CAMERA_PERMISSION_REQUEST_CODE = 100

        fun newInstance(pin: String, empId: String): OnDutyFragment {
            val fragment = OnDutyFragment()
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
            pin = it.getString(OnDutyFragment.ARG_PIN)
            empId = it.getString(OnDutyFragment.ARG_EMP_ID)

        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_on_duty, container, false)

        binding.attendRegul.setOnClickListener {
            val intent = Intent(requireContext(), ApplyForOnDuty::class.java)
            startActivity(intent)

        }
        binding.attendanceRegulStatus.setOnClickListener {
            val intent = Intent(requireContext(), OnDutyStatus::class.java)
            startActivity(intent)


        }

        return binding.root
    }


}
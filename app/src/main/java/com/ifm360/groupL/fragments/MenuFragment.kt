package com.ifm360.groupL.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import com.ifm360.groupL.activities.AttendRegularisation
import com.ifm360.groupL.activities.LeaveScreen
import com.ifm360.groupL.activities.MyDocumentsScreen
import com.ifm360.groupL.activities.SalaryScreen
import com.ifm360.groupL.activities.TaskScreen
import com.ifm360.groupL.shared_preference.SaveUsersInSharedPreference
import com.ifm360.groupL.utils.UserObject
import com.ifm360.groupL.R
import com.ifm360.groupL.databinding.FragmentMenuBinding

class MenuFragment : Fragment() {
    private lateinit var binding: FragmentMenuBinding
    private var pin: String? = null
    private var userName: String? = null
    private var empNumber: String? = null
    private var username: String? = null
    private var designation: String? = null

    companion object {
        private const val ARG_PIN = "pin"
        private const val ARG_USER_NAME = "userName"
        private const val ARG_EMP_NUMBER = "empNumber"

        fun newInstance(pin: String, userName: String, empNumber: String): MenuFragment {
            val fragment = MenuFragment()
            val args = Bundle()
            args.putString(ARG_PIN, pin)
            args.putString(ARG_USER_NAME, userName)
            args.putString(ARG_EMP_NUMBER, empNumber)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            pin = it.getString(ARG_PIN)
            userName = it.getString(ARG_USER_NAME)
            empNumber = it.getString(ARG_EMP_NUMBER)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_menu, container, false)

        val usersList = SaveUsersInSharedPreference.getList(requireContext())

        for (user in usersList) {
            if (user.pin == UserObject.userPin && user.userName == UserObject.userNames) {
                username = user.userName
                designation = user.designation
            }
        }

        binding.btmProfile.setOnClickListener {
            // val intent = Intent(requireContext(), ProfileScreen::class.java)
            // intent.putExtra("mPIN", pin)
            // intent.putExtra("empName", username)
            // startActivity(intent)
        }

        binding.salaryBtm.setOnClickListener {
            /*val intent = Intent(requireContext(), SalaryScreen::class.java)
            intent.putExtra("mPIN", pin)
            intent.putExtra("empName", username)
            startActivity(intent)*/
        }

        binding.musters.setOnClickListener {
           /* val intent = Intent(requireContext(), TaskScreen::class.java)
            intent.putExtra("mPIN", pin)
            intent.putExtra("empName", username)
            startActivity(intent)*/
        }

        binding.mydoc.setOnClickListener {
            /*val intent = Intent(requireContext(), MyDocumentsScreen::class.java)
            intent.putExtra("mPIN", pin)
            intent.putExtra("empName", username)
            intent.putExtra("empId", empNumber)
            startActivity(intent)*/
        }

        binding.leavesBtm.setOnClickListener {
            val intent = Intent(requireContext(), LeaveScreen::class.java)
            intent.putExtra("mPIN", pin)
            intent.putExtra("empName", username)
            startActivity(intent)
        }

        binding.attendaceRegulM.setOnClickListener {
            val intent = Intent(requireContext(), AttendRegularisation::class.java)
            intent.putExtra("mPIN", pin)
            intent.putExtra("empName", username)
            startActivity(intent)
        }

        return binding.root
    }

    private fun addFragment(fragment: Fragment) {
        requireActivity().supportFragmentManager.beginTransaction()
            .replace(R.id.blur_CL, fragment)
            .commit()
    }
}

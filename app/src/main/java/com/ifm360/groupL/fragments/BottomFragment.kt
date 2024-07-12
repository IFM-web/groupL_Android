package com.example.ifmapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.ifm360.groupL.R
import com.ifm360.groupL.databinding.FragmentBottomBinding


class BottomFragment : BottomSheetDialogFragment() {

private lateinit var binding: FragmentBottomBinding

    companion object {
        fun newInstance(): BottomFragment {
            return BottomFragment()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_bottom,container,false)







        return binding.root
    }
}
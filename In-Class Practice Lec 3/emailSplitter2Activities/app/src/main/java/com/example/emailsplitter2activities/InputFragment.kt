package com.example.emailsplitter2activities

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.FragmentManager
import com.example.emailsplitter2activities.databinding.ActivityMainBinding
import com.example.emailsplitter2activities.databinding.FragmentInputBinding

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [InputFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class InputFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val binding = FragmentInputBinding.inflate(layoutInflater)

        binding.button.setOnClickListener{
            val email = binding.emailInput.text.toString()
            val pieces = email.split('@')
            if(pieces.size != 2 || pieces.any(String::isEmpty)){
                Toast.makeText(requireContext(), "Invalid email!", Toast.LENGTH_SHORT).show()
            } else {

                val displayFragment = DisplayFragment()
                val argsBundle = Bundle()
                argsBundle.putString("username", pieces[0])
                argsBundle.putString("domain", pieces[1])
                displayFragment.arguments = argsBundle
                Toast.makeText(requireContext(), "Data passed to fragment.", Toast.LENGTH_SHORT).show()

                val fTrans = parentFragmentManager.beginTransaction()
                fTrans.replace(R.id.fragmentContainerView, displayFragment)
                fTrans.commit()
            }
        }

        return binding.root
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment InputFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            InputFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}
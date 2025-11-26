package com.example.jobhub_assign;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link SignUp#newInstance} factory method to
 * create an instance of this fragment.
 */
public class SignUp extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public SignUp() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment SignUp.
     */
    // TODO: Rename and change types and number of parameters
    public static SignUp newInstance(String param1, String param2) {
        SignUp fragment = new SignUp();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_sign_up, container, false);

        EditText ETUserName = view.findViewById(R.id.ETUserName);
        EditText ETDOB = view.findViewById(R.id.ETDOB);
        EditText ETAddress = view.findViewById(R.id.ETAddress);
        RadioGroup genderRadioGroup = view.findViewById(R.id.genderRadioGroup);
        Button BtnNext_SignUp = view.findViewById(R.id.BtnNext_SignUp);

        BtnNext_SignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String userName = ETUserName.getText().toString();
                String dob = ETDOB.getText().toString();
                String address = ETAddress.getText().toString();
                int selectedId = genderRadioGroup.getCheckedRadioButtonId();
                RadioButton rbGender = view.findViewById(selectedId);
                String gender = rbGender.getText().toString();

                // Create a bundle to pass data to the next fragment
                Bundle bundle = new Bundle();
                bundle.putString("userName", userName);
                bundle.putString("dob", dob);
                bundle.putString("address", address);
                bundle.putString("gender", gender);

                Navigation.findNavController(view).navigate(R.id.action_signUp_to_signUpEmail, bundle);
            }
        });
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }
}
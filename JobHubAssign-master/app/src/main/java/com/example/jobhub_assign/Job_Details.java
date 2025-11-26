package com.example.jobhub_assign;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;

public class Job_Details extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_job__details, container, false);

        TextView jobTitle = view.findViewById(R.id.TVJobTitle);
        TextView jobCompany = view.findViewById(R.id.TVJobCompany);
        ImageView jobLogo = view.findViewById(R.id.IVJobLogo);
        TextView jobSalary = view.findViewById(R.id.TVSalary);
        TextView jobType = view.findViewById(R.id.TVType);
        TextView jobLocation = view.findViewById(R.id.TVLocation);
        TextView jobManager = view.findViewById(R.id.TVManager);
        TextView jobContact = view.findViewById(R.id.TVContactNumber);
        TextView jobRequirement = view.findViewById(R.id.TVRequirement);
        Button btnApply = view.findViewById(R.id.btnApply);

        // Retrieve data from arguments
        Bundle args = getArguments();
        if (args != null) {
            jobTitle.setText(args.getString("title"));
            jobCompany.setText(args.getString("company"));
            jobSalary.setText(args.getString("salary"));
            jobType.setText(args.getString("type"));
            jobLocation.setText(args.getString("location"));
            jobManager.setText(args.getString("manager"));
            jobContact.setText(args.getString("contact"));
            jobRequirement.setText(args.getString("requirements"));

            String logoUrl = args.getString("logo");
            Glide.with(this).load(logoUrl).into(jobLogo);

            String applyUrl = args.getString("JobApplyURL");
            // In Job_Details fragment
            btnApply.setOnClickListener(v -> {
                if (applyUrl != null && !applyUrl.trim().isEmpty()) {
                    // Navigate to WebViewFragment using NavController
                    NavController navController = Navigation.findNavController(v);
                    Bundle bundle = new Bundle();
                    bundle.putString("url", applyUrl);
                    navController.navigate(R.id.webViewFragment, bundle);
                } else {
                    Toast.makeText(getContext(), "Application URL not available", Toast.LENGTH_SHORT).show();
                    Log.e("JobApplyURL", "URL is null or empty");
                }
            });

        }

        return view;
    }
}

package com.example.jobhub_assign;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class Job_search extends Fragment {

    RecyclerView recyclerView;
    List<Job> jobList;
    JobAdapter jobAdapter;
    SearchView searchView;
    FirebaseFirestore db;

    private JobSearchViewModel viewModel;

    @Override
    public void onResume() {
        super.onResume();
        searchView.setQuery("", false); // Clear the search bar
        searchView.clearFocus(); // Remove focus from search
        loadJobsFromFirestore(); // Reload the jobs to ensure fresh data
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_job_search, container, false);

        // Initialize ViewModel
        viewModel = new ViewModelProvider(this).get(JobSearchViewModel.class);

        // Filter Button Initialization
        ImageView filterButton = view.findViewById(R.id.filterButton);
        filterButton.setOnClickListener(v -> showFilterBottomSheet());

        // SearchView Initialization
        searchView = view.findViewById(R.id.searchJob);
        searchView.clearFocus();
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                viewModel.setSearchQuery(query);
                applyCombinedFilter();
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                viewModel.setSearchQuery(newText);
                applyCombinedFilter();
                return true;
            }
        });

        // RecyclerView Initialization
        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        jobList = new ArrayList<>();
        db = FirebaseFirestore.getInstance();
        loadJobsFromFirestore();

        jobAdapter = new JobAdapter(jobList, job -> {
            Bundle bundle = new Bundle();
            bundle.putString("logo", job.getLogo());
            bundle.putString("title", job.getTitle());
            bundle.putString("company", job.getCompany());
            bundle.putString("salary", job.getSalary());
            bundle.putString("type", job.getType());
            bundle.putString("location", job.getLocation());
            bundle.putString("manager", job.getManager());
            bundle.putString("contact", job.getContactNumber());
            bundle.putString("requirements", job.getRequirement());
            bundle.putBoolean("bookmark", job.isBookmarked());
            bundle.putString("JobApplyURL", job.getJobApplyURL());
            Job_Details jobDetails = new Job_Details();
            jobDetails.setArguments(bundle);

            FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
            transaction.replace(R.id.NHFMain, jobDetails);
            transaction.addToBackStack(null);
            transaction.commit();
        });
        recyclerView.setAdapter(jobAdapter);

        // Restore filter state
        applyCombinedFilter();

        return view;
    }

    private void loadJobsFromFirestore() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DocumentReference userDoc = db.collection("users").document(userId);

        userDoc.get().addOnSuccessListener(documentSnapshot -> {
            List<String> bookmarkedJobs = (List<String>) documentSnapshot.get("bookmarkedJobs");

            db.collection("jobs").get().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    jobList.clear();
                    for (QueryDocumentSnapshot document : task.getResult()) {
                        boolean isBookmarked = bookmarkedJobs != null && bookmarkedJobs.contains(document.getId());

                        Job job = new Job(
                                document.getString("Title"),
                                document.getString("Company"),
                                document.getString("Salary"),
                                document.getString("Type"),
                                document.getString("Location"),
                                document.getString("Manager"),
                                document.getString("Contact Number"),
                                document.getString("Requirement"),
                                document.getString("Job Logo"),
                                document.getString("JobApplyURL")
                        );
                        job.setBookmarked(isBookmarked);
                        jobList.add(job);
                    }
                    jobAdapter.setJobList(jobList);
                    applyCombinedFilter(); // Apply filters after loading jobs
                }
            });
        }).addOnFailureListener(e -> Log.e("Firestore", "Error fetching user bookmarks", e));
    }

    private void showFilterBottomSheet() {
        FilterBottomSheet filterBottomSheet = new FilterBottomSheet();

        // Pass the current selected filters to ensure persistence
        filterBottomSheet.setInitialFilterState(viewModel.getSelectedJobType(), viewModel.getSelectedSalaryRange());

        // Listen for applied filters
        filterBottomSheet.setOnFilterApplyListener((type, salary) -> {
            viewModel.setSelectedJobType(type);
            viewModel.setSelectedSalaryRange(salary);
            applyCombinedFilter(); // Apply filters after selection
        });

        filterBottomSheet.show(getParentFragmentManager(), "FilterBottomSheet");
    }

    /**
     * Apply Combined Search and Filter
     */
    private void applyCombinedFilter() {
        List<Job> filteredList = new ArrayList<>();

        for (Job job : jobList) {
            boolean matchesSearch = (viewModel.getSearchQuery() == null || viewModel.getSearchQuery().isEmpty()) ||
                    (job.getTitle() != null && job.getTitle().toLowerCase().startsWith(viewModel.getSearchQuery().toLowerCase()));

            boolean matchesType = (viewModel.getSelectedJobType() == null || viewModel.getSelectedJobType().isEmpty()) ||
                    (job.getType() != null && job.getType().equalsIgnoreCase(viewModel.getSelectedJobType()));

            boolean matchesSalary = (viewModel.getSelectedSalaryRange() == null || viewModel.getSelectedSalaryRange().isEmpty()) ||
                    matchesSalaryRange(job.getSalary());

            if (matchesSearch && matchesType && matchesSalary) {
                filteredList.add(job);
            }
        }

        // If everything is cleared, reset to full job list
        if ((viewModel.getSearchQuery() == null || viewModel.getSearchQuery().isEmpty()) &&
                (viewModel.getSelectedJobType() == null || viewModel.getSelectedJobType().isEmpty()) &&
                (viewModel.getSelectedSalaryRange() == null || viewModel.getSelectedSalaryRange().isEmpty())) {

            jobAdapter.setJobList(new ArrayList<>(jobList));
        } else {
            jobAdapter.setJobList(filteredList);
        }

        jobAdapter.notifyDataSetChanged();
    }

    /**
     * Validate Salary Range
     */
    private boolean matchesSalaryRange(String salary) {
        if (viewModel.getSelectedSalaryRange().isEmpty()) return true; // No filter applied

        try {
            // Extract numeric salary (handles salaries like "RM2000" or ranges like "RM2000-RM4000")
            int salaryValue = extractNumericSalary(salary);

            switch (viewModel.getSelectedSalaryRange()) {
                case "below RM2000":
                    return salaryValue > 0 && salaryValue < 2000;
                case "RM2000 - RM3999":
                    return salaryValue >= 2000 && salaryValue <= 3999;
                case "RM4000 - RM7999":
                    return salaryValue >= 4000 && salaryValue <= 7999;
                case "RM8000 and above":
                    return salaryValue >= 8000;
                default:
                    return true;
            }
        } catch (NumberFormatException e) {
            Log.e("Salary Parsing", "Invalid salary format: " + salary);
            return false;
        }
    }

    /**
     * Extract numeric value from salary string.
     */
    private int extractNumericSalary(String salary) {
        // Handle salary formats like "RM2000", "RM2000-RM4000"
        if (salary == null || salary.isEmpty()) return 0;

        salary = salary.replaceAll("[^0-9-]", ""); // Remove non-numeric characters except '-'

        if (salary.contains("-")) {
            // Handle salary range (e.g., "RM2000-RM4000")
            String[] range = salary.split("-");
            if (range.length > 0) {
                return Integer.parseInt(range[0]); // Take the lower bound
            }
        }

        return Integer.parseInt(salary); // Parse single salary value
    }
}
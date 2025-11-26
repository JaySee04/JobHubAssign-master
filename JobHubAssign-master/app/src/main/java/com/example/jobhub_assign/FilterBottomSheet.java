package com.example.jobhub_assign;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;


public class FilterBottomSheet extends BottomSheetDialogFragment {

    private Button btnFullTime;
    private Button btnPartTime;
    private Button btnSalary1;
    private Button btnSalary2;
    private Button btnSalary3;
    private Button btnSalary4;

    // Store selected states
    private String selectedJobType = "";
    private String selectedSalaryRange = "";

    private OnFilterApplyListener filterApplyListener;

    public void setOnFilterApplyListener(OnFilterApplyListener listener) {
        this.filterApplyListener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bottom_sheet_filter, container, false);

        // Initialize Buttons
        btnFullTime = view.findViewById(R.id.btnFullTime);
        btnPartTime = view.findViewById(R.id.btnPartTime);
        btnSalary1 = view.findViewById(R.id.btnSalary1);
        btnSalary2 = view.findViewById(R.id.btnSalary2);
        btnSalary3 = view.findViewById(R.id.btnSalary3);
        btnSalary4 = view.findViewById(R.id.btnSalary4);
        Button btnApplyFilter = view.findViewById(R.id.btnApplyFilter);

        // Restore previous selections
        restoreButtonState();

        // Setup toggle logic
        setupToggleButton(btnFullTime, "Full-Time", true);
        setupToggleButton(btnPartTime, "Part-Time", true);
        setupToggleButton(btnSalary1, "below RM2000", false);
        setupToggleButton(btnSalary2, "RM2000 - RM3999", false);
        setupToggleButton(btnSalary3, "RM4000 - RM7999", false);
        setupToggleButton(btnSalary4, "RM8000 and above", false);

        btnApplyFilter.setOnClickListener(v -> {
            if (filterApplyListener != null) {
                filterApplyListener.onFilterApplied(selectedJobType, selectedSalaryRange);
            }
            dismiss();
        });

        return view;
    }

    /**
     * Setup toggle button with logic for either Job Type or Salary.
     *
     * @param button    The button to configure.
     * @param value     The associated value (e.g., "Full-Time").
     * @param isJobType Whether the button is a Job Type button.
     */
    private void setupToggleButton(Button button, String value, boolean isJobType) {
        button.setOnClickListener(v -> {
            if (isJobType) {
                if (selectedJobType.equals(value)) {
                    selectedJobType = ""; // Deselect if already selected
                    button.setSelected(false);
                } else {
                    resetJobTypeButtons();
                    selectedJobType = value;
                    button.setSelected(true);
                }
            } else {
                if (selectedSalaryRange.equals(value)) {
                    selectedSalaryRange = ""; // Deselect if already selected
                    button.setSelected(false);
                } else {
                    resetSalaryButtons();
                    selectedSalaryRange = value;
                    button.setSelected(true);
                }
            }
            updateButtonState(button, button.isSelected());
        });
    }

    /**
     * Reset all Job Type buttons.
     */
    private void resetJobTypeButtons() {
        btnFullTime.setSelected(false);
        btnPartTime.setSelected(false);
        updateButtonState(btnFullTime, false);
        updateButtonState(btnPartTime, false);
    }

    /**
     * Reset all Salary buttons.
     */
    private void resetSalaryButtons() {
        btnSalary1.setSelected(false);
        btnSalary2.setSelected(false);
        btnSalary3.setSelected(false);
        btnSalary4.setSelected(false);

        updateButtonState(btnSalary1, false);
        updateButtonState(btnSalary2, false);
        updateButtonState(btnSalary3, false);
        updateButtonState(btnSalary4, false);
    }

    /**
     * Update button appearance based on selection state.
     */
    private void updateButtonState(Button button, boolean isSelected) {
        if (getContext() != null) { // Ensure context is not null
            button.setBackgroundTintList(requireContext().getColorStateList(
                    isSelected ? R.color.button_selected : R.color.button_default));
            button.setTextColor(requireContext().getColor(
                    isSelected ? android.R.color.white : android.R.color.black));
        }
    }


    /**
     * Restore initial button state based on pre-selected values.
     */
    private void restoreButtonState() {
        updateButtonState(btnFullTime, "Full-Time".equals(selectedJobType));
        updateButtonState(btnPartTime, "Part-Time".equals(selectedJobType));

        updateButtonState(btnSalary1, "below RM2000".equals(selectedSalaryRange));
        updateButtonState(btnSalary2, "RM2000 - RM3999".equals(selectedSalaryRange));
        updateButtonState(btnSalary3, "RM4000 - RM7999".equals(selectedSalaryRange));
        updateButtonState(btnSalary4, "RM8000 and above".equals(selectedSalaryRange));

        btnFullTime.setSelected("Full-Time".equals(selectedJobType));
        btnPartTime.setSelected("Part-Time".equals(selectedJobType));
        btnSalary1.setSelected("below RM2000".equals(selectedSalaryRange));
        btnSalary2.setSelected("RM2000 - RM3999".equals(selectedSalaryRange));
        btnSalary3.setSelected("RM4000 - RM7999".equals(selectedSalaryRange));
        btnSalary4.setSelected("RM8000 and above".equals(selectedSalaryRange));
    }

    /**
     * Set initial filter state when BottomSheet is opened.
     */
    public void setInitialFilterState(String jobType, String salaryRange) {
        this.selectedJobType = jobType;
        this.selectedSalaryRange = salaryRange;
    }

    public interface OnFilterApplyListener {
        void onFilterApplied(String type, String salary);
    }
}

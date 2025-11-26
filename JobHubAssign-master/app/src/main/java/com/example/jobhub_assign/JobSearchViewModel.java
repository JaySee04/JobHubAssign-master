package com.example.jobhub_assign;

import androidx.lifecycle.ViewModel;

public class JobSearchViewModel extends ViewModel {
    private String selectedJobType = "";
    private String selectedSalaryRange = "";
    private String searchQuery = "";

    public String getSelectedJobType() {
        return selectedJobType;
    }

    public void setSelectedJobType(String selectedJobType) {
        this.selectedJobType = selectedJobType;
    }

    public String getSelectedSalaryRange() {
        return selectedSalaryRange;
    }

    public void setSelectedSalaryRange(String selectedSalaryRange) {
        this.selectedSalaryRange = selectedSalaryRange;
    }

    public String getSearchQuery() {
        return searchQuery;
    }

    public void setSearchQuery(String searchQuery) {
        this.searchQuery = searchQuery;
    }
}

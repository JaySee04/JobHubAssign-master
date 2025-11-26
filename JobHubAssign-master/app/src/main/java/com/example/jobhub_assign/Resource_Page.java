package com.example.jobhub_assign;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.rpc.context.AttributeContext;

import java.util.ArrayList;
import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link Resource_Page#newInstance} factory method to
 * create an instance of this fragment.
 */
public class Resource_Page extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public Resource_Page() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment Resource_Page.
     */
    // TODO: Rename and change types and number of parameters
    public static Resource_Page newInstance(String param1, String param2) {
        Resource_Page fragment = new Resource_Page();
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
    RecyclerView recyclerView;
    List<Resources> resourcesList;
    ResourcesAdapter resourcesAdapter;
    SearchView searchViewResources;
    FirebaseFirestore db;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view=inflater.inflate(R.layout.fragment_resource__page, container, false);

        searchViewResources=view.findViewById(R.id.searchResources);
        searchViewResources.clearFocus();
        searchViewResources.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterListResources(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterListResources(newText);
                return true;
            }
        });
        recyclerView=view.findViewById(R.id.recyclerViewResources);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        resourcesList=new ArrayList<>();

        db= FirebaseFirestore.getInstance();
        loadResourcesFromFirestore();
        resourcesAdapter=new ResourcesAdapter(resourcesList);
        recyclerView.setAdapter(resourcesAdapter);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

    }
    private void filterListResources(String text) {
        List<Resources>filteredList=new ArrayList<>();
        for(Resources resources:resourcesList){
            if(resources.getTitle().toLowerCase().startsWith(text.toLowerCase())||resources.getJob().toLowerCase().startsWith(text.toLowerCase())){
                filteredList.add(resources);
            }
        }

        // Optional: Notify user if no jobs match the search
        if (filteredList.isEmpty()&& !text.isEmpty()) {
            Toast.makeText(getContext(), "No resources found matching your search.", Toast.LENGTH_SHORT).show();
        }

        resourcesAdapter.setResourcesList(filteredList);

    }
    private void loadResourcesFromFirestore() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DocumentReference userDoc = db.collection("users").document(userId);

        userDoc.get().addOnSuccessListener(documentSnapshot -> {
            List<String> bookmarkedResources = (List<String>) documentSnapshot.get("bookmarkedResources");

            db.collection("resources").get().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    resourcesList.clear();
                    for (QueryDocumentSnapshot document : task.getResult()) {
                        boolean isBookmarked = bookmarkedResources != null && bookmarkedResources.contains(document.getId());

                        Resources resources = new Resources(
                                document.getString("Title"),
                                document.getString("Job"),
                                document.getString("ResourcesURL")
                        );
                        resources.setBookmarkedResources(isBookmarked); // Default
                        resourcesList.add(resources);
                    }
                    resourcesAdapter.setResourcesList(resourcesList);
                    resourcesAdapter.notifyDataSetChanged();
                }
            });
        }).addOnFailureListener(e -> Log.e("Firestore", "Error fetching user bookmarks", e));
    }
}